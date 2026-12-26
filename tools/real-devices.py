#!/usr/bin/env python3
import json, os, sys, time
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from real_devices.phones import Emulator, Simulator
from real_devices.site import Site
D = {"iphone-17": {"name": "iPhone 17", "simulator": "iPhone-17"}, "galaxy-s24": {"name": "S24", "screen": [360, 780], "scale": 3}}
t = time.time()
def say(*a): print(round(time.time() - t), *a, flush=True)
d = D[sys.argv[1]]; out = sys.argv[2]; os.makedirs(out, exist_ok=True)
site = Site(8000)
p = (Simulator if "simulator" in d else Emulator)(d, out)
say(p.about)
def pic(n): open(out + "/" + n + ".png", "wb").write(p.picture()); say("picture", n)
p.open("http://localhost:8000/gemp-swccg/hall.html")
try:
    site.arrived("hall.html", seconds=90); time.sleep(4)
    say(p.size(), site.run("()=>[navigator.userAgent, innerWidth, innerHeight, screen.width, screen.height, visualViewport.height, LAB.errors]"))
finally:
    pic("hall")
site.run("()=>{LAB.armed=true;LAB.tap=null}"); w, h = p.size(); p.tap(w / 2, h * .3); time.sleep(1); say("tap", w / 2, h * .3, site.run("()=>{LAB.armed=false;return LAB.tap}"))
site.run("()=>{hall.playButton.click();hall.playCasualChoice.click()}"); time.sleep(1); pic("form")
site.run("()=>{$('#create-table-popup .play-form-deck-row:visible .sp-button').first().click()}"); time.sleep(1)
r = site.run("()=>{const r=document.querySelector('.sp-search').getBoundingClientRect();return [r.x+r.width/2,r.y+r.height/2]}"); say(r)
pic("list")
off = 0
site.run("()=>{LAB.armed=true;LAB.tap=null}"); p.tap(w / 2, h * .3); time.sleep(1); tp = site.run("()=>{LAB.armed=false;return LAB.tap}"); say(tp)
p.tap(r[0] + w / 2 - tp[0], r[1] + h * .3 - tp[1]); time.sleep(2); pic("keyboard"); p.type("rac"); time.sleep(1); pic("typed")
say(site.run("()=>[document.querySelector('.sp-search').value, innerHeight, visualViewport.height, visualViewport.offsetTop]"))
p.turn(True); time.sleep(3); pic("sideways"); say(p.size()); p.turn(False); time.sleep(2)
p.away(); time.sleep(3); pic("away"); p.back(); time.sleep(3); pic("back"); say(site.run("()=>LAB.errors"))
