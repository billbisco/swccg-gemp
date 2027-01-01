"""tools/vps-deploy.sh with a local repository and stand-ins for docker, curl and systemctl. Run: python3 -m unittest tools/test_vps_deploy.py"""
import hashlib
import os
import subprocess
import tempfile
import unittest
from datetime import datetime, timedelta, timezone
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / "vps-deploy.sh"
JAR = "src/gemp-swccg-async/target/web.jar"
PAGE = "src/gemp-swccg-async/src/main/web/hall.html"
DOCKER = """#!/bin/bash
echo "docker $*" >> "$FAKE/log"
case "$*" in
  *XshowSettings*) echo "    java.version = 21.0.13.1" >&2;;
  *"mvn install"*) mkdir -p "$ROOT/src/gemp-swccg-async/target"; echo compiled > "$ROOT/src/gemp-swccg-async/target/web.jar";;
  *inspect*) echo 123;;
  *deploy/pause*|*deploy/status*|*deploy/resume*)
    live=$(cat "$FAKE/live" 2>/dev/null || echo 0)
    paused=true; [ "${*##* }" = resume ] && paused=false
    printf '{"paused":%s,"restartAt":0,"waitUntil":0,"liveTables":%s,"stuckTables":0,"warnings":[]}\\n' "$paused" "$live"
    ;;
esac
"""
CURL = """#!/bin/bash
for a; do url=$a; done
case "$url" in http://127.0.0.1*) cat "$FAKE/hall" 2>/dev/null || printf 200; exit;; esac
f="$FAKE/builds/${url##*/}"; [ -f "$f" ] || exit 22
while [ $# -gt 0 ]; do [ "$1" = -o ] && { cp "$f" "$2"; exit; }; shift; done; cat "$f"
"""


class Deploy(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.fake = Path(temporary.name)
        self.master, self.root = self.fake / "master", self.fake / "server"
        (self.fake / "bin").mkdir(); (self.fake / "builds").mkdir()
        for name, text in (("docker", DOCKER), ("curl", CURL), ("systemctl", "#!/bin/bash\n"), ("sleep", "#!/bin/bash\n")):
            (self.fake / "bin" / name).write_text(text); (self.fake / "bin" / name).chmod(0o755)
        self.git(self.fake, "init", "-q", "-b", "master", str(self.master))
        self.first = self.commit("one")
        self.git(self.fake, "clone", "-q", str(self.master), str(self.root))
        (self.root / JAR).parent.mkdir(parents=True)
        (self.root / JAR).write_text("jar one")
        # as on Play: the settings are a link to a file elsewhere
        (self.root / "src/.env").unlink(); (self.root / "src/.env").symlink_to("/root/secrets/play.env")
        self.last_game(minutes=60)

    def git(self, folder, *arguments):
        return subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t@example.invalid", *arguments], cwd=folder,
                              check=True, text=True, capture_output=True).stdout.strip()

    def commit(self, page):
        for name, text in ((PAGE, page), ("src/.env", "A=1\n"), ("src/docker-compose.yml", "x\n"), (".gitignore", "target\n")):
            path = self.master / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text)
        self.git(self.master, "add", "-A"); self.git(self.master, "commit", "-qm", page)
        return self.git(self.master, "rev-parse", "HEAD")

    def build(self, commit, text, java="21.0.13.1", checksum=None):
        (self.fake / "builds" / f"web-{commit}.jar").write_text(text)
        (self.fake / "builds" / f"web-{commit}.properties").write_text(
            f"commit={commit}\nsha256={checksum or hashlib.sha256(text.encode()).hexdigest()}\njava={java}\n")

    def last_game(self, minutes):
        at = datetime.now(timezone.utc) - timedelta(minutes=minutes)
        (self.fake / "access.log").write_text(f'1.1.1.1 - - [{at:%d/%b/%Y:%H:%M:%S +0000}] "POST /play/gemp-swccg-server/game/1 HTTP/2.0" 200 1\n')
        (self.fake / "live").write_text("0" if minutes >= 15 else "1")

    def deploy(self, *arguments, status=0, **settings):
        done = subprocess.run(["bash", str(SCRIPT), *arguments], text=True, capture_output=True, env={
            **os.environ, "PATH": f"{self.fake}/bin:{os.environ['PATH']}", "FAKE": str(self.fake), "ROOT": str(self.root),
            "LOCK": str(self.fake / "lock"), "BUILDS": "https://example.invalid/b", "QUIET_LOG": str(self.fake / "access.log"),
            "JAR_WAIT": "0", "TMPDIR": str(self.fake), **settings})
        self.assertEqual(status, done.returncode, done.stdout + done.stderr)
        self.assertEqual([], list((self.root / JAR).parent.glob("*.new*")))
        return done.stdout + done.stderr

    def now(self):
        log = (self.fake / "log").read_text() if (self.fake / "log").exists() else ""
        return (self.root / JAR).read_text(), (self.root / PAGE).read_text(), "mvn" in log, "docker restart" in log

    def test_the_jar_from_github_and_back_and_forward(self):
        second = self.commit("two"); self.build(second, "jar two")
        self.assertIn("DONE play", self.deploy("play"))
        self.assertEqual(("jar two", "two", False, True), self.now())
        self.assertTrue((self.root / "src/.env").is_symlink())

        self.assertIn("DONE play " + self.first[:7], self.deploy("back", "play"))
        self.assertEqual(("jar one", "one"), self.now()[:2])
        self.assertTrue((self.root / "src/.env").is_symlink())

        self.deploy("play")
        self.deploy("play")  # the same commit again: "back" still means the one before
        self.deploy("back", "play")
        self.assertEqual(("jar one", "one", False), self.now()[:3])

    def test_a_named_commit_and_none_older(self):
        second = self.commit("two"); self.build(second, "jar two")
        third = self.commit("three"); self.build(third, "jar three")
        self.deploy("test", second)
        self.assertEqual(("jar two", "two"), self.now()[:2])
        self.deploy("test")
        self.assertIn("already has a newer commit", self.deploy("test", second, status=1))
        self.assertEqual(("jar three", "three"), self.now()[:2])

    def test_without_a_fitting_jar_it_is_compiled_here(self):
        for page, build in (("none", None), ("java", {"java": "21.0.14"}), ("checksum", {"checksum": "0" * 64})):
            commit = self.commit(page)
            if build:
                self.build(commit, "never", **build)
            self.assertIn("compiled here", self.deploy("test"))
            self.assertEqual(("compiled\n", page, True, True), self.now())

    def test_nothing_changes_while_somebody_plays_or_another_deploy_runs(self):
        self.build(self.commit("two"), "jar two")
        self.last_game(minutes=1)
        waiting = subprocess.Popen(["bash", str(SCRIPT), "play"], text=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE, env={
            **os.environ, "PATH": f"{self.fake}/bin:{os.environ['PATH']}", "FAKE": str(self.fake), "ROOT": str(self.root),
            "LOCK": str(self.fake / "lock"), "BUILDS": "https://example.invalid/b", "QUIET_LOG": str(self.fake / "access.log"),
            "JAR_WAIT": "0", "TMPDIR": str(self.fake), "QUIET_STEP": "30"})
        try:
            waiting.wait(timeout=2)
            self.fail("Play deployed while a table was still live")
        except subprocess.TimeoutExpired:
            waiting.terminate()
            waiting.communicate()
        for leftover in (self.root / JAR).parent.glob("*.new*"):
            leftover.unlink()
        self.assertEqual(("jar one", "one", False, False), self.now())
        self.last_game(minutes=60)
        with open(self.fake / "lock", "w") as lock:
            subprocess.run(["flock", "-n", str(lock.fileno())], pass_fds=[lock.fileno()], check=True)
            self.assertIn("another vps-deploy", self.deploy("play", status=75))
        self.assertEqual(("jar one", "one", False, False), self.now())

    def test_a_server_that_does_not_answer_is_a_failure(self):
        self.build(self.commit("two"), "jar two")
        (self.fake / "hall").write_text("502")
        self.assertIn("Way back:", self.deploy("test", status=1))


    def assert_no_pause(self):
        log = (self.fake / "log").read_text() if (self.fake / "log").exists() else ""
        self.assertNotIn("deploy/pause", log)
        self.assertNotIn("deploy/resume", log)

    def test_play_deploy_back_and_quiet_check_never_pause(self):
        self.build(self.commit("two"), "jar two")
        self.assertIn("Play is quiet", self.deploy("play"))
        self.assertIn("Play is quiet", self.deploy("quiet-check"))

        self.last_game(minutes=1)
        self.deploy("back", "play", status=75, QUIET_MAX="0")
        self.assertEqual(("jar two", "two"), self.now()[:2])
        self.deploy("quiet-check", status=75, QUIET_MAX="0")
        self.deploy("play", status=75, QUIET_MAX="0")

        self.last_game(minutes=60)
        self.assertIn("Play is quiet", self.deploy("back", "play"))
        self.assert_no_pause()

        self.last_game(minutes=1)
        self.assertNotIn("Play is quiet", self.deploy("play", PLAY_NOW="1"))
        self.assertEqual(("jar two", "two"), self.now()[:2])
        self.assertNotIn("Play is quiet", self.deploy("back", "play", PLAY_NOW="1"))
        self.assert_no_pause()

    def test_manual_pause_status_and_resume_remain(self):
        self.deploy("pause", "play")
        self.deploy("status", "play")
        self.deploy("resume", "play")
        log = (self.fake / "log").read_text()
        for action in ("POST pause", "GET status", "POST resume"):
            method, name = action.split()
            self.assertIn(f"-X {method} http://127.0.0.1/gemp-swccg-server/deploy/{name}", log)

if __name__ == "__main__":
    unittest.main()
