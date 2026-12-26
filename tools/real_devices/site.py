"""GEMP's own pages of this checkout over HTTP, for browsers that Playwright can't steer.

The answers are those of the other checks: the hall and the deck builder of hall-phone-check.py and deck-undo-check.py,
the full game table of table-perf-check.py. Nothing is asked from any other computer, and the pages are not allowed to.
"""
import functools, http.server, importlib.util, io, itertools, json, mimetypes, os, queue, re, sys, threading, time, urllib.parse, zlib
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.dirname(HERE)
WEB = os.environ.get("REAL_WEB") or os.path.join(TOOLS, "../src/gemp-swccg-async/src/main/web")
# Whatever a page wants from another site is refused by the browser itself
ONLY_HERE = "default-src 'self' 'unsafe-inline' 'unsafe-eval' data: blob:"


def load(name):
    """A check script as a module: it must not take our command line for its own."""
    argv, sys.argv = sys.argv, sys.argv[:1]
    try:
        spec = importlib.util.spec_from_file_location(name.replace("-", "_"), os.path.join(TOOLS, name + ".py"))
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        return module
    finally:
        sys.argv = argv


undo, phone, perf = load("deck-undo-check"), load("hall-phone-check"), load("table-perf-check")


def player():
    """One account: the deck builder's cards, with the tables and decks of the hall on phones."""
    server, hall = undo.Server(), phone.server()
    server.options, server.tables, server.library, server.mine = hall.options, hall.tables, hall.library, hall.mine
    for deck in server.mine:
        server.kept[deck["name"]] = (["1_3", "1_3", "1_4", "1_5"], [])
    return server


@functools.lru_cache(None)
def card(path):
    """A picture instead of the card's: its number on a colour of its own. A JPEG, as the real ones; browsers don't agree on how to stretch an SVG."""
    if "pixel" in path:      # the clear one that lies over every card
        out = io.BytesIO()
        Image.new("RGBA", (1, 1), (0, 0, 0, 0)).save(out, "PNG")
        return out.getvalue()
    small = "/thumb/" in path
    picture = Image.new("RGB", (350, 490), "hsl(%d, 35%%, 32%%)" % (zlib.crc32(path.encode()) % 360))
    draw = ImageDraw.Draw(picture)
    draw.rectangle((12, 12, 337, 477), outline="#dddddd", width=5)
    draw.multiline_text((30, 40), os.path.splitext(os.path.basename(path))[0].replace("-", "\n")[:60], fill="white", font=ImageFont.load_default(44))
    out = io.BytesIO()
    (picture.resize((200, 280)) if small else picture).save(out, "JPEG", quality=70)
    return out.getvalue()


class Site:
    def __init__(self, port=0, address="127.0.0.1"):
        self.player, self.perf = player(), perf
        self.events, self.answers = {}, []     # of each game: what it still has to tell; and (game, decision, answer)
        self.page, self.at, self.asked, self.replies, self.news = None, None, None, {}, threading.Condition()
        self.numbers, site = itertools.count(1), self

        class Handler(http.server.BaseHTTPRequestHandler):
            protocol_version = "HTTP/1.1"

            def log_message(self, *_):
                pass

            def send(self, body, kind="text/xml", status=200, **headers):
                body = body.encode() if isinstance(body, str) else body
                self.send_response(status)
                self.send_header("Content-Type", kind)
                self.send_header("Content-Length", str(len(body)))
                for name, value in {"Cache-Control": "no-store", **{k.replace("_", "-"): v for k, v in headers.items()}}.items():
                    self.send_header(name, value)
                self.end_headers()
                self.wfile.write(body)

            def do_GET(self):
                site.answer(self, b"")

            def do_POST(self):
                site.answer(self, self.rfile.read(int(self.headers.get("Content-Length") or 0)))

        class Server(http.server.ThreadingHTTPServer):
            daemon_threads = True

            def handle_error(self, *_):
                pass   # a page that was closed

        self.server = Server((address, port), Handler)
        self.port = self.server.server_port
        threading.Thread(target=self.server.serve_forever, daemon=True).start()

    def send(self, game, events):
        self.events.setdefault(game, queue.Queue()).put(events)

    # ---- what a page asks for

    def answer(self, http, body):
        parts = urllib.parse.urlparse(http.path)
        path, query = urllib.parse.unquote(parts.path), dict(urllib.parse.parse_qsl(parts.query))
        if path == "/lab/next":
            return http.send(json.dumps(self.next(query)), "application/json")
        if path == "/lab/answer":
            with self.news:
                self.replies[query["id"]] = json.loads(body)
                if self.asked and str(self.asked["id"]) == query["id"]:
                    self.asked = None
                self.news.notify_all()
            return http.send("{}", "application/json")
        if path.startswith("/gemp-swccg-server"):
            form = dict(urllib.parse.parse_qsl(body.decode("utf-8", "replace"), keep_blank_values=True))
            return self.game(http, path[len("/gemp-swccg-server"):] or "/", query, form)
        if path.startswith(("/cards/", "/gemp/", "/packs/")):
            return http.send(card(path), "image/png" if "pixel" in path else "image/jpeg", Cache_Control="public, max-age=31536000")
        local = os.path.realpath(os.path.join(WEB, path[len("/gemp-swccg/"):])) if path.startswith("/gemp-swccg/") else ""
        if not os.path.isfile(local) or not local.startswith(os.path.realpath(WEB) + os.sep):
            return http.send("", "text/plain", 404)
        kind = mimetypes.guess_type(local)[0] or "application/octet-stream"
        data = open(local, "rb").read()
        if local.endswith(".html"):
            script = open(os.path.join(HERE, "page.js"), "rb").read()
            data = re.sub(rb"<head[^>]*>", lambda m: m[0] + b"<script>" + script + b"</script>", data, count=1, flags=re.I)
            return http.send(data, "text/html; charset=utf-8", Content_Security_Policy=ONLY_HERE)
        if local.endswith((".js", ".css")):
            kind += "; charset=utf-8"
        http.send(data, kind, Cache_Control="public, max-age=3600")

    def game(self, http, path, query, form):
        """What GEMP's server would say."""
        if path == "/deck/list" and "index.html" in (http.headers.get("Referer") or ""):
            return http.send("", "text/plain", 401)      # the sign-in page is for somebody who is not signed in
        if path == "/testAccounts":
            return http.send("", "text/plain", 404)
        if path == "/":
            return http.send("There are 12 players in the game hall<br>and 3 games being played", "text/html")
        if path.startswith("/playNow"):
            return http.send(json.dumps({"enabled": True, "loggedIn": False, "games": []}), "application/json")
        if path.startswith("/chat/"):
            if http.command == "POST":
                time.sleep(8)
            return http.send('<chat roomName="Game Hall"/>')
        if path == "/hall/update":
            time.sleep(8)
            return http.send(undo.hall.xml("hall", {"channelNumber": 1, "privateGamesEnabledBoolean": "true", "aiTablesEnabledBoolean": "true", "serverTimeMs": undo.hall.NOW}))
        game = re.fullmatch(r"/game/(\d+)", path)
        if game and http.command == "GET":
            return http.send('<gameState cn="1">' + perf.board() + "</gameState>")
        if game:
            if form.get("decisionId"):
                self.answers.append((game[1], form["decisionId"], form.get("decisionValue", "")))
            try:
                events = self.events.setdefault(game[1], queue.Queue()).get(timeout=5)
            except queue.Empty:
                events = ""
            try:
                return http.send('<update cn="1">' + events + "</update>")
            except OSError:
                return self.send(game[1], events)       # nobody was there any more: the next question gets it
        if path.endswith("/passing") or path == "/cardFacts" and "ids" not in query:
            return http.send("{}", "application/json")
        kind, text = self.player.answer(http.command, path, query, form)
        http.send(text, kind)

    # ---- the check speaks to the page

    def next(self, query):
        """The page waits here for something to do. Only the page that came last gets anything."""
        with self.news:
            if query["page"] != self.page:
                if self.page and query["page"] < self.page:
                    return {"gone": True}
                self.page, self.at, self.asked = query["page"], query["at"], None
                self.news.notify_all()
            until = time.time() + 4
            while time.time() < until:
                if self.page != query["page"]:
                    return {"gone": True}
                if self.asked:
                    return self.asked      # again and again until it is answered: a browser may have dropped it
                self.news.wait(until - time.time() if until > time.time() else 0)
            return {}

    def arrived(self, wanted, before=None, seconds=60):
        """Waits until a new page whose address has wanted in it speaks."""
        until = time.time() + seconds
        with self.news:
            while not (self.page and self.page != before and wanted in self.at):
                if time.time() > until:
                    raise TimeoutError("the page %s did not come; the last one was %s" % (wanted, self.at))
                self.news.wait(1)

    def run(self, code, *more, seconds=20):
        """The value of a function in the page (it may be async)."""
        with self.news:
            number = str(next(self.numbers))
            self.asked = {"id": number, "code": code, "with": more}
            self.news.notify_all()
            until = time.time() + seconds
            while number not in self.replies:
                if time.time() > until:
                    self.asked = None
                    raise TimeoutError("the page did not answer: " + code[:80])
                self.news.wait(1)
            reply = self.replies.pop(number)
        if "error" in reply:
            raise RuntimeError("in the page: %s\n%s" % (reply["error"][:400], code[:200]))
        return reply["value"]
