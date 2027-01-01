#!/usr/bin/env python3
"""Picks decks of the deck catalogue (docs/deck-catalogue.md) for tools/selfplay.sh, so that every card of the catalogue is in some of them.

    tools/selfplay-decks.py [--times 3] deck-catalogue.jsonl.gz > decks.txt
    tools/selfplay.sh 0 560 out 240 decks.txt

One deck per line: its name, Light or Dark, and the cards ("1_168:2,7_297|13_54", those outside the deck last), with tabs between them.
The first lines have every card once, the rest every card in as many decks as --times says, as far as there are so many.
With --unused cards.tsv (from an earlier run) only the cards that were never used there count, for a second run that shows them early:

    SELFPLAY_OPTIONS=-Dgemp.selfplay.wanted=$PWD/out/cards.tsv tools/selfplay.sh 0 200 out2 240 unused.txt

Decks of fewer than 30 or more than 120 cards are left out. It reads the catalogue only, and prints on stderr what it found.
"""
import argparse
import collections
import gzip
import heapq
import json
import re
import sys


def read(path):
    with gzip.open(path, "rt", encoding="utf-8") as lines:
        for line in lines:
            deck = json.loads(line)
            inside, outside = collections.Counter(), collections.Counter()
            for tag, card in re.findall(r'<(\w+)[^>]*blueprintId="([^"]*)"', deck.get("deck_file") or ""):
                (inside if tag == "card" else outside)[card] += 1
            if deck.get("side") in ("Light", "Dark") and 30 <= sum(inside.values()) <= 120:
                yield "c%d" % deck["id"], deck["side"], inside, outside


def cover(cards, times, only=None):
    """Always the deck with the most cards that are still missing. The first cover comes first."""
    known = collections.Counter(card for deck in cards for card in deck if only is None or card.rstrip("*^") in only)
    cards = [[card for card in deck if card in known] for deck in cards]
    chosen, taken = [], set()
    for goal in sorted({1, times}):
        missing = {card: min(goal, count) for card, count in known.items()}
        for index in chosen:
            for card in cards[index]:
                missing[card] -= 1
        gain = lambda index: sum(missing[card] > 0 for card in cards[index])
        heap = [(-gain(index), index) for index in range(len(cards)) if index not in taken]
        heapq.heapify(heap)
        while heap:
            before, index = heapq.heappop(heap)
            now = -gain(index)
            if now == 0:
                continue
            if now > before:
                heapq.heappush(heap, (now, index))
                continue
            chosen.append(index)
            taken.add(index)
            for card in cards[index]:
                missing[card] -= 1
        print("every card %d times where possible: %d decks" % (goal, len(chosen)), file=sys.stderr)
    return chosen


def text(cards):
    return ",".join(card + (":%d" % count if count > 1 else "") for card, count in sorted(cards.items()))


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--times", type=int, default=1, help="in how many decks every card should be")
    parser.add_argument("--unused", metavar="cards.tsv", help="only cards that were never used in this run")
    parser.add_argument("catalogue")
    options = parser.parse_args()
    decks = list(read(options.catalogue))
    cards = [set(inside) | set(outside) for _, _, inside, outside in decks]
    print("%d decks, %d cards" % (len(decks), len(set().union(*cards))), file=sys.stderr)
    only = None
    if options.unused:
        with open(options.unused, encoding="utf-8") as lines:
            only = {row[0] for row in (line.rstrip("\n").split("\t") for line in lines) if row[-1] == "0"}
    for index in cover(cards, options.times, only):
        name, side, inside, outside = decks[index]
        print(name, side, text(inside) + ("|" + text(outside) if outside else ""), sep="\t")


if __name__ == "__main__":
    main()
