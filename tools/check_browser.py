"""What the browser checks share: which browser they run in, and a picture of what went wrong (docs/browser-checks.md).

    ENGINE=firefox tools/undo-check.py ...     chromium (when nothing is said), firefox or webkit
    CHECK_PICTURES=folder                      a picture of every open page when a check fails or the script breaks off
"""
import contextlib, os, re, sys
import playwright.sync_api

ENGINE = os.environ.get("ENGINE") or os.environ.get("BROWSER") or "chromium"
PICTURES = os.environ.get("CHECK_PICTURES")
MOST = 12    # pictures of one script; when more than that is wrong, the first ones tell why
_open, _taken = [], []


def launch(playwright, **more):
    browser = getattr(playwright, ENGINE).launch(**more)
    close = browser.close
    if ENGINE == "firefox":    # Playwright has no is_mobile there: a page has the width of the window, whether it says that it fits a phone or not
        for name in ("new_page", "new_context"):
            make = getattr(browser, name)
            setattr(browser, name, lambda make=make, **more: make(**{k: v for k, v in more.items() if k != "is_mobile"}))

    def closing(**how):
        if sys.exc_info()[1] is not None:
            failed("broke off")
        if browser in _open:
            _open.remove(browser)
        for context in browser.contexts:    # or Playwright complains about requests that nobody answers any more
            context.unroute_all(behavior="ignoreErrors")
            for page in context.pages:
                page.unroute_all(behavior="ignoreErrors")
        close(**how)
    browser.close = closing
    _open.append(browser)
    return browser


@contextlib.contextmanager
def sync_playwright():
    with playwright.sync_api.sync_playwright() as p:
        try:
            yield p
        except Exception:
            failed("broke off")
            raise
        for browser in list(_open):
            browser.close()


def failed(what, picture=None):
    """Call it right after a check went wrong, while its page is open; or with a picture that was taken before."""
    if not PICTURES:
        return
    script = os.path.basename(sys.argv[0]).replace(".py", "")
    pages = [page for browser in _open for context in browser.contexts for page in context.pages]
    for take in [lambda: picture] if picture else [lambda page=page: page.screenshot(timeout=10000) for page in pages]:
        if len(_taken) >= MOST:
            return
        name = "%s-%02d-%s.png" % (script, len(_taken) + 1, re.sub(r"\W+", "-", what).strip("-").lower()[:60])
        try:
            data = take()
        except Exception as e:    # the page may be gone, or busy; the check has failed anyway
            print("      no picture: " + str(e).split("\n")[0], flush=True)
            continue
        os.makedirs(PICTURES, exist_ok=True)
        with open(os.path.join(PICTURES, name), "wb") as file:
            file.write(data)
        _taken.append(name)
        print("      picture: " + name, flush=True)
