# Look checks

A look check is a prepared board in the real game page, for seeing whether a card *looks* right.
Test server only: `GEMP_WATCH_SCENARIOS=true`, and never on a Play host.

- The page: `/gemp-swccg/lookchecks.html` (sign in first; there is also a "Look checks" button in the hall).
- The boards: `LookChecks.java` in `gemp-swccg-server`. A look check names its cards, says where they lie, and lists the
  steps with the moves that carry them out.
- The tests: `LookChecksTests.java` plays the same moves on the same board. Add a test for every new look check.
- The answers: `replays/lookchecks/results.jsonl` under `application.root`; admins see them all at the foot of the page.

## Pictures without a person

`LOOK_USER=... LOOK_PASSWORD=... python3 tools/look/shots.py OUT besieged captive-fury:other`

plays each step in a browser and saves a picture after each, then one more after a reload. If the last two differ,
the page was told the wrong thing: that is how the sites of Retract The Bridge were found to leave their characters behind.

## A server on your own machine

1. MariaDB with a database `gemp-swccg` (user and password `gemp`), filled from
   `src/db-scripts/database_creation_script.sql` and `initial_user_setup.sql`.
2. The built server, started with `INTERNAL_PORT=8791 WEB_PATH=<repo>/src/gemp-swccg-async/src/main/web/`
   `APPLICATION_ROOT=<an empty folder> DB_CONTAINER_NAME=127.0.0.1 SESSION_COOKIE_SECURE=false`
   `CLASSIC_SIGNIN_ENABLED=true GEMP_WATCH_SCENARIOS=true`.
