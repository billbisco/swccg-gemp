#!/bin/bash
# Puts a commit of master on Test or Play. Installed on the server as /root/vps-deploy.sh.
#   vps-deploy.sh test|play [commit]    fetch the jar that GitHub built for the commit (default: newest), restart
#   vps-deploy.sh back test|play        the jar and the web pages from before the last deploy, restart
#   vps-deploy.sh pause|status|resume play
#   vps-deploy.sh quiet-check           wait until Play has no live tables, or the pause hour is up
# Status 75: another deploy is going; try again later.
#
# The jar comes from the release "server-builds" (.github/workflows/server-jar.yml). When there is none after JAR_WAIT
# seconds, or for another Java, it is compiled here as before; BUILD_HERE=1 does so at once. That needs about 2 GB of memory.
# Only for an emergency (Play is down): PLAY_NOW=1 vps-deploy.sh play
set -euo pipefail

BUILDS="${BUILDS:-https://github.com/billbisco/swccg-gemp/releases/download/server-builds}"
QUIET_LOG="${QUIET_LOG:-/var/log/nginx/access.log}"
LOCK="${LOCK:-/root/.vps-deploy.lock}"

last_game() {  # time of the last game request; the older log is read when today's has none yet
  local f l=""
  for f in "$QUIET_LOG" "$QUIET_LOG.1"; do
    [ -r "$f" ] || continue
    l=$(grep -a '/play/gemp-swccg-server/game/' "$f" | tail -1 | sed -E 's/^[^[]*\[([^]]*)\].*/\1/; s#/# #g; s/:/ /') || true
    [ -n "$l" ] && break
  done
  if [ -n "$l" ]; then date -d "$l" +%s; else echo 0; fi
}
# Play: 10 minutes without any game request before the restart. A deploy without this wait cut off a running game
# on 25 December 2026. Gives up after 2 hours. Used only until Play has the pause control.
wait_quiet() {
  local end=$(( $(date +%s) + ${QUIET_MAX:-7200} )) t
  while :; do
    t=$(last_game)
    [ $(( $(date +%s) - t )) -ge "${QUIET_FOR:-600}" ] && { echo "Play is quiet: last game request $(date -u -d "@$t" +%FT%TZ)"; return 0; }
    [ "$(date +%s)" -ge "$end" ] && { echo "somebody is still playing; Play was not touched, try again later" >&2; exit 75; }
    echo "waiting: last game request $(date -u -d "@$t" +%TZ)"; sleep "${QUIET_STEP:-30}"
  done
}
play_api() {  # method path; talks to Play from inside its container
  docker exec "${APP:-gemp_swccg_app_1}" curl -fsS -X "$1" "http://127.0.0.1/gemp-swccg-server/deploy/$2"
}
json_field() {
  python3 -c "import json,sys; d=json.load(sys.stdin); v=d.get(sys.argv[1]);
print('' if v is None else (', '.join(v) if isinstance(v, list) else v))" "$1"
}
pause_play() {
  local out
  out=$(play_api POST pause) || return 1
  echo "$out" | python3 -c "import json,sys; d=json.load(sys.stdin); raise SystemExit(0 if d.get('paused') else 1)" || return 1
  echo "$out"
}
wait_paused() {
  local status live until now
  status=$(play_api GET status) || return 1
  echo "$status" | json_field warnings | sed '/^$/d; s/^/warning: /'
  until=$(echo "$status" | json_field waitUntil)
  [ -n "$until" ] && [ "$until" != 0 ] || until=$(( ($(date +%s) + ${PAUSE_WAIT:-3600}) * 1000 ))
  while :; do
    status=$(play_api GET status) || return 1
    live=$(echo "$status" | json_field liveTables)
    echo "waiting: live tables ${live:-?}; restart at $(echo "$status" | json_field restartAt)"
    [ "${live:-1}" = 0 ] && return 0
    now=$(( $(date +%s) * 1000 ))
    [ "$now" -ge "$until" ] && { echo "the pause hour is up; restarting Play"; return 0; }
    sleep "${QUIET_STEP:-30}"
  done
}
PAUSED=0
quiet() {
  if [ "$TARGET" = play ] && [ "${PLAY_NOW:-0}" != 1 ]; then
    if pause_play >/dev/null 2>&1; then PAUSED=1; wait_paused; else wait_quiet; fi
  fi
}
resume_if_paused() {
  if [ "${PAUSED:-0}" = 1 ]; then play_api POST resume >/dev/null || true; PAUSED=0; fi
}

usage() { sed -n 3,7p "$0" >&2; exit 1; }
BACK=0
[ "${1:-}" = quiet-check ] && { TARGET=play; APP=gemp_swccg_app_1; if play_api GET status >/dev/null 2>&1; then wait_paused; else wait_quiet; fi; exit 0; }
[ "${1:-}" = back ] && { BACK=1; shift; }
if [ "${1:-}" = pause ] || [ "${1:-}" = status ] || [ "${1:-}" = resume ]; then
  [ "${2:-}" = play ] || usage
  case "$1" in
    pause) pause_play; echo; exit 0;;
    status) play_api GET status; echo; exit 0;;
    resume) play_api POST resume; echo; exit 0;;
  esac
fi
TARGET="${1:-}"
case "$TARGET" in
  test) ROOT="${ROOT:-/opt/swccg-gemp-test}"; APP=gemp_swccg_app_2; PORT=17002;;
  play) ROOT="${ROOT:-/opt/gemp-swccg}"; APP=gemp_swccg_app_1; PORT=17001;;
  *) usage;;
esac
cd "$ROOT"
JAR="$ROOT/src/gemp-swccg-async/target/web.jar"

one_deploy() {  # one at a time: two at once spoiled a build on 4 November 2026
  exec 9>"$LOCK"
  flock -n 9 || { echo "another vps-deploy is running; try again when it finishes (lock: $LOCK)" >&2; exit 75; }
}

# The jar of commit $1 as $NEW, checked. Status 1: there is none that fits.
fetch_jar() {
  local about end=$(( $(date +%s) + ${JAR_WAIT:-900} )) java here
  [ "${BUILD_HERE:-0}" = 1 ] && return 1
  until about=$(curl -fsSL --max-time 30 "$BUILDS/web-$1.properties" 2>/dev/null); do
    [ "$(date +%s)" -ge "$end" ] && { echo "WARN: GitHub has no jar for $1" >&2; return 1; }
    echo "waiting for GitHub to build ${1:0:9}"; sleep "${JAR_STEP:-20}"
  done
  java=$(sed -n 's/^java=//p' <<< "$about")
  here=$(docker exec "$APP" java -XshowSettings:properties -version 2>&1 | sed -n 's/^ *java.version = //p')
  [ "$java" = "$here" ] || { echo "WARN: the jar was built with Java $java, $APP has $here" >&2; return 1; }
  mkdir -p "$(dirname "$JAR")"
  curl -fsSL --retry 3 --max-time 600 -o "$NEW" "$BUILDS/web-$1.jar" || { echo "WARN: the jar could not be fetched" >&2; return 1; }
  sha256sum --quiet -c <<< "$(sed -n 's/^sha256=//p' <<< "$about")  $NEW" || { echo "WARN: the jar has a wrong checksum" >&2; rm -f "$NEW"; return 1; }
  echo "jar for ${1:0:9}: $(du -h "$NEW" | cut -f1), Java $java"
}

# Moves the files to a commit with git $@ and keeps the server's own settings on top.
move_files() {
  local patch; patch=$(mktemp "${TMPDIR:-/tmp}/$TARGET-local.XXXXXX")  # readable for root only
  echo "before: $(git log -1 --format='%h %s')"
  git diff > "$patch"
  git checkout -- src/.env src/docker-compose.yml src/gemp-swccg-async/src/main/web
  git "$@"
  if [ -s "$patch" ] && ! git apply --3way "$patch"; then
    echo "WARN: 3way apply failed, trying reject mode" >&2
    git apply --reject "$patch" || true
  fi
  rm -f "$patch"
  echo "after: $(git log -1 --format='%h %s')"
  git status -sb
}

compile_here() {
  echo "==> maven in $APP"
  # Builds yield to live services when the CPU is full. nice = below the game server in the same container; the weight
  # (Test only, Play must keep its full share) = below the wiki and Play. The restart makes a new scope with the default
  # weight again; the trap covers a failed build.
  if [ "$TARGET" = test ]; then
    SCOPE="docker-$(docker inspect -f '{{.Id}}' "$APP").scope"
    trap 'systemctl set-property --runtime "$SCOPE" CPUWeight=100 2>/dev/null || true' EXIT
    systemctl set-property --runtime "$SCOPE" CPUWeight=25 || true
  fi
  docker exec -w /opt/gemp-swccg/src "$APP" nice -n 10 mvn install -DskipTests
  docker exec "$APP" test -f /opt/gemp-swccg/src/gemp-swccg-async/target/web.jar
}

restart() {
  echo "==> restart $APP"
  docker restart "$APP"
  sleep "${START_WAIT:-8}"
  docker ps --filter "name=$APP" --format '{{.Names}} {{.Status}} {{.Ports}}'
  echo "==> hall page"
  local code=000 i
  for i in $(seq 1 36); do   # up to 3 minutes: the server needs a while after a restart
    code=$(curl -s -o /dev/null -w "%{http_code}" "http://127.0.0.1:${PORT}/gemp-swccg/hall.html" || true)
    [ "$code" = 200 ] && break; sleep 5
  done
  echo "hall:$code"
  [ "$code" = 200 ] || { echo "FAILED $TARGET: the hall page does not answer; look at docker logs $APP. Way back: $0 back $TARGET" >&2; exit 1; }
  echo "DONE $TARGET $(git rev-parse --short HEAD)"
}

if [ "$BACK" = 1 ]; then
  [ -f "$JAR.before" ] && [ -f "$JAR.before.commit" ] || { echo "there is no jar from before" >&2; exit 1; }
  to=$(cat "$JAR.before.commit"); quiet; one_deploy
  echo "==> $TARGET back to ${to:0:9}"
  now=$(git rev-parse HEAD)
  move_files reset -q --keep "$to"
  mv "$JAR" "$JAR.swap"; mv "$JAR.before" "$JAR"; mv "$JAR.swap" "$JAR.before"; echo "$now" > "$JAR.before.commit"
  restart; resume_if_paused; exit 0
fi

# another deploy may fetch in the same second: then once more
for i in 1 2 3 4 5; do git fetch -q origin master && break; [ $i = 5 ] && exit 1; sleep 5; done
TO=$(git rev-parse --verify "${2:-origin/master}^{commit}")
git merge-base --is-ancestor "$TO" origin/master || { echo "$TO is not on master" >&2; exit 1; }
not_older() { git merge-base --is-ancestor HEAD "$TO" || { echo "$TARGET already has a newer commit than ${TO:0:9}; use: $0 back $TARGET" >&2; exit 1; }; }
not_older
echo "==> $TARGET $ROOT $APP ${TO:0:9}"
# First the slow part, without the lock and before the wait: from the quiet moment to the restart it is a few seconds.
NEW="$JAR.new.$$"
trap 'rm -f "$NEW"; resume_if_paused' EXIT
if fetch_jar "$TO"; then ready=1; else ready=0; echo "it will be compiled here"; fi
quiet
one_deploy
not_older
# for "back"; a second deploy of the same commit keeps the older one
if [ -f "$JAR" ] && [ "$(git rev-parse HEAD)" != "$TO" ]; then cp -f "$JAR" "$JAR.before"; git rev-parse HEAD > "$JAR.before.commit"; fi
move_files merge -q --ff-only "$TO"
# a rename: the running server keeps its open jar until the restart
if [ $ready = 1 ]; then mv "$NEW" "$JAR"; else compile_here; fi
restart
resume_if_paused
