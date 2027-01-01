#!/usr/bin/env python3
"""Prints what Discord, a forum or another site is told about links to GEMP (docs/share-links.md), and tries their pictures. It only reads.

    tools/link-preview.py [--site https://swccg.com/play/] [page or full address ...]

Without pages it takes one of each kind. A page is such as "card.html?card=1_168".
"""
import argparse, html.parser, sys, time, urllib.parse, urllib.request

SAMPLES = ["decks.html", "decks.html?deck=wiki:17176", "event.html?event=lr3", "includes/league.html?event=3", "formats.html?format=open", "card.html?card=1_168", "card.html?card=nothing"]
ROBOT = {"User-Agent": "Mozilla/5.0 (compatible; Discordbot/2.0; +https://discordapp.com)"}


class Tags(html.parser.HTMLParser):
    def __init__(self):
        super().__init__()
        self.found = []

    def handle_starttag(self, tag, attributes):
        a = dict(attributes)
        name = a.get("property") or a.get("name") or ""
        if tag == "meta" and (name.startswith(("og:", "twitter:")) or name == "description"):
            self.found.append((name, a.get("content")))


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--site", default="https://swccg.com/play/")
    parser.add_argument("pages", nargs="*")
    asked = parser.parse_args()
    bad = 0
    for page in asked.pages or SAMPLES:
        address = urllib.parse.urljoin(asked.site, page)
        print(address)
        try:
            tags = Tags()
            with urllib.request.urlopen(urllib.request.Request(address, headers=ROBOT), timeout=20) as answer:
                tags.feed(answer.read().decode("utf-8"))
            for name, value in tags.found:
                print("    %-16s %s" % (name, value))
            if not tags.found:
                bad += 1
                print("    NO TAGS")
            for name, value in tags.found:
                if name == "og:image":
                    time.sleep(1)
                    with urllib.request.urlopen(urllib.request.Request(value, headers=ROBOT), timeout=20) as picture:
                        kind = picture.headers.get("Content-Type", "")
                        print("    the picture      %s, %s" % (picture.status, kind))
                        bad += not kind.startswith("image/")
        except OSError as problem:
            bad += 1
            print("    FAILED: %s" % problem)
        time.sleep(1)
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
