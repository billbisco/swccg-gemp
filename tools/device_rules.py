"""What the browser checks share about devices: the list of devices, and what is wrong with a page on one of them.

RULES looks at everything in sight (docs/devices.md has each rule in words; device-sweep.py uses it). TROUBLE is the short
list that hall-phone-check.py asks at every step of its journeys.
"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
DEVICES = json.load(open(os.path.join(HERE, "devices.json"), encoding="utf-8"))["devices"]
RULES = open(os.path.join(HERE, "device_rules.js"), encoding="utf-8").read()
RULES = RULES[RULES.index("(device) =>"):]

# What a finger or an eye trips over, among what is in front now. A link in the middle of a text may be as low as its line.
TROUBLE = """() => {
  const out = [], page = document.scrollingElement, say = (what, e, more) => out.push(what + ': ' + (e.id ? '#' + e.id : e.className && e.className.baseVal === undefined ? e.nodeName.toLowerCase() + '.' + String(e.className).trim().split(/\\s+/).join('.') : e.nodeName) + ' "' + (e.textContent || e.value || '').trim().slice(0, 24) + '" ' + more);
  if (page.scrollWidth > innerWidth || innerWidth !== screen.width) out.push('the page is ' + page.scrollWidth + ' wide on a screen of ' + screen.width);
  const inText = (e) => e.nodeName === 'A' && getComputedStyle(e).display === 'inline' && [...e.parentNode.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim().length > 3);
  document.querySelectorAll('a[href], button, select, input, textarea, summary, label:has(> input), [role=button], [role=option], [tabindex="0"]').forEach((e) => {
    if (e.closest('.visually-hidden, [aria-hidden=true]') || e.disabled) return;
    if (e.nodeName === 'INPUT' && /checkbox|radio/.test(e.type) && (e.closest('label') || e.id && document.querySelector('label[for="' + e.id + '"]'))) return;
    if (e.nodeName === 'A' && !e.textContent.trim() && e.querySelector('img') && !e.querySelector('img').naturalWidth) return;    // a picture the stand-in does not have
    if (e.matches('.calendar-bar')) return;    // 28px on a tablet, or a full month gets very long; a phone has a list
    if (e.matches('.info-toggle, .hall-chat-resizer, .ui-slider-handle, .ui-layout-toggler')) return;    // larger than they look, or no aim needed
    const r = e.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2;
    if (r.width < 2 || r.height < 2 || y < 0 || y > innerHeight) return;
    if (r.left < -1 || r.right > innerWidth + 1) { if (!e.closest('.sp-groups')) say('sticks out', e, Math.round(r.left) + '-' + Math.round(r.right)); return; }
    const hit = document.elementFromPoint(x, y);
    if (!hit || !(e.contains(hit) || hit.contains(e))) return;    // something is in front of it
    if ((r.height < 39.5 || r.width < (e.matches('.player-menu-target') ? 30 : 39.5)) && !inText(e))    // a name of two letters is narrow
      say('small', e, Math.round(r.width) + 'x' + Math.round(r.height));
    if (/INPUT|SELECT|TEXTAREA/.test(e.nodeName) && !/checkbox|radio|range/.test(e.type) && parseFloat(getComputedStyle(e).fontSize) < 16) say('zooms in', e, getComputedStyle(e).fontSize);
  });
  document.querySelectorAll('p, td, h1, h2, h3, .play-form-row, .ui-dialog').forEach((e) => { const r = e.getBoundingClientRect(); if (r.width > 1 && r.right > innerWidth + 1 && !e.closest('.sp-groups')) say('sticks out', e, Math.round(r.right)); });
  document.querySelectorAll('body *').forEach((e) => { const c = getComputedStyle(e); if (e.offsetParent && e.clientWidth > 60 && e.scrollWidth > e.clientWidth + 2 && (/auto|scroll/.test(c.overflowX) || e.matches('.ui-tabs-panel')) && !e.matches('.sp-groups, .hall-slides')) say('moves sideways', e, e.scrollWidth + ' in ' + e.clientWidth); });
  return [...new Set(out)];
}"""
