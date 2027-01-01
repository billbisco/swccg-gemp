#!/usr/bin/env node
// Every card id GEMP can show must have a live Card:<id> address on the wiki: "Go to Wiki Page" opens it.
// Reads the ids from this checkout and the addresses from the wiki (read only, about 160 small requests, one at a time).
//   node tools/wiki-links/check.mjs [checkout]      exit 1: ids with no address, or an address that leads nowhere
// To repair: billbisco/swccg-wiki, authoring/card_links/card_links.py --fix. The wiki owns the addresses, so a repair
// needs no GEMP deploy.
import fs from 'node:fs';
import path from 'node:path';

const root = process.argv[2] ?? '.';
const API = 'https://swccg.com/wiki/api.php';
const cards = path.join(root, 'src/gemp-swccg-cards/src/main');
const ids = new Set();
for (const f of fs.readdirSync(path.join(cards, 'java'), {recursive: true})) {
    const m = /(?:^|[\\/])Card(\d+)_0*(\d+)(\w*)\.java$/.exec(f);
    if (m && !m[3].includes('_BACK')) ids.add(`${m[1]}_${m[2]}${m[3]}`);
}
for (const line of fs.readFileSync(path.join(cards, 'resources/blueprintMapping.txt'), 'utf8').split(/\r?\n/)) {
    const id = line.split(',')[0];
    if (!line.startsWith('#') && line.includes(',') && !id.endsWith('_BACK')) ids.add(id);
}
const images = fs.readFileSync(path.join(root, 'src/gemp-swccg-async/src/main/web/js/gemp-016/cards/CardImages.js'), 'utf8');
for (const m of images.matchAll(/["'](\d+_\d+ai)["']\s*:/g)) ids.add(m[1]);
// The cards of a story campaign that is not open yet have no article. Take this out when it opens (docs/story-campaign.md).
for (const id of ids) if (id.startsWith('502_')) ids.delete(id);
if (ids.size < 7000) throw new Error(`Only ${ids.size} card ids found: is this a full checkout?`);

async function api(params) {
    const body = new URLSearchParams({action: 'query', format: 'json', formatversion: 2, ...params});
    for (let n = 1; ; n++) {
        try {
            const r = await fetch(API, {method: 'POST', body, headers: {'User-Agent': 'swccg-gemp-wiki-link-check/1.0'}, signal: AbortSignal.timeout(60000)});
            if (!r.ok) throw new Error('HTTP ' + r.status);
            const j = await r.json();
            if (j.error) throw Object.assign(new Error(j.error.info), {final: j.error.code !== 'maxlag' && j.error.code !== 'ratelimited'});
            await new Promise(ok => setTimeout(ok, 1000));
            return j;
        } catch (e) {
            if (e.final) throw e;
            if (n === 5) throw new Error(`The wiki did not answer (${e.message}); nothing was checked.`);
            await new Promise(ok => setTimeout(ok, 10000 * n));
        }
    }
}
// 50 titles per request is the wiki's limit; it follows each address and says which ones do not exist.
const all = [...ids].sort(), bad = [];
for (let i = 0; i < all.length; i += 50) {
    const part = all.slice(i, i + 50);
    const {normalized = [], redirects = [], pages} = (await api({titles: part.map(id => 'Card:' + id).join('|'), redirects: 1})).query;
    const plain = new Map(normalized.map(x => [x.from, x.to])), to = new Map(redirects.map(x => [x.from, x.to]));
    const gone = new Set(pages.filter(p => p.missing || p.invalid).map(p => p.title));
    for (const id of part) {
        const title = plain.get('Card:' + id) ?? 'Card:' + id, target = to.get(title);
        if (gone.has(title)) bad.push(`${id}: no address`);
        else if (!target) bad.push(`${id}: the address is not a redirect to an article`);
        else if (gone.has(target)) bad.push(`${id}: leads to a missing page, ${target}`);
    }
}
console.log(`${ids.size} card ids checked, ${bad.length} broken`);
if (bad.length) {
    console.log(bad.slice(0, 200).join('\n'));
    console.log('Repair: billbisco/swccg-wiki authoring/card_links (README.md there).');
    process.exit(1);
}
