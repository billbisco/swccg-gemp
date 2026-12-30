# Deploying to Test and Play

GitHub builds the server's jar for every commit on `master` (`.github/workflows/server-jar.yml`) and keeps the newest 15 in the release `server-builds`. `tools/vps-deploy.sh` on the server fetches the jar, checks it, moves the web pages to the same commit and restarts the container. Nothing is compiled on the server, which needed about 2 GB of memory and four to six minutes each for Test and for Play.

```
/root/vps-deploy.sh test                # the newest commit on master
/root/vps-deploy.sh play                # waits for 10 minutes without game requests, then restarts Play; never pauses games
/root/vps-deploy.sh status play         # paused state, live tables, stuck tables, warnings, restart time
/root/vps-deploy.sh pause play          # stop new games and show the restart time
/root/vps-deploy.sh resume play         # let games start again
/root/vps-deploy.sh play <commit>       # exactly this commit, for example the one that Test has
/root/vps-deploy.sh back play           # the jar and the pages from before the last deploy
```

- **Play deploys never pause new games** (Bill, 2026-12-30). This includes rollback (`back play`). `pause play` is only a manual command.
- **No quiet moment:** Play deploys, `back play` and `quiet-check` stop with exit status 75 after 2 hours and do not touch Play. `PLAY_NOW=1` skips the wait, only for an emergency (Play is down).
- **Right after a merge** the jar is not there yet. The script waits for it, 15 minutes at most.
- **No jar, or one for another Java:** it compiles on the server as before. `BUILD_HERE=1` does so at once, for example when GitHub is down.
- **Java:** the workflow uses the newest Amazon Corretto 21. When the container has an older one, the script says so and compiles. Then make the container's image new.
- **`back` does not touch the database.** A deploy that changed tables may need more.
- After `back`, the next deploy goes to the newest commit again. Revert the bad change on `master` first.

## Installing this version of the script

As root on the server:

```
cp -p /root/vps-deploy.sh /root/vps-deploy.sh.before-jar
git -C /opt/swccg-gemp-test fetch -q origin master
git -C /opt/swccg-gemp-test show origin/master:tools/vps-deploy.sh > /root/vps-deploy.sh.new
bash -n /root/vps-deploy.sh.new && chmod 755 /root/vps-deploy.sh.new && mv /root/vps-deploy.sh.new /root/vps-deploy.sh
/root/vps-deploy.sh test                # must say "jar for …" and "DONE test", with no line "==> maven"
/root/vps-deploy.sh back test && /root/vps-deploy.sh test
# undo: mv /root/vps-deploy.sh.before-jar /root/vps-deploy.sh
```
