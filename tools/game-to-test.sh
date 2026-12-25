#!/bin/bash
# Plays a captured game again up to the point where it went wrong, and writes a JUnit test of it (docs/errors.md).
#   tools/game-to-test.sh capture.json                  only look: the same fault? what was on the table?
#   tools/game-to-test.sh capture.json FrozenAssetsNpe  also write captured/FrozenAssetsNpeTests.java and its capture file
# A capture is a file from Admin > Problem Reports. Uses the built server (web.jar), or the classpath in CP.
set -eu
here=$(cd "$(dirname "$0")/.." && pwd)
CP=${CP:-$here/src/gemp-swccg-async/target/web.jar}
[ $# -ge 1 ] || { sed -n '2,5p' "$0"; exit 2; }
[ $# -eq 1 ] || set -- "$1" "$2" "$here/src/gemp-swccg-server"
exec java -Xmx1500m -cp "$CP" com.gempukku.swccgo.game.capture.GameToTest "$@"
