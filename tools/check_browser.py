"""What the browser checks share: which browser they run in, and a picture of what went wrong (docs/browser-checks.md).

    ENGINE=firefox tools/undo-check.py ...     chromium (when nothing is said), firefox or webkit
    CHECK_PICTURES=folder                      a picture of every open page when a check fails or the script breaks off
"""
import asyncio, contextlib, http.server, logging, mimetypes, os, re, sys, threading, types
import playwright.sync_api

ENGINE = os.environ.get("ENGINE") or os.environ.get("BROWSER") or "chromium"
PICTURES = os.environ.get("CHECK_PICTURES")
MOST = 12    # pictures of one script; when more than that is wrong, the first ones tell why
_open, _taken = [], []
# A page that is closed while it still asks for something: a long story in the log about nothing
logging.getLogger("asyncio").addFilter(lambda r: not (r.exc_info and r.exc_info[0] is asyncio.CancelledError))


class _Waiting(http.server.BaseHTTPRequestHandler):
    """Playwright does not see the requests in WebKit for which a page stands still until they are answered (async: false, as when a
    deck is saved). They go out to this proxy, which hands them to the stand-in server of the newest page."""
    standins = []

    def answer(self):
        length = int(self.headers.get("Content-Length") or 0)
        request = types.SimpleNamespace(url=self.path, method=self.command, post_data=self.rfile.read(length).decode() if length else None)
        reply = {"status": 502}
        route = types.SimpleNamespace(request=request, fulfill=lambda **what: reply.update({"status": 200, **what}), abort=lambda *_: None)
        if self.standins:
            self.standins[-1](route)
        body = reply.get("body", "")
        body = body.encode() if isinstance(body, str) else body
        self.send_response(reply["status"])
        self.send_header("Content-Type", reply.get("content_type", "text/plain"))
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    do_GET = do_POST = do_DELETE = do_PUT = answer

    def log_message(self, *_):
        pass


def _with_proxy(browser):
    def heard(owner):
        route = owner.route

        def remember(pattern, answer, **more):
            _Waiting.standins.append(answer)
            return route(pattern, answer, **more)
        owner.route = remember
        return owner
    for name in ("new_page", "new_context"):
        make = getattr(browser, name)
        setattr(browser, name, lambda make=make, **more: heard(make(**more)))


def launch(playwright, **more):
    if ENGINE == "chromium":    # without it letters are wider on GitHub's machines than on a phone
        more["args"] = ["--font-render-hinting=none"] + more.get("args", [])
        if os.environ.get("CHROME"):    # another Chromium than Playwright's own
            more.setdefault("executable_path", os.environ["CHROME"])
    if ENGINE == "webkit":
        proxy = http.server.ThreadingHTTPServer(("127.0.0.1", 0), _Waiting)
        threading.Thread(target=proxy.serve_forever, daemon=True).start()
        more["proxy"] = {"server": "http://127.0.0.1:%d" % proxy.server_port, "bypass": "127.0.0.1,localhost"}
    browser = getattr(playwright, ENGINE).launch(**more)
    close = browser.close
    if ENGINE == "webkit":
        _with_proxy(browser)
    if ENGINE == "firefox":    # Playwright has no is_mobile there: a page has the width of the window, whether it says that it fits a phone or not
        for name in ("new_page", "new_context"):
            make = getattr(browser, name)
            setattr(browser, name, lambda make=make, **more: make(**{k: v for k, v in more.items() if k != "is_mobile"}))

    def closing(**how):
        if sys.exc_info()[1] is not None:
            failed("broke off")
        if browser in _open:
            _open.remove(browser)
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


def send_file(route, path):
    """Answers a request with a file of the web client. Playwright forgets the charset of an answer in WebKit, which then takes UTF-8 for
    Latin-1 (GEMP itself sends the charset); a mark at the start of the file says it too."""
    kind = mimetypes.guess_type(path)[0] or "text/plain"
    if not re.search(r"\.(js|css|html)$", path):
        return route.fulfill(path=path, content_type=kind)
    if ENGINE != "webkit":
        return route.fulfill(path=path, content_type=kind + "; charset=utf-8")
    with open(path, encoding="utf-8") as file:
        route.fulfill(body="\ufeff" + file.read(), content_type=kind)


def on_phones(*rows):
    """Rows (layout, phone): in Firefox without the phones. The deck builder knows a phone by its screen and its coarse pointer, and
    Playwright's Firefox, which is the one for computers, has neither."""
    return [row for row in rows if ENGINE != "firefox" or not row[-1]]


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
