#!/bin/bash
# Bots play whole random games with random decks of every card and report crashes, games that stop and lost cards.
# usage: tools/selfplay.sh <first seed> <games> <output folder> [minutes] [pool file, default: every card]
# Needs built classes: mvn -q -f src/pom.xml test-compile (once, and after every change).
# A seed replays a game: tools/selfplay.sh <seed> 1 <output folder>
# Read <output folder>/groups.txt first: failures with the same cause together. Status 3: a game hangs, see failures.tsv.
set -eu
[ $# -ge 3 ] || { sed -n 2,7p "$0"; exit 1; }
root=$(cd "$(dirname "$0")/../src" && pwd)
mkdir -p "$3"; out=$(cd "$3" && pwd)
libs=${SELFPLAY_CLASSPATH:-}
if [ -z "$libs" ]; then
  mvn -q -f "$root/pom.xml" -pl gemp-swccg-server dependency:build-classpath -Dmdep.outputFile="$out/classpath.txt" -Dmdep.includeScope=test >&2
  libs=$(tr ':' '\n' < "$out/classpath.txt" | grep -v gempukku | paste -sd:)
fi
classes=""
for module in common logic cards server; do classes="$classes$root/gemp-swccg-$module/target/classes:"; done
# as in the manifest of web.jar: saved games are read and written with these
opens=""
for package in util lang util.concurrent util.concurrent.atomic util.regex lang.invoke; do opens="$opens --add-opens=java.base/java.$package=ALL-UNNAMED"; done
exec java $opens -XX:-OmitStackTraceInFastThrow -Xmx1500m -cp "$root/gemp-swccg-server/target/test-classes:$classes$libs" com.gempukku.swccgo.ai.RandomPlayFuzzer "${5:-all}" "$1" "$2" "$out" "${4:-60}"
