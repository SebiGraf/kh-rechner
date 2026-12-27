import { readFileSync } from 'node:fs';
const [seite] = await (await fetch('http://127.0.0.1:9333/json')).json();
const ws = new WebSocket(seite.webSocketDebuggerUrl); await new Promise((r, j) => { ws.onopen = r; ws.onerror = j });
let n = 0; const offen = new Map;
ws.onmessage = e => { const m = JSON.parse(e.data); offen.get(m.id)?.(m) };
const js = async expression => { const id = ++n; const m = await new Promise(r => { offen.set(id, r); ws.send(JSON.stringify({ id, method: 'Runtime.evaluate', params: { expression, awaitPromise: true, returnByValue: true } })) }); if (m.result.exceptionDetails) throw Error(JSON.stringify(m.result.exceptionDetails)); return m.result.result.value };
const soll = (was, ist, ok) => { console.log((ok ? 'OK   ' : 'FEHLER ') + was + ': ' + JSON.stringify(ist)); if (!ok) process.exitCode = 1 };
const text = i => js(`document.getElementById('${i}').textContent`);
console.log(await js('navigator.userAgent'));
if (process.argv[2] === '1') {
  soll('Produkte', await text('cnt'), /25176/.test(await text('cnt')));
  soll('Brücke für Sicherung', await js('typeof KHApp?.save'), true);
  soll('Kein Netz', await js(`fetch('https://example.com',{mode:'no-cors'}).then(()=>'erreichbar',()=>'gesperrt')`), await js(`fetch('https://example.com',{mode:'no-cors'}).then(()=>0,()=>1)`) === 1);
  for (const [datei, wert] of [['tabelle-de-fr-it.jpg', '61'], ['tabelle-el.jpg', '42,3']]) {
    const b = readFileSync('werkzeug/test/' + datei).toString('base64');
    const t = await js(`(async()=>{const $=i=>document.getElementById(i);if($('tmp').hidden)$('tmpo').click();const u=Uint8Array.from(atob('${b}'),c=>c.charCodeAt(0)),d=new DataTransfer;d.items.add(new File([u],'x.jpg',{type:'image/jpeg'}));$('nfp').files=d.files;$('nfp').dispatchEvent(new Event('change'));for(let i=0;i<240;i++){await new Promise(r=>setTimeout(r,500));if($('nres').textContent&&!$('nres').querySelector('progress'))break}return $('nres').textContent+' | '+$('tk').value})()`);
    soll(datei, t, t.endsWith('| ' + wert));
  }
  await js(`(()=>{const $=i=>document.getElementById(i);$('tc').checked=true;$('tk').value='50';$('tg').value='30';$('tmp').requestSubmit()})()`);
  soll('Summe', await text('tot'), (await text('tot')) === '15 g');
  await js(`(()=>{for(const[i,v]of[['cooked','600'],['eat','200']]){const e=document.getElementById(i);e.value=v;e.dispatchEvent(new Event('input',{bubbles:true}))}})()`);
  soll('Gegessen', await text('atev'), (await text('atev')) === '5 g KH');
  await new Promise(r => setTimeout(r, 1500));
} else soll('Nach Neustart gespeichert', await text('tot'), (await text('tot')) === '15 g');
ws.close();
