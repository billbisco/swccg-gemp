#!/usr/bin/env python3
"""Monte Carlo of the Sabacc campaign's economy with a human-like player (swccg-guild/work#1802).

Per-hand outcome rates per dealer come from the Test playthrough (the driver's careful-but-plain play: draw below 8,
greedy wild/clone values, no Best values). Rules mirror SabaccCampaign: banks only drain, beaten opponents refill
when replayed, bets are clamped by min/max/purse/bank left, pity when the purse can't cover the chapter's cheapest
table. Player: bets a third of the purse; at a beaten (grind) table leaves once the boss's purse is reached.
Usage: sabacc-campaign-pacing.py src/gemp-swccg-server/src/main/resources/sabacc/campaign.json [runs] [pityBets]
"""
import json, random, statistics, sys

RATES = {  # (win, lose, draw) per hand, measured on Test, 25 Dec 2026
    "kitwik": (0.37, 0.52, 0.11), "ootoo": (0.37, 0.52, 0.11), "rkik": (0.35, 0.50, 0.15),
    "doallyn": (0.20, 0.40, 0.40), "max-rebo": (0.36, 0.53, 0.11), "vedain": (0.36, 0.45, 0.19),
    "thul-fain": (0.36, 0.38, 0.26), "jabba": (0.33, 0.36, 0.30),
    "grenwick": (0.36, 0.56, 0.08), "prescott": (0.31, 0.49, 0.20), "felth": (0.33, 0.51, 0.16),
    "treidum": (0.18, 0.73, 0.09),
    "valdez": (0.46, 0.50, 0.04), "callum": (0.36, 0.46, 0.17), "hollis": (0.40, 0.42, 0.17),
    "derlin": (0.40, 0.52, 0.08), "stoo-vees": (0.39, 0.42, 0.19), "brangus": (0.30, 0.59, 0.11),
    "lando-dark": (0.28, 0.63, 0.09), "lando-light": (0.32, 0.55, 0.13),  # Light Lando: no data, a guess
    # Yavin 4 (swccg-guild/work#1828): the Hoth slot's rates moved by the AI-vs-AI difference between the decks
    # (2,000 hands each, same seeds)
    "yavin-trooper": (0.43, 0.515, 0.055), "rebel-guard": (0.36, 0.463, 0.177), "tiree": (0.388, 0.428, 0.184),
    "willard": (0.365, 0.537, 0.098),
}
# Lando with Call the cheat (the player calls every tell; AI-vs-AI with and without calls, 1,500 hands each)
CALLS = {"lando-light": (0.367, 0.505, 0.128), "lando-dark": (0.324, 0.595, 0.081)}
if "--calls" in sys.argv:
    sys.argv.remove("--calls")
    RATES.update(CALLS)
DEFAULT = (0.37, 0.47, 0.16)


def rates(dealer):
    return RATES.get(dealer, DEFAULT)


def run(book, pity_mult, rng, max_hands=20000, override=None):
    purse = book["startPurse"]
    chapters = book["chapters"]
    hands_per = []
    pity_count = 0
    lando = rng.choice(book["finale"]["landoDealers"])
    total = 0
    for ci, ch in enumerate(chapters):
        opps = []
        for o in ch["opponents"]:
            o = dict(o)
            if override:
                o.update(override.get(o["dealerId"], {}))
            if o["dealerId"].startswith("lando"):
                o["dealerId"] = lando
                o["pays"] = book["finale"]["landoPays"][lando]
            opps.append(o)
        bank = {o["dealerId"]: o["bank"] for o in opps}
        beaten = set()
        boss = [o for o in opps if o["role"] == "boss"][0]
        regs = [o for o in opps if o["role"] != "boss"]
        cheapest = min(o["minBet"] for o in opps)
        line = max(book["pity"]["below"], cheapest)
        h = 0
        while boss["dealerId"] not in beaten and h < max_hands:
            if purse < line:
                purse = max(purse + book["pity"]["grant"], pity_mult * line)
                pity_count += 1
            need_boss = max(boss["minBet"], (boss.get("requires") or {}).get("purse", 0))
            open_regs = [o for o in regs if o["dealerId"] not in beaten and purse >= o["minBet"]]
            grind = sorted([o for o in regs if o["dealerId"] in beaten and purse >= o["minBet"]], key=lambda o: -o["maxBet"])
            if open_regs:
                t, leave_at = open_regs[0], None
            elif [o for o in regs if o["dealerId"] not in beaten]:
                if not grind:
                    purse = max(purse + book["pity"]["grant"], pity_mult * line); pity_count += 1; continue
                t, leave_at = grind[0], min(o["minBet"] for o in regs if o["dealerId"] not in beaten) * 6
            elif purse >= need_boss:
                t, leave_at = boss, None
            else:
                if not grind:
                    purse = max(purse + book["pity"]["grant"], pity_mult * line); pity_count += 1; continue
                t, leave_at = grind[0], need_boss
            d = t["dealerId"]
            if d in beaten:
                bank[d] = t["bank"]
            w, l, _ = rates(d)
            while purse >= t["minBet"] and bank[d] > 0 and h < max_hands:
                if leave_at and purse >= leave_at:
                    break
                bet = max(t["minBet"], min(t["maxBet"], purse // 3, purse, max(1, bank[d])))
                r = rng.random(); h += 1
                if r < w:
                    win = min(int(bet * t["pays"] + rng.random()), bank[d])
                    purse += win; bank[d] -= win
                elif r < w + l:
                    purse -= min(bet, purse)
            if bank[d] <= 0:
                beaten.add(d)
        hands_per.append(h); total += h
    return hands_per, total, pity_count, purse


def main():
    book = json.load(open(sys.argv[1]))
    runs = int(sys.argv[2]) if len(sys.argv) > 2 else 300
    mult = float(sys.argv[3]) if len(sys.argv) > 3 else 3
    rng = random.Random(1)
    res = [run(book, mult, rng) for _ in range(runs)]
    for i, ch in enumerate(book["chapters"]):
        xs = sorted(r[0][i] for r in res)
        print("%-10s median %5d  p90 %5d" % (ch["id"], xs[len(xs) // 2], xs[int(len(xs) * .9)]))
    tot = sorted(r[1] for r in res); pit = sorted(r[2] for r in res)
    print("total median %d p90 %d | pity median %d p90 %d" % (tot[len(tot) // 2], tot[int(len(tot) * .9)], pit[len(pit) // 2], pit[int(len(pit) * .9)]))


if __name__ == "__main__":
    main()
