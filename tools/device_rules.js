// What is wrong with a page on a device, among what is in sight now. device-sweep.py calls it with what it knows of the device:
// {touch, ios, width, insets: {top, right, bottom, left}, tall, main, area: {name, box or selector}, only: [rules]}. The answer is a list of findings
// {rule, element, text, more, box}. docs/devices.md says each rule in words; device-sweep.py --self-test plants a fault for each.
// Few false alarms matter more than many rules: a finding must be something that a person would call a fault.
(device) => {
  const found = [], seen = new Set(), page = document.scrollingElement || document.documentElement;
  // Chrome on a phone makes a page small until its widest part fits, and then says so in innerWidth: the page's own width is what counts
  const root = document.documentElement.clientWidth, W = root > 100 && root < innerWidth ? root : innerWidth, H = W < innerWidth - 20 ? Math.round(innerHeight * W / innerWidth) : innerHeight;
  const wants = (rule) => !device.only || device.only.includes(rule);
  const words = (e) => ((e.innerText || e.value || e.getAttribute('aria-label') || e.title || '') + '').replace(/\s+/g, ' ').trim().slice(0, 48);
  // A name that is the same tomorrow: ids with a number in them and states of the moment are left out
  const own = (e) => {
    if (e.id && !/\d{2}|^ui-id/.test(e.id)) return '#' + e.id;
    const classes = String(e.className && e.className.baseVal === undefined ? e.className : '').split(/\s+/).filter((c) => c && !/^(ui-(state|corner|widget|button|draggable|resizable|front|visual)|hover|active|selected)|\d{2}/.test(c));
    return e.nodeName.toLowerCase() + classes.slice(0, 2).map((c) => '.' + c).join('');
  };
  const name = (e) => {
    const me = own(e);
    if (me[0] === '#' || /\./.test(me)) return me;
    for (let p = e.parentElement; p && p !== document.body; p = p.parentElement) if (/[#.]/.test(own(p))) return own(p) + ' ' + me;
    return me;
  };
  const say = (rule, e, more, box) => {
    if (!wants(rule)) return;
    const key = rule + name(e);
    if (seen.has(key)) return;
    seen.add(key);
    const r = box || e.getBoundingClientRect();
    found.push({rule, element: name(e), text: words(e), more: String(more), box: [r.left, r.top, r.width, r.height].map(Math.round)});
  };
  const style = new Map(), css = (e) => { let c = style.get(e); if (!c) style.set(e, c = getComputedStyle(e)); return c; };
  const box = (e) => e.getBoundingClientRect();
  const shown = (e) => {
    const r = box(e);
    if (r.width < 2 || r.height < 2 || e.checkVisibility && !e.checkVisibility() || css(e).visibility !== 'visible' || e.closest('.visually-hidden, .onlySaid, [aria-hidden=true]')) return false;
    for (let p = e; p; p = p.parentElement) if (css(p).opacity < 0.1 || css(p).display === 'none' || /inset\(50%|rect\(0/.test(css(p).clipPath + css(p).clip)) return false;
    return true;
  };
  const sameTree = (a, b) => a === b || a.contains(b) || b.contains(a);
  const scrolls = (e, way) => /auto|scroll/.test(css(e)['overflow' + way]) && (way === 'Y' ? e.scrollHeight > e.clientHeight + 1 : e.scrollWidth > e.clientWidth + 1);
  const pageScrolls = (way) => !/hidden|clip/.test(css(document.documentElement)['overflow' + way] + css(document.body)['overflow' + way]) && (way === 'Y' ? page.scrollHeight > H + 1 : page.scrollWidth > W + 1);
  const fixed = (e) => { for (let p = e; p && p !== document.body; p = p.parentElement) if (css(p).position === 'fixed') return true; return false; };
  // The part that lies over its neighbours: a window, a menu, a list that is open
  const WINDOW = '.ui-dialog, [role=dialog], [role=alertdialog], [aria-modal=true], dialog[open]';
  const layer = (e, other) => { let p = e; while (p.parentElement && !p.parentElement.contains(other)) p = p.parentElement; return p; };
  const CARDS = '.card, [data-card], .nt-card, .cardHint, .nt-slot, .sb-card-box';   // cards lie over each other in this game, and are pictures

  // ---- the part that the page is there for (the table, the list, the cards) has a quarter of the window or more
  if (device.area) {
    let [left, top, width, height] = device.area.box || [0, 0, 0, 0], right = left + width, bottom = top + height;
    const e = device.area.selector && [...document.querySelectorAll(device.area.selector)].find(shown);
    if (e) {
      ({left, top, right, bottom} = box(e));
      for (let p = e; p && p !== document.body && p !== document.documentElement; p = p.parentElement) if (css(p).overflowY !== 'visible') { const q = box(p); left = Math.max(left, q.left); top = Math.max(top, q.top); right = Math.min(right, q.right); bottom = Math.min(bottom, q.bottom); }
    }
    width = Math.max(0, Math.min(W, right) - Math.max(0, left)); height = Math.max(0, Math.min(H, bottom) - Math.max(0, top));
    if (width * height < W * H * .25 && wants('main-area'))
      found.push({rule: 'main-area', element: device.area.name, text: '', more: 'has ' + Math.round(100 * width * height / (W * H)) + '% of the window (' + Math.round(width) + 'x' + Math.round(height) + ' of ' + W + 'x' + H + ')', box: [left, top, Math.max(2, width), Math.max(2, height)].map(Math.round)});
  }

  // ---- a page that was not made for the screen: everything on it is small, so that is the one thing to say
  if (device.touch && device.width && W > device.width * 1.08) {
    say('not-fitted', document.body, 'the page is drawn ' + W + ' wide and made small for ' + device.width);
    return found;
  }

  // ---- moves sideways, sticks out
  if (page.scrollWidth > W + 1 && pageScrolls('X')) {
    const guilty = [...document.querySelectorAll('body *')].filter((e) => shown(e) && box(e).right > W + 1 && !fixed(e)).sort((a, b) => box(b).right - box(a).right);
    const last = guilty.find((e) => ![...e.children].some((c) => box(c).right > W + 1)) || document.body;
    say('sideways', last, 'the page is ' + page.scrollWidth + ' wide in a window of ' + W);
  }
  const cutBy = (e) => {    // the ancestor that hides a part of e and cannot be scrolled there
    const r = box(e);
    for (let p = e.parentElement; p && p !== document.documentElement; p = p.parentElement) {
      if (css(e).position === 'fixed') return null;
      const q = box(p), o = css(p);
      if (/auto|scroll/.test(o.overflowX) && p.scrollWidth > p.clientWidth + 1) return null;
      if (/hidden|clip/.test(o.overflowX) && (r.right > q.right + 2 && r.left < q.right || r.left < q.left - 2 && r.right > q.left)) return p;
    }
    return null;
  };

  // ---- controls: out of reach, covered, small, a field that makes an iPhone zoom in
  const CONTROL = 'a[href], button, select, input:not([type=hidden]), textarea, summary, [role=button], [role=tab], [role=menuitem], [role=option], [role=checkbox], [role=slider], label:has(> input)';
  const inText = (e) => e.nodeName === 'A' && /^inline/.test(css(e).display) && e.parentNode && [...e.parentNode.childNodes].some((n) => n !== e && n.nodeType === 3 && n.textContent.trim().length > 3);
  const noPicture = (e) => !words(e) && e.querySelector('img') && !e.querySelector('img').naturalWidth;    // a picture that the stand-in does not have
  const places = new Map(), keep = (e) => { for (let p = e; p; p = p.parentElement) if (!places.has(p)) places.set(p, [p.scrollLeft, p.scrollTop]); };
  const back = () => places.forEach(([x, y], e) => { if (e.scrollLeft !== x) e.scrollLeft = x; if (e.scrollTop !== y) e.scrollTop = y; });
  const at = (e) => {    // where e can be pressed: null, or what is in front of all of it
    const r = box(e), spots = [[.5, .5], [.2, .5], [.8, .5], [.5, .2], [.5, .8]].map(([x, y]) => [r.left + x * r.width, r.top + y * r.height]).filter(([x, y]) => x >= 0 && y >= 0 && x < W && y < H);
    if (!spots.length) return 'outside';
    let front = 'outside';
    for (const [x, y] of spots) {
      const hit = document.elementFromPoint(x, y);
      if (!hit) continue;
      const label = hit.closest('label');
      if (sameTree(e, hit) || label && (label.control === e || label.contains(e)) || e.nodeName === 'LABEL' && e.control && sameTree(e.control, hit)) return null;
      front = hit;
    }
    return front;
  };
  const targets = [...document.querySelectorAll(CONTROL)].filter((e) => shown(e) && !e.disabled && !e.closest('.ui-state-disabled, [inert]') && !noPicture(e) && css(e).pointerEvents !== 'none');
  const windows = [...document.querySelectorAll(WINDOW)].filter(shown), front = windows.filter((w) => { const r = box(w), hit = document.elementFromPoint(Math.min(W - 1, Math.max(0, r.left + r.width / 2)), Math.min(H - 1, Math.max(0, r.top + Math.min(20, r.height / 2)))); return hit && w.contains(hit); }).pop();
  const onPurpose = (over) => { const r = box(over); return over.matches(WINDOW) || !!over.querySelector(WINDOW) || /overlay|popup|menu|dialog|modal|reader|scrim|drawer|panel/i.test(own(over)) || r.width * r.height > .3 * W * H; };
  const reachable = new Set(), under = new Map();
  targets.forEach((e) => {
    if (e.closest(CARDS) && !e.matches('button')) return;
    let what = at(e);
    if (what === 'outside' || what && what !== 'outside') {
      const r0 = box(e);
      keep(e);
      e.scrollIntoView({block: 'center', inline: 'nearest'});
      what = at(e);
      if (what && box(e).top !== r0.top) { e.scrollIntoView({block: 'nearest', inline: 'nearest'}); what = at(e) && what; }
    }
    if (what === null) { reachable.add(e); return; }
    under.set(e, what);
    if (front && !front.contains(e)) return;    // behind a window that is open
    if (what === 'outside') {
      const r = box(e);
      if (r.right < -50 || r.bottom < -50) return;    // put away on purpose, such as a link for the keyboard
      say('out-of-reach', e, 'lies at ' + Math.round(r.left) + ',' + Math.round(r.top) + ' in a window of ' + W + 'x' + H + ', and nothing scrolls there');
      return;
    }
    const over = layer(what, e), cut = cutBy(e);
    if (over === e || what.contains(e)) return;
    if (onPurpose(over)) return;
    if (cut) say('covered', e, 'cut off by ' + name(cut)); else say('covered', e, 'under ' + name(what));
  });
  back();
  style.clear();

  const pressable = targets.filter((e) => reachable.has(e) && !(e.closest(CARDS) && !e.matches('button')));
  const area = (e) => {    // what counts when a finger comes: the label with its box, and what the style adds around it
    let r = box(e), label = e.closest('label') || e.id && document.querySelector('label[for="' + CSS.escape(e.id) + '"]');
    let a = {left: r.left, top: r.top, right: r.right, bottom: r.bottom};
    if (/^inline$/.test(getComputedStyle(e).display)) [...e.children].forEach((c) => { const q = box(c); a = {left: Math.min(a.left, q.left), top: Math.min(a.top, q.top), right: Math.max(a.right, q.right), bottom: Math.max(a.bottom, q.bottom)}; });
    if (label && /checkbox|radio/.test(e.type) && shown(label)) { const q = box(label); a = {left: Math.min(a.left, q.left), top: Math.min(a.top, q.top), right: Math.max(a.right, q.right), bottom: Math.max(a.bottom, q.bottom)}; }
    for (const part of ['::before', '::after']) {
      const c = getComputedStyle(e, part);
      if (c.content !== 'none' && c.position === 'absolute') { const n = (v) => parseFloat(v) || 0; a = {left: Math.min(a.left, r.left + n(c.left)), top: Math.min(a.top, r.top + n(c.top)), right: Math.max(a.right, r.right - n(c.right)), bottom: Math.max(a.bottom, r.bottom - n(c.bottom))}; }
    }
    return {...a, width: a.right - a.left, height: a.bottom - a.top};
  };
  const least = device.touch ? 39.5 : 14.5;    // the goal with a mouse is 24, but a line of text in a dense table is no fault
  pressable.forEach((e) => {
    const r = area(e);
    if (e.nodeName === 'LABEL' && e.querySelector('input, select') || pressable.some((o) => o !== e && o.contains(e) && o.nodeName !== 'LABEL')) return;    // its box, or what it stands in, is the target
    if (inText(e) || e.matches('.ui-slider-handle, .ui-layout-toggler, [role=slider], input[type=range], .calendar-bar, [data-any-size]')) return;
    const low = r.height < least, narrow = r.width < (/^\S{0,3}$/.test(words(e)) ? Math.min(least, 30) : least);
    if (!low && !narrow) return;
    // WCAG 2.2: a small one is all right when nothing else is within 24 px; for a finger the wish of this project is 40 px in the way that a thumb misses first
    const cx = (r.left + r.right) / 2, cy = (r.top + r.bottom) / 2, reach = device.touch ? 20 : 12;
    const crowd = pressable.some((o) => { if (o === e || sameTree(o, e)) return false; const q = area(o); return Math.max(q.left - cx, cx - q.right, 0) ** 2 + Math.max(q.top - cy, cy - q.bottom, 0) ** 2 < reach ** 2; });
    if (!crowd && (!device.touch || r.height > 27.5 && r.width > 27.5)) return;
    say('small-target', e, Math.round(r.width) + 'x' + Math.round(r.height) + (device.touch ? ', a finger wants 40x40' : ', hard to hit with a mouse'));
  });
  if (device.ios) pressable.forEach((e) => {
    if (/^(INPUT|SELECT|TEXTAREA)$/.test(e.nodeName) && !/checkbox|radio|range|button|submit|file|color/.test(e.type) && parseFloat(css(e).fontSize) < 15.9 && !e.readOnly) say('zooms-in', e, 'letters of ' + css(e).fontSize + '; under 16px an iPhone enlarges the page');
  });

  // ---- words
  const texts = [];
  if (wants('small-text') || wants('overlap') || wants('sticks-out')) {
    const walk = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    while (walk.nextNode()) {
      const n = walk.currentNode, e = n.parentElement, t = n.textContent.trim();
      if (!t || !e || /SCRIPT|STYLE|OPTION|NOSCRIPT/.test(e.nodeName) || e.closest(CARDS) || !shown(e)) continue;
      const range = document.createRange(); range.selectNodeContents(n);
      const r = range.getBoundingClientRect();
      if (r.width < 2 || r.bottom < 0 || r.top > H) continue;
      texts.push({e, t, r, lines: [...range.getClientRects()].filter((q) => q.width > 2)});
    }
    texts.forEach(({e, t, r}) => {
      const x = (r.left + r.right) / 2, y = (r.top + r.bottom) / 2, hit = x > 0 && y > 0 && x < W && y < H && document.elementFromPoint(x, y);
      const inFront = hit && (sameTree(e, hit) || css(e).pointerEvents === 'none');
      if (inFront && t.length > 24 && /\s/.test(t) && parseFloat(css(e).fontSize) * (parseFloat(css(document.body).zoom) || 1) < 11.5) say('small-text', e, css(e).fontSize + ': "' + t.slice(0, 40) + '"');
      if (r.left < W && r.right > W + 3 && !(page.scrollWidth > W + 1 && pageScrolls('X'))) {
        let scroller = e; while (scroller && !scrolls(scroller, 'X')) scroller = scroller.parentElement;
        if (!scroller && inFront !== false && css(e).textOverflow !== 'ellipsis' && !e.closest('marquee, [data-ticker], .se-ticker')) say('sticks-out', e, 'the words end at ' + Math.round(r.right) + ' in a window of ' + W, r);
      }
    });
    // two texts in the same place, both to be seen: nothing opaque between them
    const opaque = (e) => { const c = css(e), a = /rgba\(.*, *([\d.]+)\)/.exec(c.backgroundColor); return c.backgroundImage !== 'none' || c.backgroundColor !== 'transparent' && (!a || a[1] > .5) || /IMG|CANVAS|VIDEO|INPUT|TEXTAREA|SELECT/.test(e.nodeName); };
    const bits = texts.flatMap((x) => x.lines.map((q) => ({...x, q}))).filter((b) => b.q.top > -1 && b.q.bottom < H + 1).slice(0, 900);
    for (let i = 0; i < bits.length; i++) for (let j = i + 1; j < bits.length; j++) {
      const a = bits[i], b = bits[j];
      if (a.e === b.e || a.q.right <= b.q.left || b.q.right <= a.q.left || a.q.bottom <= b.q.top || b.q.bottom <= a.q.top) continue;
      const left = Math.max(a.q.left, b.q.left), right = Math.min(a.q.right, b.q.right), top = Math.max(a.q.top, b.q.top), bottom = Math.min(a.q.bottom, b.q.bottom);
      const smaller = Math.min(a.q.height, b.q.height);
      if (right - left < 6 || bottom - top < smaller * .45) continue;
      const pile = document.elementsFromPoint((left + right) / 2, (top + bottom) / 2), ia = pile.findIndex((e) => sameTree(e, a.e) && !e.contains(b.e)), ib = pile.findIndex((e) => sameTree(e, b.e) && !e.contains(a.e));
      if (ia < 0 || ib < 0 || pile.slice(0, Math.max(ia, ib)).some(opaque)) continue;
      say('overlap', a.e, 'with ' + name(b.e) + ' "' + b.t.slice(0, 24) + '"', {left, top, width: right - left, height: bottom - top});
    }
  }

  // ---- windows
  windows.forEach((w) => {
    const r = box(w);
    if (!front || !sameTree(w, front) || windows.some((o) => o !== w && w.contains(o) && o !== front && false)) return;
    const long = (way) => { for (let p = w; p; p = p.parentElement) if (scrolls(p, way)) return true; return pageScrolls(way) && !fixed(w); };
    const inside = [...w.querySelectorAll('*')].some((e) => scrolls(e, 'Y'));
    if (r.left < -2 || r.right > W + 2) say('window', w, 'is ' + Math.round(r.width) + ' wide at ' + Math.round(r.left) + ' in a window of ' + W);
    else if ((r.top < -2 || r.bottom > H + 2) && !long('Y')) say(device.tall > H && r.bottom > H + 2 && r.bottom <= device.tall + 2 ? 'vh' : 'window', w, 'is ' + Math.round(r.height) + ' high at ' + Math.round(r.top) + ' in a window of ' + H + (inside ? ', its lower end cannot be reached' : ''));
    const close = [...w.querySelectorAll('button, a, [role=button]')].find((e) => shown(e) && /^(close|cancel|back|done|ok|no|stay here|×|✕|x)$/i.test((e.innerText || e.getAttribute('aria-label') || e.title || '').trim()) || /close/i.test(own(e)) && shown(e));
    if (close && !reachable.has(close) && !close.disabled && (under.get(close) === 'outside' || w.contains(under.get(close)) && !onPurpose(layer(under.get(close), close)))) say('window-close', close, 'the window cannot be closed: its button is out of reach');
  });

  // ---- 100vh: something that ends under the bars of the browser
  if (device.tall > H + 4) document.querySelectorAll('body *').forEach((e) => {
    if (css(e).position !== 'fixed' && (pageScrolls('Y') || css(e).position !== 'absolute')) return;
    const r = box(e);
    if (r.width < 40 || !shown(e) || r.bottom <= H + 3 || r.bottom > device.tall + 2 || r.top > H - 10) return;
    if (![...e.querySelectorAll(CONTROL)].some((c) => shown(c) && !reachable.has(c))) return;
    say('vh', e, 'ends at ' + Math.round(r.bottom) + ', ' + Math.round(r.bottom - H) + ' px under the bars of the browser');
  });

  // ---- the notch and the home bar
  const i = device.insets || {};
  if (i.left || i.right || i.bottom || i.top) pressable.forEach((e) => {
    const r = box(e), slack = 3;
    const side = r.left < (i.left || 0) - slack && r.right > 0 ? 'left' : r.right > W - (i.right || 0) + slack && r.left < W ? 'right' : r.top < (i.top || 0) - slack && r.bottom > 0 ? 'top' : r.bottom > H - (i.bottom || 0) + slack && r.top < H ? 'bottom' : null;
    if (!side) return;
    const under = {left: (i.left || 0) - r.left, right: r.right - W + (i.right || 0), top: (i.top || 0) - r.top, bottom: r.bottom - H + (i.bottom || 0)}[side];
    if (under < (/left|right/.test(side) ? r.width : r.height) * .3) return;
    if (/top|bottom/.test(side)) { let p = e; while (p && !scrolls(p, 'Y')) p = p.parentElement; if (p || pageScrolls('Y') && !fixed(e)) return; }
    say('safe-area', e, Math.round(under) + ' px of it lie under the ' + ({left: 'notch', right: 'notch', top: 'notch', bottom: 'home bar'})[side]);
  });

  // ---- only for a mouse that hovers
  if (device.touch) {
    const sheets = [...document.styleSheets].flatMap((s) => { try { return [...s.cssRules]; } catch (e) { return []; } });
    const rules = (list) => list.flatMap((r) => r.cssRules && r.conditionText !== undefined ? (r.media && !matchMedia(r.conditionText).matches ? [] : rules([...r.cssRules])) : [r]);
    const live = rules(sheets).filter((r) => r.selectorText);
    live.filter((r) => /:hover/.test(r.selectorText) && (/^(block|flex|grid|inline|inline-block|inline-flex)$/.test(r.style.display) || r.style.visibility === 'visible' || r.style.opacity > 0)).forEach((r) => {
      r.selectorText.split(',').filter((s) => /:hover/.test(s)).forEach((s) => {
        const bare = s.replace(/:hover/g, '').trim();
        if (/::/.test(bare)) return;
        let hidden = [];
        try { hidden = [...document.querySelectorAll(bare)].filter((e) => { const c = getComputedStyle(e); return (r.style.display ? c.display === 'none' : c.display !== 'none' && (r.style.visibility ? c.visibility === 'hidden' : c.opacity === '0')) && (e.textContent.trim() || e.querySelector(CONTROL)) && e.parentElement && shown(e.parentElement); }); } catch (e) { return; }
        if (hidden.length && !live.some((o) => o !== r && /:focus|\.|\[/.test(o.selectorText.replace(bare, '')) && o.selectorText.split(',').some((t) => t !== s && /:focus|:active/.test(t) && t.replace(/:[a-z-]+(\([^)]*\))?/g, '').trim() === bare.replace(/:[a-z-]+(\([^)]*\))?/g, '').trim())))
          say('hover-only', hidden[0], 'is seen only while a mouse is over it (' + s.trim().slice(0, 80) + ')', box(hidden[0].parentElement));
      });
    });
    [...document.querySelectorAll('[title]')].forEach((e) => {
      const t = e.title.trim();
      if (t.length < 25 || !/\s\S+\s/.test(t) || !/^\D{1,5}$/.test(words(e)) ||    // a short sign that only the title explains
         !shown(e) || e.closest(CONTROL) || e.closest(CARDS) || document.body.innerText.includes(t.slice(0, 30))) return;
      if (e.closest('[tabindex], [onclick], [aria-describedby]')) return;
      say('hover-only', e, 'tells only a mouse: "' + t.slice(0, 80) + '"');
    });
  }

  // ---- the way on
  if (device.main) {
    const e = [...document.querySelectorAll(device.main)].find(shown), r = e && box(e);
    if (!e) { if (wants('main-action')) found.push({rule: 'main-action', element: device.main, text: '', more: 'is not on the page', box: [0, 0, 0, 0]}); }
    else if (r.bottom > H + r.height * .3 || r.top < -r.height * .3 || r.left > W || !reachable.has(e) && !e.disabled) say('main-action', e, 'is not in sight: it lies at ' + Math.round(r.top) + ' in a window of ' + H);
  }
  return found.filter((f) => wants(f.rule));
}
