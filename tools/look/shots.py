"""Opens look checks (lookchecks.html) in a browser, plays every step and saves a picture after each.

    python3 tools/look/shots.py OUT_FOLDER [look-check-id[:other] ...]

LOOK_SERVER is a running Test-like server (default http://localhost:8791), LOOK_USER and LOOK_PASSWORD an account on it;
without them it plays as a guest.
A last picture is taken after reloading the page: it must show the same table as the one before it.
See tools/look/README.md for starting such a server on your own machine.
"""
import os
import sys

from playwright.sync_api import sync_playwright

SERVER = os.environ.get("LOOK_SERVER", "http://localhost:8791")
QUIET = "()=>window.ui && ui.pendingDecisionId != null && $('#main').queue().length == 0"


def settle(page, pause):
    page.wait_for_function(QUIET, timeout=60000)
    page.wait_for_timeout(pause)


def play(browser, out, name, other):
    context = browser.new_context(viewport={"width": 1440, "height": 900})
    if os.environ.get("LOOK_USER"):
        answer = context.request.post(SERVER + "/gemp-swccg-server/login", headers={"Origin": SERVER},
                                      form={"login": os.environ["LOOK_USER"], "password": os.environ["LOOK_PASSWORD"]})
        if not answer.ok:
            sys.exit("Sign-in failed: %d" % answer.status)
    page = context.new_page()
    page.on("pageerror", lambda error: print("  page error:", error))
    page.goto(SERVER + "/gemp-swccg/lookchecks.html")
    page.click("#%s button%s" % (name, ":not(.open)" if other else ".open"))
    page.wait_for_selector("#lookCheck")
    label = name + ("-other" if other else "")

    def picture(step):
        page.click(".lc-fold")
        page.screenshot(path=os.path.join(out, "%s-%s.png" % (label, step)))
        print("  ", label, step)

    settle(page, 3000)
    picture(0)
    steps = page.locator("#lookCheck ol li").count()
    for step in range(1, steps + 1):
        page.click(".lc-fold")
        if not page.is_visible("text=Do this step for me"):
            page.click(".lc-fold")
            break
        page.click("text=Do this step for me")
        page.wait_for_function("()=>!$('#lookCheck button[disabled]').length", timeout=90000)
        settle(page, 2500)
        picture(step)
    page.reload()
    page.wait_for_selector("#lookCheck")
    settle(page, 3000)
    picture("reload")
    context.close()


def main():
    out, names = sys.argv[1], sys.argv[2:]
    os.makedirs(out, exist_ok=True)
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(args=["--font-render-hinting=none"])
        for asked in names:
            name, _, seat = asked.partition(":")
            print(asked)
            play(browser, out, name, seat == "other")
        browser.close()


if __name__ == "__main__":
    main()
