#!/usr/bin/env python3
"""Groups the exceptions in a server's logs by cause (docs/errors.md). Reads only; prints no player names and no addresses.

    tools/server-errors.py nohup.out nohup.out.1 nohup.out.2.gz ...     (oldest last or first, the order does not matter)
    ssh SERVER 'cat /opt/gemp-swccg/logs/nohup.out' | tools/server-errors.py
    tools/server-errors.py --json ... > today.json;  tools/server-errors.py --since yesterday.json ...   (only what is new)

A group is the innermost cause ("Caused by", the last one) and the innermost place in our own code. For each group: how often, first
and last time (from the log's own times; "~" means that the nearest line with a time was used), the message with names, numbers and ids
taken out, and the ids of the games that are named close to it. Errors that the server logs without an exception are listed too.
"""
import argparse, collections, gzip, json, re, sys

TIME = re.compile(r"^(\d{4}-\d\d-\d\d)[T ](\d\d:\d\d)")
HEAD = re.compile(r"^(?:Exception in thread \"[^\"]*\" |Caused by: )?((?:[a-z_][\w]*\.)+[A-Z][\w$]*(?:Exception|Error|Throwable))(?::\s?(.*))?$")
FRAME = re.compile(r"^\s+at (?:[\w.@/-]+/)?([\w.$]+)\.([\w$<>]+)\(([^:)]*)(?::(\d+))?\)")
GAME = re.compile(r"\b([0-9a-f]{12}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{8})\b")
PLAIN = re.compile(r"^(?:\S+ \S+ +ERROR \S+ - )?(Bots go round in circles|Bot .* leaves game|Bot .* failed to answer|.* (?:was|were) not (?:saved|added|captured)|Unable to .*)")
# Expected: a wrong password or a page that is not there is the visitor's affair
EXPECTED = ("com.gempukku.swccgo.async.HttpProcessingException",)


def opened(name):
    if name == "-":
        return sys.stdin.buffer
    return gzip.open(name, "rb") if name.endswith(".gz") else open(name, "rb")


def clean(message):
    """A message without anything that could name a person, and the same for each occurrence."""
    message = re.sub(r"'[^']*'|\"[^\"]*\"", "'...'", message or "")
    message = re.sub(r"\S+@\S+|\b\d{1,3}(?:\.\d{1,3}){3}\b", "...", message)
    message = re.sub(r"~?\b[\w-]+ has no decision pending", "... has no decision pending", message)
    return re.sub(r"\b[0-9a-f]{8,}(?:-[0-9a-f]+)*\b|\d+", "#", message)[:160]


def short(name):
    return re.sub(r"\$\$?Lambda.*|\$\d+", "", name.rsplit(".", 1)[-1])


class Groups:
    def __init__(self):
        self.groups = {}

    def add(self, cause, message, when, near, games, top):
        group = self.groups.setdefault(cause, {"cause": cause, "count": 0, "first": None, "last": None, "message": clean(message), "games": [], "example": top})
        group["count"] += 1
        if when:
            stamp = ("~" if near else "") + when
            if not group["first"] or stamp.lstrip("~") < group["first"].lstrip("~"):
                group["first"] = stamp
            if not group["last"] or stamp.lstrip("~") > group["last"].lstrip("~"):
                group["last"] = stamp
        for game in games:
            if game not in group["games"] and len(group["games"]) < 10:
                group["games"].append(game)

    def read(self, stream):
        when, recent, trace = None, collections.deque(maxlen=4), None

        def finish():
            nonlocal trace
            if trace:
                causes, time, near, games = trace
                # The innermost cause; its place, or the nearest one of ours further out ("... 18 more")
                name, message, _ = causes[-1]
                where = next((f for _, _, frames in reversed(causes) for f in frames if f[0].startswith("com.gempukku.")), None)
                if not any(c[0] in EXPECTED for c in causes) and any(frames for _, _, frames in causes):
                    place = "%s.%s" % (short(where[0]), re.sub(r"lambda\$(\w+)\$\d+", r"\1", where[1])) if where else "?"
                    self.add("%s at %s" % (short(name), place), message, time, near, games, "%s:%s" % (where[2], where[3]) if where else "?")
                trace = None

        for raw in stream:
            line = raw.decode("utf-8", "replace").rstrip("\r\n")
            head = HEAD.match(line)
            if head and trace and (line.startswith("Caused by: ") or not any(f for _, _, f in trace[0])):
                trace[0].append((head[1], head[2], []))
            elif head:
                finish()
                own = TIME.match(recent[-1]) if recent else None
                games = [g for r in recent for g in GAME.findall(r)] + GAME.findall(line)
                trace = ([(head[1], head[2], [])], " ".join(own.groups()) if own else when, not own, games[-1:])
            elif trace and FRAME.match(line):
                trace[0][-1][2].append(FRAME.match(line).groups())
            elif trace and re.match(r"^\s+(\.\.\. \d+ (more|common)|Suppressed: )", line):
                pass
            else:
                finish()
                time = TIME.match(line)
                if time:
                    when = " ".join(time.groups())
                plain = PLAIN.match(line)
                if plain:
                    self.add("log: " + clean(re.sub(r"Bot \S+", "Bot ...", plain[1]))[:90], line if time is None else "", when, time is None, GAME.findall(line), "")
                recent.append(line)
        finish()


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("logs", nargs="*", default=["-"])
    parser.add_argument("--json", action="store_true")
    parser.add_argument("--since", help="a file written with --json: show only new groups and new occurrences")
    args = parser.parse_args()
    groups = Groups()
    for name in args.logs or ["-"]:
        with opened(name) as stream:
            groups.read(stream)
    found = sorted(groups.groups.values(), key=lambda g: -g["count"])
    if args.since:
        with open(args.since) as before:
            known = {g["cause"]: g["count"] for g in json.load(before)}
        found = [dict(g, new=g["count"] - known.get(g["cause"], 0)) for g in found if g["count"] > known.get(g["cause"], 0)]
    if args.json:
        json.dump(found, sys.stdout, indent=1)
        print()
        return
    if not found:
        print("No errors." if not args.since else "Nothing new.")
    for g in found:
        print("%5d  %s%s" % (g["count"], g["cause"], "  (%d new)" % g["new"] if "new" in g else ""))
        print("       %s to %s%s" % (g["first"], g["last"], ", " + g["example"] if g["example"] else ""))
        if g["message"]:
            print("       " + g["message"])
        if g["games"]:
            print("       games: " + ", ".join(g["games"]))


if __name__ == "__main__":
    main()
