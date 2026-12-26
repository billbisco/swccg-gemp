"""The phones and tablets themselves: an iPhone or iPad in Apple's simulator, an Android one in Google's emulator.

Each has the same few things: open an address in its own browser, tap, swipe, type, turn, go to the background and
come back, take a picture. Everything is in points: the CSS pixels of a page that is not zoomed.
"""
import base64, io, json, os, re, subprocess, time, urllib.error, urllib.request


class Broken(Exception):
    """It will not get better by waiting."""


def sh(*command, seconds=120, check=True, binary=False, **more):
    done = subprocess.run([str(c) for c in command], capture_output=True, timeout=seconds, **more)
    if check and done.returncode:
        raise RuntimeError("%s\n%s" % (" ".join(map(str, command)), (done.stderr or done.stdout).decode("utf-8", "replace")[-1500:]))
    return done.stdout if binary else done.stdout.decode("utf-8", "replace")


def until(what, ready, seconds, pause=1.0):
    end = time.time() + seconds
    while True:
        try:
            found = ready()
            if found:
                return found
            last = "nothing"
        except (OSError, RuntimeError, ValueError, KeyError, subprocess.TimeoutExpired) as e:
            last = e
        if time.time() > end:
            raise TimeoutError("%s: not after %d s (%s)" % (what, seconds, last))
        time.sleep(pause)


class Simulator:
    """Taps and the keyboard go through WebDriverAgent, the small XCUITest server that Appium uses too, installed as it
    was built by its makers. simctl alone has no taps, and safaridriver none that open the keyboard."""
    AGENT = "com.facebook.WebDriverAgentRunner.xctrunner"
    SAFARI = "com.apple.mobilesafari"

    def __init__(self, device, folder):
        self.folder, self.session = folder, None
        # One at a time: what a device before this one, or a first try, has left running takes all the strength of the machine
        sh("xcrun", "simctl", "shutdown", "all", check=False)
        runtimes = [r for r in json.loads(sh("xcrun", "simctl", "list", "runtimes", "-j"))["runtimes"] if r["isAvailable"] and r.get("platform", "iOS") == "iOS"]
        runtime = max(runtimes, key=lambda r: [int(n) for n in r["version"].split(".")])
        kinds = [t for t in json.loads(sh("xcrun", "simctl", "list", "devicetypes", "-j"))["devicetypes"] if t["name"].startswith(device["simulator"])]
        kind = min(kinds, key=lambda t: (t["name"] != device["simulator"], -t.get("minRuntimeVersion", 0)))    # the very one, else the latest like it
        self.id = sh("xcrun", "simctl", "create", "gemp", kind["identifier"], runtime["identifier"]).strip()
        self.about = "iOS %s, Safari (simulator)" % runtime["version"]
        # The keyboard on the screen, not that of the Mac
        sh("defaults", "write", "com.apple.iphonesimulator", "ConnectHardwareKeyboard", "-bool", "false")
        sh("xcrun", "simctl", "boot", self.id)
        sh("xcrun", "simctl", "bootstatus", self.id, "-b", seconds=600)
        # Without the lesson about sliding a finger over the keys, which hides the keyboard
        sh("xcrun", "simctl", "spawn", self.id, "defaults", "write", "com.apple.keyboard.preferences", "DidShowContinuousPathIntroduction", "-bool", "true")
        sh("xcrun", "simctl", "install", self.id, os.environ["AGENT_APP"])
        until("WebDriverAgent", self.start_agent, 420)

    def start_agent(self):
        try:
            self.ask("GET", "/status", seconds=5)
        except OSError:
            sh("xcrun", "simctl", "launch", "--terminate-running-process", self.id, self.AGENT, env={**os.environ, "SIMCTL_CHILD_USE_PORT": "8100"})
            until("the answer of WebDriverAgent", lambda: self.ask("GET", "/status", seconds=5), 200)     # it is slow just after the start, and starting it again begins anew
        self.session = self.ask("POST", "/session", {"capabilities": {"alwaysMatch": {}}})["sessionId"]
        if not self.session:
            raise RuntimeError("no session")
        self.do("/appium/settings", {"settings": {"waitForIdleTimeout": 0, "animationCoolOffTimeout": 0}})
        return True

    def ask(self, method, path, body=None, seconds=60):
        request = urllib.request.Request("http://127.0.0.1:8100" + path, method=method, data=json.dumps(body).encode() if body is not None else None, headers={"Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(request, timeout=seconds) as answer:
                return json.load(answer)
        except urllib.error.HTTPError as e:
            raise RuntimeError("%s: %s" % (path, e.read()[:400]))

    def do(self, path, body=None):
        return self.ask("POST", "/session/%s%s" % (self.session, path), body or {})

    def open(self, url):
        sh("xcrun", "simctl", "openurl", self.id, url)

    def tap(self, x, y):
        self.do("/wda/tap", {"x": x, "y": y})

    def swipe(self, x1, y1, x2, y2):
        self.do("/wda/dragfromtoforduration", {"fromX": x1, "fromY": y1, "toX": x2, "toY": y2, "duration": 0.05})

    def type(self, text):
        self.do("/wda/keys", {"value": list(text)})

    def turn(self, sideways):
        try:
            self.do("/orientation", {"orientation": "LANDSCAPE" if sideways else "PORTRAIT"})
        except RuntimeError as e:
            if "Unable To Rotate" not in str(e):      # it only waited too short a time; the check looks at the page itself
                raise

    def away(self):
        self.ask("POST", "/wda/homescreen", {})

    def back(self):
        self.do("/wda/apps/activate", {"bundleId": self.SAFARI})

    def size(self):
        size = self.ask("GET", "/session/%s/window/size" % self.session)["value"]
        return size["width"], size["height"]

    def picture(self):
        return base64.b64decode(self.ask("GET", "/screenshot")["value"])

    def keyboard(self):
        """Is the keyboard on the screen?"""
        return bool(self.ask("POST", "/session/%s/elements" % self.session, {"using": "class name", "value": "XCUIElementTypeKeyboard"})["value"])

    def close(self):
        sh("xcrun", "simctl", "delete", self.id, check=False)


class Emulator:
    """adb is enough: it taps, types, turns and takes pictures as the system itself does."""
    CHROME = "com.android.chrome"

    def __init__(self, device, folder):
        self.folder, self.dense = folder, device["scale"]
        home, image = os.environ["ANDROID_HOME"], os.environ["ANDROID_IMAGE"]
        self.adb = home + "/platform-tools/adb"
        tools = home + "/cmdline-tools/latest/bin/"
        os.environ["ANDROID_AVD_HOME"] = avds = os.path.expanduser("~/avds")   # the two tools don't look in the same folder by themselves
        os.makedirs(avds, exist_ok=True)
        sh(tools + "avdmanager", "create", "avd", "--force", "-n", "gemp", "-k", image, input=b"no\n")
        where = os.path.join(avds, "gemp.avd/config.ini")
        width, height = [round(n * self.dense) for n in device["screen"]]
        settings = {"hw.lcd.width": width, "hw.lcd.height": height, "hw.lcd.density": round(160 * self.dense), "hw.keyboard": "no", "hw.ramSize": "4096", "hw.mainKeys": "no", "disk.dataPartition.size": "4G"}
        kept = [line for line in open(where) if line.split("=")[0].strip() not in settings]
        open(where, "w").write("".join(kept) + "".join("%s=%s\n" % kv for kv in settings.items()))
        log = open(os.path.join(folder, "emulator.log"), "w")
        self.process = subprocess.Popen([home + "/emulator/emulator", "-avd", "gemp", "-no-window", "-no-audio", "-no-boot-anim", "-no-snapshot", "-gpu", "swiftshader_indirect", "-camera-back", "none", "-camera-front", "none", "-cores", "4"], stdout=log, stderr=log)
        until("Android", self.started, 600, 3)
        until("the packages", lambda: "package:" in self.shell("pm path " + self.CHROME), 120, 3)
        for setting in ("global window_animation_scale 0", "global transition_animation_scale 0", "global animator_duration_scale 0", "system accelerometer_rotation 0", "system user_rotation 0",
                        "secure show_ime_with_hard_keyboard 1", "global stay_on_while_plugged_in 3"):
            self.shell("settings put " + setting)
        # Without the questions that Chrome asks at its first start
        self.shell("echo 'chrome --disable-fre --no-default-browser-check --no-first-run' > /data/local/tmp/chrome-command-line")
        self.shell("am set-debug-app --persistent " + self.CHROME)
        self.shell("pm grant %s android.permission.POST_NOTIFICATIONS" % self.CHROME)     # or it asks for that over the page
        version = re.search(r"versionName=(\S+)", self.shell("dumpsys package " + self.CHROME))
        self.about = "Android %s, Chrome %s (emulator)" % (self.shell("getprop ro.build.version.release").strip(), version and version[1])

    def started(self):
        if self.process.poll() is not None:
            raise Broken("the emulator ended: " + open(os.path.join(self.folder, "emulator.log")).read()[-1500:])
        return self.shell("getprop sys.boot_completed").strip() == "1"

    def shell(self, command, seconds=60):
        return sh(self.adb, "shell", command, seconds=seconds)

    def open(self, url):
        port = re.search(r":(\d+)/", url)[1]
        sh(self.adb, "reverse", "tcp:" + port, "tcp:" + port)
        self.shell("am start -a android.intent.action.VIEW -d '%s' %s" % (url, self.CHROME))

    def px(self, *points):
        return " ".join(str(round(p * self.dense)) for p in points)

    def tap(self, x, y):
        self.shell("input tap " + self.px(x, y))

    def swipe(self, x1, y1, x2, y2):
        self.shell("input swipe %s 250" % self.px(x1, y1, x2, y2))

    def type(self, text):
        self.shell("input text '%s'" % text.replace(" ", "%s"))

    def turn(self, sideways):
        self.shell("cmd window user-rotation lock %d" % (1 if sideways else 0))

    def away(self):
        self.shell("input keyevent KEYCODE_HOME")

    def back(self):
        self.shell("am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER " + self.CHROME)

    def size(self):
        w, h = re.search(r"cur=(\d+)x(\d+)", self.shell("dumpsys window displays")).groups()
        return int(w) / self.dense, int(h) / self.dense

    def picture(self):
        return sh(self.adb, "exec-out", "screencap", "-p", binary=True)

    def keyboard(self):
        return "mInputShown=true" in self.shell("dumpsys input_method")

    def close(self):
        sh(self.adb, "emu", "kill", check=False)


class Imitation:
    """No phone at all, but Playwright's imitation of one: to try the steps of this check on any computer (--imitate)."""

    def __init__(self, device, folder):
        from playwright.sync_api import sync_playwright
        width, height = device.get("screen", [390, 700])
        self.playwright = sync_playwright().start()
        engine = self.playwright.webkit if "simulator" in device else self.playwright.chromium
        self.context = engine.launch().new_context(viewport={"width": width, "height": height}, has_touch=True, is_mobile=True, device_scale_factor=2)
        self.page, self.about = None, "imitation, no real device"

    def open(self, url):
        old, self.page = self.page, self.context.new_page()
        if old:
            old.close()
        self.page.goto(url)

    def tap(self, x, y):
        scale = self.page.evaluate("visualViewport.scale")     # Playwright counts in pixels of the page, a screen does not
        self.page.touchscreen.tap(x / scale, y / scale)

    def swipe(self, x1, y1, x2, y2):
        self.page.evaluate("(y) => scrollBy(0, y)", y1 - y2)

    def type(self, text):
        self.page.keyboard.type(text)

    def turn(self, sideways):
        width, height = sorted(self.size())
        if self.page:
            self.page.set_viewport_size({"width": height, "height": width} if sideways else {"width": width, "height": height})

    def away(self):
        pass

    back = away

    def size(self):
        return (self.page.viewport_size["width"], self.page.viewport_size["height"]) if self.page else (0, 0)

    def picture(self):
        return self.page.screenshot()

    def keyboard(self):
        return True

    def close(self):
        self.playwright.stop()
