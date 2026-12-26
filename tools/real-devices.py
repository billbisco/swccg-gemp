#!/usr/bin/env python3
"""GEMP in the real browsers of phones and tablets (docs/real-devices.md). Needs Python with playwright and pillow.

    tools/real-devices.py check DEVICE [--out folder] [--only "hall,new table"] [--imitate]
    tools/real-devices.py report FOLDER          the page report.html and the table of all devices found in the folder
    tools/real-devices.py serve [--port 8000]    only the pages, for a phone of your own in the same network

check starts the device (on macOS an iPhone or iPad in the simulator, elsewhere an Android in the emulator), opens this
checkout's pages from a stand-in server and leaves pictures and result.json in the folder. The end is an error (1) when
report finds a fault that known.json does not name.
"""
import argparse, json, os, sys, time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from real_devices import report
from real_devices.phones import Emulator, Imitation, Simulator

# The ids are those of tools/devices.json. simulator: the name in Xcode; screen and scale: what the emulator is given.
DEVICES = {
    "iphone-17": {"name": "iPhone 17", "group": "phone", "simulator": "iPhone 17"},
    "iphone-se": {"name": "iPhone SE (3rd generation)", "group": "phone", "simulator": "iPhone SE (3rd generation)"},
    "ipad-11": {"name": "iPad (11th generation), upright", "group": "tablet", "simulator": "iPad (A16)"},
    "ipad-pro-13": {"name": "iPad Pro 13, sideways", "group": "tablet", "simulator": "iPad Pro 13-inch", "sideways": True},
    "galaxy-s24": {"name": "Android phone, the size of a Galaxy S24", "group": "phone", "screen": [360, 780], "scale": 3},
    "galaxy-tab-s9": {"name": "Android tablet, the size of a Galaxy Tab S9", "group": "tablet", "screen": [640, 1024], "scale": 2.5},
}


def check(asked):
    from real_devices import steps
    from real_devices.site import Site
    device, folder = DEVICES[asked.device], os.path.join(asked.out, asked.device)
    os.makedirs(folder, exist_ok=True)
    began = time.time()
    result = {"id": asked.device, "name": device["name"], "about": "", "steps": [], "startSeconds": None, "seconds": None}
    try:
        kind = Imitation if asked.imitate else Simulator if "simulator" in device else Emulator
        try:
            phone = kind(device, folder)
        except Exception as e:      # now and then one does not start
            print("a second try, because %s" % str(e)[:500], flush=True)
            phone = kind(device, folder)
        result.update(about=phone.about, startSeconds=round(time.time() - began))
        print("%s: %s, ready after %d s" % (device["name"], phone.about, result["startSeconds"]), flush=True)
        done = steps.run(phone, Site(asked.port), device, folder, [n.strip() for n in asked.only.split(",") if n.strip()])
        result["steps"] = done.steps
        phone.close()
    finally:
        result["seconds"] = round(time.time() - began)
        json.dump(result, open(os.path.join(folder, "result.json"), "w"), indent=1)


def serve(asked):
    from real_devices.site import Site
    site = Site(asked.port, "0.0.0.0")
    print("http://<this computer>:%d/gemp-swccg/hall.html, deckBuild.html, guest.html, index.html, game.html?gameId=1&participantId=me&view=new (or original)" % site.port)
    while True:
        time.sleep(60)


parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
kinds = parser.add_subparsers(dest="do", required=True)
one = kinds.add_parser("check")
one.add_argument("device", choices=DEVICES)
one.add_argument("--out", default="real-devices")
one.add_argument("--only", default="")
one.add_argument("--imitate", action="store_true")
one.add_argument("--port", type=int, default=8000)
all_devices = kinds.add_parser("report")
all_devices.add_argument("folder")
all_devices.add_argument("--expect", default="", help="devices that must be there")
kinds.add_parser("serve").add_argument("--port", type=int, default=8000)
asked = parser.parse_args()
sys.exit({"check": check, "serve": serve, "report": lambda a: report.write(a.folder, a.expect.split())}[asked.do](asked))
