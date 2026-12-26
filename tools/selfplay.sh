#!/bin/bash
# Bots play whole random games with random decks of every card and report crashes, games that stop, lost cards and wrong endings.
# usage: tools/selfplay.sh <first seed> <games> <output folder> [minutes] [kind of game]
# Kinds: all (default; decks of 60 cards), short (small decks, played to the end), seats (three to six players),
# a file with one card id per line, or a file of decks that people played (tools/selfplay-decks.py makes it, docs/deck-catalogue.md).
# Needs Java 21 and maven; it compiles what is not compiled yet.
# A seed replays a game of its kind: tools/selfplay.sh <seed> 1 <output folder> 10 <kind>
# Read <output folder>/groups.txt first: failures with the same cause together. <seed>.txt has all about one game.
# Status 0: nothing found, 1: failures, 3: a game hangs, see failures.tsv.
set -euo pipefail
[ $# -ge 3 ] || { sed -n 2,9p "$0"; exit 2; }
root=$(cd "$(dirname "$0")/../src" && pwd)
mkdir -p "$3"; out=$(cd "$3" && pwd)
kind=${5:-all}
[ -f "$kind" ] && kind=$(cd "$(dirname "$kind")" && pwd)/$(basename "$kind")
libs=${SELFPLAY_CLASSPATH:-}
if [ -z "$libs" ]; then
  # with the modules it needs (-am), so nothing has to be installed; the server is built last and its class path stays in the file
  mvn -B -q -f "$root/pom.xml" -pl gemp-swccg-server -am test-compile dependency:build-classpath \
    -Dmdep.outputFile="$out/classpath.txt" -Dmdep.includeScope=test >&2
  libs=$(tr ':' '\n' < "$out/classpath.txt" | grep '\.jar$' | grep -v gemp-swccg- | paste -sd:)
fi
classes=""
for module in common logic cards server; do classes="$classes$root/gemp-swccg-$module/target/classes:"; done
# as in the manifest of web.jar: saved games are read and written with these
opens=""
for package in util lang util.concurrent util.concurrent.atomic util.regex lang.invoke; do opens="$opens --add-opens=java.base/java.$package=ALL-UNNAMED"; done
# SELFPLAY_OPTIONS: further options, for example to measure big decks (docs/large-games.md)
exec java $opens ${SELFPLAY_OPTIONS:-} -XX:-OmitStackTraceInFastThrow -Xmx1500m -cp "$root/gemp-swccg-server/target/test-classes:$classes$libs" com.gempukku.swccgo.ai.RandomPlayFuzzer "$kind" "$1" "$2" "$out" "${4:-60}"
