# GEMP in the real browsers of phones and tablets

The other browser checks imitate a phone in a desktop browser. That misses what the real one does: Safari's bar that
floats at the bottom, the keyboard that takes half the screen, what Safari cuts off, a page that sleeps in the
background. `.github/workflows/real-devices.yml` opens the pages of a checkout in the real Safari and the real Chrome.

| Device (`tools/devices.json`) | System | Browser | Held |
| --- | --- | --- | --- |
| `iphone-17` | iOS, simulator | Safari | upright, turned, back |
| `iphone-se` | iOS, simulator | Safari | upright, turned, back |
| `ipad-11` | iPadOS, simulator | Safari | upright, turned, back |
| `ipad-pro-13` | iPadOS, simulator | Safari | sideways, turned, back |
| `galaxy-s24` | Android 16, emulator with that screen | Chrome | upright, turned, back |
| `galaxy-tab-s9` | Android 16, emulator with that screen | Chrome | upright, turned, back |

## Running it

- **Each night**, and by hand: Actions, `real-devices`, "Run workflow". "Only" takes some of the places. It does not run
  for pull requests: Apple machines are scarce. A job may wait for one, and GitHub gives up after 15 to 20
  minutes; or a simulator does not start in two tries. Then the table says "no result" for that device, with a warning.
  That is no fault of GEMP and does not make the run fail, unless no device at all has a result.
- **Time**: about 6 minutes for each Android device, 10 to 14 for each Apple one, half an hour in all when machines are free.
- **The result**: a table in the summary of the run, and the artifact `real-devices-report` with one page,
  `report.html`: every step in a row, every device beside the others, with its pictures and faults.
- **On a computer of your own**, with `pip install playwright pillow`:

      tools/real-devices.py check iphone-17 --only hall     # on a Mac with Xcode; AGENT_APP: see the workflow
      tools/real-devices.py check galaxy-s24                # with the Android SDK; ANDROID_HOME, ANDROID_IMAGE
      tools/real-devices.py check galaxy-s24 --imitate      # no device: tries the steps in Playwright
      tools/real-devices.py report real-devices
- **On a phone in your hand**: `tools/real-devices.py serve`, then open the printed address on the phone, in the same
  network. No account and no server are needed.

## How it works

`tools/real_devices/site.py` hands out this checkout's pages over HTTP. Its answers are those of the other checks: hall
and deck builder from `hall-phone-check.py` and `deck-undo-check.py`, the full game table from `table-perf-check.py`. The
pages may not ask any other computer for anything (a Content-Security-Policy sees to it), so no real site gets any load.

`page.js` is put in front of every page. It asks the stand-in server what to do and sends back the answer. So the check can
look into the page in the same way in every browser, with no developer tools between.

`phones.py` is the hand: taps, swipes, typing, turning, the home screen, pictures.

- Android: `adb`, which is part of the system. Nothing else is needed.
- iPhone and iPad: `simctl` starts the simulator, but it can't tap. WebDriverAgent can, a small server from the makers of
  Appium. It is downloaded ready-made, in a fixed version with its checksum, and spoken to directly; Appium itself is not needed.
  `safaridriver` was no choice: its taps are made inside the page, and open no keyboard.

Where the page lies on the screen is measured: the check taps a known point, and `page.js` swallows that tap and tells where
the page felt it.

`steps.py` has the steps and what must be true after each: no script errors, nothing moves sideways, the page is no higher
than the screen (`100vh` is higher than that in Safari, `100dvh` is not), the field stays above the keyboard and is not
zoomed, the important buttons are in sight, free, and clear of the safe areas. Some faults no script can see: Safari may cut
off what the page believes to be whole. So each important thing gets a coloured frame for one picture, and all four
sides of the frame must be in it.

A fault that is known and has its ticket goes into `tools/real_devices/known.json`; it is shown in yellow and does not
make the run fail. Take it out when it is mended.

    [{"device": "iphone", "step": "hall: list of decks", "check": "draws .sp-search whole", "why": "Safari cuts ..."}]

`device`, `step` and `check` are regular expressions; the first two may be left out.

## What this can't tell

- **Speed, heat, memory, battery.** The machines draw without a graphics card, slower than any phone.
- **Fingers.** A tap is a point that never slips; whether a button is large enough is for `hall-phone-check.py`.
- **Samsung Internet**, and Chrome or Firefox on an iPhone. Chrome in the emulator is the version that came with the
  system image, which is some months old.
- **Typing on the keys.** The keyboard is really on the screen, but the letters are sent to it by the system.
- **Notch and folding screens** of makers other than Apple, and what a player has set: larger text, zoom, blockers.
- Real network, real games, signing in.

## Later: a ticket for a failure at night

`report` ends with an error when there is a fault that is not known. A last step of the `report` job, only for `schedule`,
could then look for an open issue with the label `real-devices`, write the summary into it, or open it if there is none,
and close it after a good night. That needs `issues: write` for that job only. One ticket, not one for each night.
