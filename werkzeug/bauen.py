#!/usr/bin/env python3
"""Baut aus docs/ den Service Worker (docs/sw.js) und die Einzeldatei KH-Rechner.html.

Aufruf im Projektordner:  python3 werkzeug/bauen.py
Bei jeder Änderung an docs/ bekommt sw.js eine neue Versionsnummer, damit installierte Apps sich aktualisieren.
"""
import base64, hashlib, json, pathlib, re

W = pathlib.Path(__file__).resolve().parent.parent
D = W / 'docs'
DATEIEN = ['index.html', 'bls.json', 'off.json', 'manifest.webmanifest', 'icon-192.png', 'icon-512.png', 'icon-180.png']
OCR = {p.stem: p.read_bytes() for p in sorted((D / 'ocr').glob('*.bin'))}
kurz = lambda b: hashlib.sha1(b).hexdigest()[:8]

sw = """const V='kh-%s',W='ocr-%s',FILES=['./',%s];
self.addEventListener('install',e=>e.waitUntil(caches.open(V).then(c=>c.addAll(FILES.map(f=>new Request(f,{cache:'reload'})))).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x.startsWith('kh-')&&x!==V||x.startsWith('ocr-')&&x!==W).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{const u=new URL(e.request.url);if(e.request.method!=='GET'||!u.href.startsWith(self.registration.scope)||u.pathname.endsWith('.apk'))return;e.respondWith(caches.match(e.request,{ignoreSearch:true}).then(r=>r||fetch(e.request).then(a=>{if(a.ok&&/\\/ocr\\//.test(u.pathname)){const b=a.clone();e.waitUntil(caches.open(W).then(c=>c.put(e.request,b)))}return a})))});
""" % (kurz(b''.join((D / f).read_bytes() for f in DATEIEN)), kurz(b''.join(OCR[k] for k in sorted(OCR))), ','.join("'%s'" % f for f in DATEIEN))
(D / 'sw.js').write_text(sw, encoding='utf-8')

# Einzeldatei: alles in einer HTML-Datei, läuft ohne Internet
s = (D / 'index.html').read_text(encoding='utf-8')
s = re.sub(r'<link rel="(manifest|icon|apple-touch-icon)"[^>]*>', '', s)
a = s.index("<script>if(!self.KHApp){if('serviceWorker'in navigator)")
s = s[:a] + '</body></html>'
s = re.sub(r'<div class="box" id="inst".*?</div>', '', s, count=1, flags=re.S)
daten = '<script>self.BLS=%s;self.OFFD=%s;self.NTP=%s</script>\n' % ((D / 'bls.json').read_text('utf-8').replace('<', '\\u003c'), (D / 'off.json').read_text('utf-8').replace('<', '\\u003c'), json.dumps({k: base64.b64encode(v).decode() for k, v in OCR.items()}))
i = s.index('<script>/* Strichcode-Leser')
(W / 'KH-Rechner.html').write_text(s[:i] + daten + s[i:], encoding='utf-8')
print('docs/sw.js und KH-Rechner.html gebaut')
