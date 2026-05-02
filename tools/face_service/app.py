from flask import Flask, request, jsonify
import face_recognition
import numpy as np
import os
import io
import sqlite3
import logging
import sys
from datetime import datetime

# Config
DB_PATH = 'face_db.sqlite'
IMG_DIR = 'images'
THRESHOLD_DEFAULT = 0.6
SQLSERVER_CONN = os.getenv('SQLSERVER_CONN')  # e.g. DRIVER={ODBC Driver 18 for SQL Server};SERVER=...;DATABASE=...;UID=...;PWD=...;TrustServerCertificate=yes

# Setup
app = Flask(__name__)
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger('face_service')

os.makedirs(IMG_DIR, exist_ok=True)

# Try to import pyodbc if SQLSERVER_CONN provided
USE_SQLSERVER = False
pyodbc = None
if SQLSERVER_CONN:
    try:
        import pyodbc as _pyodbc
        pyodbc = _pyodbc
        USE_SQLSERVER = True
        logger.info('SQL Server support enabled (SQLSERVER_CONN detected).')
    except Exception as e:
        logger.warning('SQLSERVER_CONN set but pyodbc import failed: %s. Falling back to SQLite.', e)

# Helper to get DB connection (pyodbc or sqlite3)
def get_conn():
    if USE_SQLSERVER:
        return pyodbc.connect(SQLSERVER_CONN)
    else:
        return sqlite3.connect(DB_PATH)

# Init DB
def init_db():
    if USE_SQLSERVER:
        conn = get_conn()
        c = conn.cursor()
        # Create embeddings table if not exists
        c.execute("""
            IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'embeddings')
            BEGIN
                CREATE TABLE embeddings (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    code NVARCHAR(100) NOT NULL,
                    embedding VARBINARY(MAX) NOT NULL,
                    created_at DATETIMEOFFSET NOT NULL
                );
            END
        """)
        # Create config table if not exists
        c.execute("""
            IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'config')
            BEGIN
                CREATE TABLE config (
                    [key] NVARCHAR(100) PRIMARY KEY,
                    [value] NVARCHAR(200)
                );
            END
        """)
        # Insert default threshold if not exists
        c.execute("""
            IF NOT EXISTS (SELECT 1 FROM config WHERE [key] = 'threshold')
            INSERT INTO config ([key], [value]) VALUES ('threshold', ?)
        """, (str(THRESHOLD_DEFAULT),))
        conn.commit()
        conn.close()
    else:
        conn = get_conn()
        c = conn.cursor()
        c.execute('''
            CREATE TABLE IF NOT EXISTS embeddings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code TEXT NOT NULL,
                embedding BLOB NOT NULL,
                created_at TEXT NOT NULL
            )
        ''')
        c.execute('''
            CREATE TABLE IF NOT EXISTS config (
                key TEXT PRIMARY KEY,
                value TEXT
            )
        ''')
        c.execute('INSERT OR IGNORE INTO config (key, value) VALUES (?, ?)', ('threshold', str(THRESHOLD_DEFAULT)))
        conn.commit()
        conn.close()


def _save_embedding_db(code, embedding):
    conn = get_conn()
    c = conn.cursor()
    bio = io.BytesIO()
    np.save(bio, embedding)
    bio.seek(0)
    blob = bio.read()
    if USE_SQLSERVER:
        c.execute('INSERT INTO embeddings (code, embedding, created_at) VALUES (?, ?, ?)', (code, pyodbc.Binary(blob), datetime.utcnow().isoformat()))
    else:
        c.execute('INSERT INTO embeddings (code, embedding, created_at) VALUES (?, ?, ?)', (code, blob, datetime.utcnow().isoformat()))
    conn.commit()
    conn.close()


def _load_all_db():
    conn = get_conn()
    c = conn.cursor()
    data = {}
    if USE_SQLSERVER:
        c.execute('SELECT code, embedding FROM embeddings')
        for code, blob in c.fetchall():
            try:
                # pyodbc may return memoryview; ensure bytes
                if isinstance(blob, memoryview):
                    blob = blob.tobytes()
                arr = np.load(io.BytesIO(blob))
                data.setdefault(code, []).append(arr)
            except Exception as e:
                logger.exception('Failed to load embedding for %s: %s', code, e)
    else:
        c.execute('SELECT code, embedding FROM embeddings')
        for code, blob in c.fetchall():
            try:
                arr = np.load(io.BytesIO(blob))
                data.setdefault(code, []).append(arr)
            except Exception as e:
                logger.exception('Failed to load embedding for %s: %s', code, e)
    conn.close()
    stacked = {code: np.vstack(arrs) for code, arrs in data.items() if len(arrs) > 0}
    return stacked


def _get_threshold():
    conn = get_conn()
    c = conn.cursor()
    if USE_SQLSERVER:
        c.execute("SELECT [value] FROM config WHERE [key] = 'threshold'")
        r = c.fetchone()
        conn.close()
        if r and len(r) > 0:
            try:
                return float(r[0])
            except:
                return THRESHOLD_DEFAULT
        return THRESHOLD_DEFAULT
    else:
        c.execute('SELECT value FROM config WHERE key = ?', ('threshold',))
        r = c.fetchone()
        conn.close()
        if r:
            try:
                return float(r[0])
            except:
                return THRESHOLD_DEFAULT
        return THRESHOLD_DEFAULT


def _set_threshold(val):
    conn = get_conn()
    c = conn.cursor()
    if USE_SQLSERVER:
        c.execute("IF EXISTS (SELECT 1 FROM config WHERE [key] = 'threshold') UPDATE config SET [value] = ? WHERE [key] = 'threshold' ELSE INSERT INTO config ([key], [value]) VALUES ('threshold', ?)", (str(val), str(val)))
    else:
        c.execute('INSERT OR REPLACE INTO config (key, value) VALUES (?, ?)', ('threshold', str(val)))
    conn.commit()
    conn.close()


# Init DB
try:
    init_db()
except Exception as e:
    logger.exception('Error initializing DB: %s', e)
    if USE_SQLSERVER:
        logger.error('Ensure SQLSERVER_CONN is correct and the SQL Server is reachable.')


@app.route('/health')
def health():
    return jsonify({'status': 'ok'})


@app.route('/config/threshold', methods=['GET', 'POST'])
def threshold():
    if request.method == 'GET':
        return jsonify({'threshold': _get_threshold()})
    else:
        val = request.json.get('threshold') if request.is_json else request.form.get('threshold')
        try:
            val = float(val)
            _set_threshold(val)
            return jsonify({'ok': True, 'threshold': val})
        except Exception as e:
            return jsonify({'error': 'invalid value'}), 400


@app.route('/enroll', methods=['POST'])
def enroll():
    code = request.form.get('codigo') or (request.json.get('codigo') if request.is_json else None)
    file = request.files.get('image')
    if not code or not file:
        return jsonify({'error': 'codigo and image required'}), 400

    tmp_name = f"{code}_{int(datetime.utcnow().timestamp())}.jpg"
    tmp_path = os.path.join(IMG_DIR, tmp_name)
    file.save(tmp_path)

    img = face_recognition.load_image_file(tmp_path)
    encs = face_recognition.face_encodings(img)
    if len(encs) == 0:
        return jsonify({'error': 'no face found'}), 400

    # save to DB
    _save_embedding_db(code, encs[0])
    logger.info('Enrolled %s (1 embedding)', code)
    return jsonify({'ok': True, 'codigo': code})


@app.route('/recognize', methods=['POST'])
def recognize():
    file = request.files.get('image')
    if not file:
        return jsonify({'error': 'image required'}), 400

    tmp_path = os.path.join(IMG_DIR, "_tmp.jpg")
    file.save(tmp_path)

    img = face_recognition.load_image_file(tmp_path)
    encs = face_recognition.face_encodings(img)
    if len(encs) == 0:
        return jsonify({'faces': []})

    data = _load_all_db()
    if not data:
        return jsonify({'faces': []})

    threshold = _get_threshold()
    results = []

    for i, target in enumerate(encs):
        best_code = None
        best_dist = 1.0
        for code, arr in data.items():
            dists = face_recognition.face_distance(arr, target)
            min_d = float(np.min(dists))
            if min_d < best_dist:
                best_dist = min_d
                best_code = code
        if best_code is not None and best_dist < threshold:
            results.append({'face_index': i, 'codigo': best_code, 'distance': float(best_dist)})
        else:
            results.append({'face_index': i, 'codigo': None, 'distance': float(best_dist)})

    return jsonify({'faces': results})


@app.route('/list', methods=['GET'])
def list_embeddings():
    conn = get_conn()
    c = conn.cursor()
    rows = []
    if USE_SQLSERVER:
        c.execute('SELECT code, COUNT(*) FROM embeddings GROUP BY code')
        for r in c.fetchall():
            rows.append({'codigo': r[0], 'count': int(r[1])})
    else:
        c.execute('SELECT code, COUNT(*) FROM embeddings GROUP BY code')
        rows = [{'codigo': r[0], 'count': r[1]} for r in c.fetchall()]
    conn.close()
    return jsonify({'data': rows})


@app.route('/delete', methods=['POST'])
def delete():
    code = request.form.get('codigo') or (request.json.get('codigo') if request.is_json else None)
    if not code:
        return jsonify({'error': 'codigo required'}), 400
    conn = get_conn()
    c = conn.cursor()
    c.execute('DELETE FROM embeddings WHERE code = ?', (code,))
    conn.commit()
    conn.close()
    return jsonify({'ok': True, 'codigo': code})


if __name__ == '__main__':
    logger.info('Starting face service...')
    app.run(host='0.0.0.0', port=5000, debug=True)
