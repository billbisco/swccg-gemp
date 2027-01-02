"""The page with all pictures of device-sweep.py side by side. One file that opens from the disk, beside the folder pictures/."""
import json

PAGE = """<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>GEMP on every device</title>
<style>
body { margin: 0; font: 15px/1.45 system-ui, sans-serif; background: #15171a; color: #e8e8e8; }
header { position: sticky; top: 0; z-index: 2; display: flex; flex-wrap: wrap; gap: 8px 14px; align-items: center; padding: 10px 14px; background: #202329; border-bottom: 1px solid #3a3f47; }
h1 { margin: 0; font-size: 18px; } h2 { margin: 22px 14px 6px; font-size: 16px; color: #ffcf70; } select, input { min-height: 36px; font: inherit; color: inherit; background: #111; border: 1px solid #555; border-radius: 5px; padding: 0 8px; max-width: 260px; }
label { display: flex; gap: 6px; align-items: center; }
.row { display: flex; flex-wrap: wrap; gap: 14px; padding: 0 14px; align-items: flex-start; }
figure { margin: 0; background: #202329; border: 1px solid #3a3f47; border-radius: 6px; padding: 6px; max-width: min(100%, 540px); } figure.bad { border-color: #e2574c; }
.shot { position: relative; display: block; } img { display: block; max-width: 100%; } .mark { position: absolute; box-sizing: border-box; border: 2px solid #ff5449; background: #ff544922; min-width: 6px; min-height: 6px; }
figcaption { width: 0; min-width: 100%; font-size: 13px; } figcaption ul { margin: 4px 0 0; padding-left: 16px; } .known { color: #b5b5b5; } b.rule { color: #ff8c83; } .known b.rule { color: inherit; }
</style></head><body>
<header><h1>GEMP on every device</h1>
<label>Page <select id="page"><option value="">all</option></select></label><label>Device <select id="device"><option value="">all</option></select></label><label>Fault <select id="rule"><option value="">all</option></select></label>
<label><input type="checkbox" id="bad" style="min-height:0"> only with faults</label><label>Words <input id="words" type="search"></label><span id="count" role="status"></span></header>
<main id="all"></main><p style="padding:14px"><button id="more" hidden style="min-height:44px;padding:0 20px">Show more</button></p>
<script>
const DATA = /*DATA*/, $ = (id) => document.getElementById(id), LIMIT = 240; let shown = LIMIT;
const key = (x) => [x.page, x.flow, x.state, x.device, x.way, x.engine].join('|'), faults = {};
DATA.faults.forEach((f) => (faults[key(f)] = faults[key(f)] || []).push(f));
const fill = (id, list, name) => [...new Set(list)].forEach((v) => $(id).add(new Option(name ? name(v) : v, v)));
fill('page', DATA.pictures.map((p) => p.page)); fill('device', DATA.pictures.map((p) => p.device), (d) => DATA.devices[d] || d); fill('rule', DATA.faults.map((f) => f.rule).sort());
const el = (tag, text, cls) => { const e = document.createElement(tag); if (text) e.textContent = text; if (cls) e.className = cls; return e; };
const figure = (p, mine) => {
  const f = el('figure', '', mine.some((x) => !x.known) ? 'bad' : ''), shot = el('a', '', 'shot'), img = el('img'); shot.href = img.src = 'pictures/' + p.file; shot.target = '_blank'; img.loading = 'lazy'; img.alt = p.page + ', ' + p.state + ', ' + p.device; img.style.aspectRatio = p.size.join(' / '); img.width = p.size[0] > p.size[1] ? 520 : 230; shot.append(img);
  mine.filter((x) => x.box && !x.below).forEach((x) => { const [l, t, w, h] = x.box, m = el('span', '', 'mark'); if (t > p.size[1] || t + h < 0) return; m.style.cssText = `left:${Math.max(0, l) / p.size[0] * 100}%;top:${Math.max(0, t) / p.size[1] * 100}%;width:${Math.min(w, p.size[0] - Math.max(0, l)) / p.size[0] * 100}%;height:${Math.min(h, p.size[1] - Math.max(0, t)) / p.size[1] * 100}%`; m.title = x.rule; shot.append(m); });
  const c = el('figcaption', (DATA.devices[p.device] || p.device) + (p.way === 'sideways' ? ', sideways' : '') + (p.engine ? ', ' + p.engine : '') + ' ' + p.size.join('x')), list = el('ul');
  mine.forEach((x) => { const li = el('li', '', x.known ? 'known' : ''); li.append(el('b', x.rule + ' ', 'rule'), x.element + (x.text ? ' "' + x.text + '"' : '') + ': ' + x.more + (x.known ? ' (known)' : '')); list.append(li); });
  if (mine.length) c.append(list); f.append(shot, c); return f;
};
const draw = () => {
  const page = $('page').value, device = $('device').value, rule = $('rule').value, words = $('words').value.toLowerCase(), root = $('all'); root.replaceChildren(); let heading = '', row, n = 0;
  const hits = DATA.pictures.filter((p) => { const mine = faults[key(p)] || []; return (!page || p.page === page) && (!device || p.device === device) && (!rule || mine.some((f) => f.rule === rule)) && (!$('bad').checked || mine.some((f) => !f.known)) && (!words || JSON.stringify([p, mine]).toLowerCase().includes(words)); });
  hits.sort((a, b) => (a.page + a.flow).localeCompare(b.page + b.flow) || a.n - b.n);
  const groups = new Map(); hits.forEach((p) => { const k = p.page + ' \\u2013 ' + p.state; if (!groups.has(k)) groups.set(k, []); groups.get(k).push(p); });
  for (const [k, list] of groups) { if (n > shown) break; root.append(el('h2', k)); row = el('div', '', 'row'); list.forEach((p) => row.append(figure(p, (faults[key(p)] || []).filter((f) => !rule || f.rule === rule)))); root.append(row); n += list.length; }
  $('count').textContent = hits.length + ' pictures'; $('more').hidden = n >= hits.length;
};
['page', 'device', 'rule', 'bad'].forEach((id) => $(id).onchange = () => { shown = LIMIT; draw(); }); $('words').oninput = draw; $('more').onclick = () => { shown += LIMIT; draw(); }; draw();
</script></body></html>
"""


def page(pictures, fresh, old, devices):
    keep = ("page", "flow", "state", "device", "way", "engine", "rule", "element", "text", "more", "box", "below")
    short = lambda f, known: {**{k: f[k] for k in keep if f.get(k)}, "known": known}
    data = {"pictures": [{**p, "n": n} for n, p in enumerate(pictures)], "faults": [short(f, False) for f in fresh] + [short(f, True) for f in old], "devices": {d["id"]: d["name"] for d in devices}}
    return PAGE.replace("/*DATA*/", json.dumps(data, ensure_ascii=False).replace("</", "<\\/"))
