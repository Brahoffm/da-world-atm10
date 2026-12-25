"""Serves the drawings and saves what export.html makes into the mod's resources. Only on this computer: http://127.0.0.1:8792/export.html"""
import http.server, os
here = os.path.dirname(os.path.abspath(__file__)); RES = os.path.join(here, '..', 'src', 'main', 'resources', 'assets', 'stararmory'); os.chdir(here)
class H(http.server.SimpleHTTPRequestHandler):
    def translate_path(s, p): return os.path.join(RES, *p.split('?')[0][5:].split('/')) if p.startswith('/res/') else super().translate_path(p)
    def do_POST(s):
        d, n = os.path.split(s.path.lstrip('/')); assert d in ('gear', 'textures/gear', 'shots') and n.replace('_', '').replace('.', '').replace('-', '').isalnum()
        to = os.path.join(here, 'shots') if d == 'shots' else os.path.join(RES, d); os.makedirs(to, exist_ok=True); open(os.path.join(to, n), 'wb').write(s.rfile.read(int(s.headers['Content-Length']))); s.send_response(200); s.end_headers(); s.wfile.write(b'ok')
    def end_headers(s): s.send_header('Cache-Control', 'no-store'); super().end_headers()
    def log_message(s, *a): pass
http.server.ThreadingHTTPServer(('127.0.0.1', 8792), H).serve_forever()
