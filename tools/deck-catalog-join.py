#!/usr/bin/env python3
"""Makes the file that fills the deck catalogue (docs/deck-catalogue.md) from what the two programs of the wiki have made.

    tools/deck-catalog-join.py --index decks.jsonl.gz --page-decks DIR --uploads DIR [--hold FILE]... OUT.jsonl.gz

--index       the wiki's index of its decklists (authoring/decks/refresh.sh)
--page-decks  the folder with deck-<page id>.txt, a deck file for each page without an uploaded one (gemp_files.py)
--uploads     the wiki's images folder: 1/13/PANH_Griswold_DS_1996.txt
--hold        pages that are to be left out: a page number or a regular expression for the title on each line, # for a comment

Each line of the index gets one more field, deck_file: the deck file word for word, or null. OUT is replaced when it is complete.
"""
import argparse, gzip, hashlib, json, os, re, sys

LARGEST = 64 * 1024


def read(path):
    try:
        with open(path, "rb") as f:
            text = f.read(LARGEST + 1)
        return text.decode("utf-8") if len(text) <= LARGEST else None
    except (FileNotFoundError, UnicodeDecodeError):
        return None


def upload(folder, name):
    """Where MediaWiki keeps an uploaded file."""
    key = re.sub(r"[ _]+", "_", name)
    key = key[:1].upper() + key[1:] if len(key[:1].upper()) == 1 else key
    if "/" in key or key.startswith("."):
        return None
    md5 = hashlib.md5(key.encode("utf-8")).hexdigest()
    return read(os.path.join(folder, md5[0], md5[:2], key))


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--index", required=True)
    p.add_argument("--page-decks", required=True)
    p.add_argument("--uploads", required=True)
    p.add_argument("--hold", action="append", default=[])
    p.add_argument("out")
    a = p.parse_args()
    for folder in (a.page_decks, a.uploads):
        if not os.path.isdir(folder):
            sys.exit("no such folder: " + folder)
    held = [line.split("#")[0].strip() for path in a.hold for line in open(path, encoding="utf-8")]
    ids, patterns = {h for h in held if h.isdigit()}, [re.compile(h, re.I) for h in held if h and not h.isdigit()]
    counts = {"decks": 0, "held": 0, "uploaded": 0, "made from the page": 0, "without a file": 0}
    with gzip.open(a.index, "rt", encoding="utf-8") as index, gzip.open(a.out + ".new", "wt", encoding="utf-8") as out:
        for line in index:
            deck = json.loads(line)
            if str(deck["id"]) in ids or any(h.search(deck["page"]) for h in patterns):
                counts["held"] += 1
                continue
            text = upload(a.uploads, deck["gemp"]) if deck.get("gemp") else None
            kind = "uploaded" if text else "made from the page"
            text = text or read(os.path.join(a.page_decks, "deck-%d.txt" % deck["id"]))
            counts["decks"] += 1
            counts[kind if text else "without a file"] += 1
            deck["deck_file"] = text
            out.write(json.dumps(deck, ensure_ascii=False, separators=(",", ":")) + "\n")
    os.replace(a.out + ".new", a.out)
    print(", ".join("%s: %d" % c for c in counts.items()))


if __name__ == "__main__":
    main()
