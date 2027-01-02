#!/usr/bin/env python3
"""Browser checks of an undo in a live game. Needs Python Playwright with Chromium; no server.

    tools/undo-check.py folder

The folder is "undos" as written by the test tool ReplayBoardDump with undos: for each undo what a player's page heard up to
it (name-taken.xml.gz) and what it heard in a game with the same answers that never took the undone step (name-never.xml.gz).
Both are played on the page of a live game, as the server sends them, in both tables. Then the pages must show the same:
every card and where it is drawn, the battle, the numbers, the question; no script may fail.
"""
# run-checks: arguments {games}/undos
import importlib.util, os, re, sys, time, zlib
from check_browser import failed, sync_playwright

SPEC = importlib.util.spec_from_file_location("checks", os.path.join(os.path.dirname(os.path.abspath(__file__)), "table-browser-check.py"))
CHECKS = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(CHECKS)
FAILED = []

SHOWN = """() => {
  const shown = {};
  document.querySelectorAll('.card').forEach((e) => { const card = $(e).data('card'); if (!card || ['EXTRA', 'ANIMATION', 'DESTINY_ANIMATION', 'SPECIAL'].includes(card.zone)) return;
    const r = e.getBoundingClientRect(), original = gameViews.current !== 'new';
    shown['card ' + card.cardId] = [card.zone, card.blueprintId, card.owner, card.zone === 'AT_LOCATION' || card.zone === 'LOCATIONS' ? card.locationIndex : null, !!card.inverted, !!card.frozen]
      .concat(original ? [r.left, r.top, r.width, r.height].map(Math.round) : []).join(' '); });
  for (const name of ['battleLocationIndex', 'attackLocationIndex', 'duelOrLightsaberCombatLocationIndex', 'zoomedInLocationIndex', 'showSabaccHand', 'showRevealedSabaccHands', 'currentPlayerId'])
    shown[name] = String(ui[name]);
  shown.phase = $('.phase').text();
  shown.groups = [!!ui.battleGroupDiv, !!ui.attackGroupDiv, !!ui.duelOrLightsaberCombatGroupDiv].join();
  shown.statistics = ui.lastGameStats ? ui.lastGameStats.outerHTML : '';
  shown.question = $('#statsDisplay, .ui-dialog:visible, #smallDialog:visible').text().replace(/\\s+/g, ' ');
  if (gameViews.current === 'new') {
    // The table without the clocks and the last line of the log, which tells of the undo. See AFRESH.
    const table = document.querySelector('#newTable').cloneNode(true);
    table.querySelectorAll('.nt-last, .nt-log, .nt-chat, .nt-clock, [id^=clock]').forEach((e) => e.remove());
    shown.table = table.innerHTML;
  }
  return shown;
}"""


# The new table keeps an arrangement that still fits and does not make the panel of a fight smaller while it goes on, so
# that nothing jumps. Here both pages choose theirs afresh.
AFRESH = """() => { if (gameViews.current !== 'new') return; const v = gameViews.view;
  v.board[0].innerHTML = ''; v.html = v.blocksHtml = v.fightFor = v.fightShape = v.planFor = v.plan = v.share = null; v.crowd = 0; v.widths = {}; v.draw(TableModel.read(ui)); }"""


def read(path):
    return re.findall(r"<ge\b[^>]*?/>|<ge\b[^>]*?>.*?</ge>", zlib.decompress(open(path, "rb").read()).decode(), re.S)


def show(p, events, view, name):
    """The page of a live game that heard this. An answer is given to each question, so each is followed by the next events."""
    parts, part = [], []
    for event in events:
        if 'type="CI"' in event:
            continue  # only recordings have them
        part.append(event)
        if 'type="D"' in event:
            parts.append(part)
            part = []
    # Drawing after every question takes long: the last thirty one by one, the rest in larger parts
    early = [e for some in parts[:-30] for e in some if 'type="D"' not in e]
    chunks = [early[i:i + 400] for i in range(0, len(early), 400)] + parts[-30:] + ([part] if part else [])

    def server(what, parameters):
        return '<gameState cn="1">' + "".join(chunks[0]) + "</gameState>" if what == "/start" else '{}' if what == "/passing" else '<update cn="1"/>'

    started = time.time()
    with CHECKS.Page(p, "", (1280, 860), view, server=server) as t:
        t.page.evaluate("ui.animations.replaySpeed = 0.00001; ui.decisionFunction = () => {}; $.fx.off = true; 0")
        for chunk in chunks[1:]:
            t.page.evaluate("ui.cleanupDecision()")
            t.page.evaluate(CHECKS.FEED, "".join(chunk))
            t.page.wait_for_function("$('#main').queue().length === 0", timeout=120000)
        t.page.wait_for_timeout(1500)
        t.page.evaluate(AFRESH)
        t.page.wait_for_timeout(500)
        if "--time" in sys.argv:
            print(f"      {name}: {len(chunks)} parts, {time.time() - started:.0f} s", flush=True)
        live = t.page.evaluate("[ui.replayMode, gameViews.current]")
        return t.page.evaluate(SHOWN), t.errors, live, t.page.screenshot()


def around(one, other):
    """The first place where two texts differ."""
    one, other = str(one), str(other)
    at = max(0, len(os.path.commonprefix([one, other])) - 80)
    return [one[at:at + 300], other[at:at + 300]]


def main():
    folder = sys.argv[1]
    with sync_playwright() as p:
        for file in sorted(f for f in os.listdir(folder) if f.endswith("-taken.xml.gz")):
            name = file[:-len("-taken.xml.gz")]
            taken, never = read(os.path.join(folder, file)), read(os.path.join(folder, name + "-never.xml.gz"))
            for view in ("original", "new"):
                a, errors, live, picture = show(p, taken, view, name)
                b, more, _, other = show(p, never, view, name)
                wrong = {k: [b.get(k), a.get(k)] for k in sorted(set(a) | set(b)) if a.get(k) != b.get(k)}
                good = not wrong and not errors and not more and len(a) > 25 and live == [False, view]
                fight = a["battleLocationIndex"] != "null"
                print(("ok    " if good else "WRONG ") + f"{name}, {view}: {len(a)} things as if the step was never taken, {'in a battle' if fight else 'no battle'}"
                      + ("" if good else "   " + str([live, errors[:2], more[:2], {k: around(*v) for k, v in list(wrong.items())[:8]}])), flush=True)
                if not good:
                    FAILED.append(name)
                    failed(f"{name} {view} taken", picture)
                    failed(f"{name} {view} never", other)
    print("all right" if not FAILED else f"{len(FAILED)} wrong")
    sys.exit(1 if FAILED else 0)


if __name__ == "__main__":
    main()
