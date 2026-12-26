import json,subprocess
G='/home/claude/wt-r4-visuals'; R='src/gemp-swccg-server/src/main/resources/sabacc/prologue.json'
s=subprocess.check_output(['git','-C',G,'show','origin/feat/1802-r4-script:'+R]).decode()
P="images/sabacc/prologue/"; F=P+"flight/"; A="audio/sabacc/prologue/"; W=[F+"cloud-white.webp"]
BOM="Bom Vimdin, Advosze"
def puff(img,size,delay,stay,frm,to,front=True,o=.7,life=2400,i=350,out=1100):
    return {"image":img,"size":size,"delay":delay,"stay":stay,"in":i,"out":out,**({"front":True} if front else {}),
            "path":[{"at":0,"x":frm[0],"y":frm[1],"scale":frm[2],"opacity":o},{"at":life,"x":to[0],"y":to[1],"scale":to[2],"tilt":to[3]}]}
pale=F+"cloud-pale.webp"; dust=F+"dust.webp"
arrival={
 "craft":{"image":F+"ship-body.webp","gear":F+"ship-gear.webp","size":62,"ratio":.305,"engine":[99,49],"flare":.8,"shadow":[10,82,82,27],
   "start":{"x":57,"y":-26,"scale":.06,"tilt":-2,"glow":.9}},
 "bright":True,"stages":[
  {"name":"cloud-city","ms":2900,"still":1700,"sound":A+"engine-liftoff.mp3","craft":{"x":31,"y":-15,"scale":.24},
   "say":{"text":"Cloud City. High above the clouds of Bespin, your luck is running hot.","delay":400,"ms":4300},
   "layers":[
    {"image":F+"sky-light.webp","stay":2900,"path":[{"at":0,"x":0,"y":0,"scale":1.04},{"at":5800,"x":2,"y":2,"scale":1.16}]},
    {"image":F+"city-light.webp","size":92,"stay":2900,"path":[{"at":0,"x":-9,"y":12,"scale":.66},{"at":3000,"x":-7,"y":13,"scale":.84},{"at":5800,"x":4,"y":19,"scale":1.4}]},
    {"delay":-1200,"stay":600,"puffs":{"images":W,"count":5,"size":[30,80],"ms":[4200,2600],"angle":12,"opacity":.8,"seed":8}}]},
  {"name":"nearer","ms":1900,"still":1300,"craft":{"x":-4,"y":1,"scale":.86,"tilt":2,"glow":1}},
  {"name":"into-the-clouds","ms":850,"still":False,"craft":{"x":-27,"y":9,"scale":1.05,"tilt":1},
   "layers":[
    {"delay":-900,"stay":500,"puffs":{"images":W,"count":9,"size":[80,170],"ms":[1500,900],"angle":10,"seed":3}},
    {"fill":"radial-gradient(circle, #ffffff, #dfeaf2)","front":True,"delay":0,"stay":900,"in":800,"out":750}]},
  {"name":"over-the-pad","ms":150,"still":False,"craft":{"x":21,"y":-74,"scale":.6,"tilt":-3,"glow":.5}},
  {"name":"descent","ms":1900,"still":False,"sound":A+"engine-landing.mp3","craft":{"x":6,"y":-22,"scale":.76,"tilt":2,"gear":.55,"lift":.7,"glow":.3},
   "layers":[
    {"fill":"linear-gradient(#3b2c44 0%, #624254 30%, #a8745a 62%, #d99a62 100%)","delay":-150,"stay":3000},
    {"image":F+"skyline.webp","focus":46,"delay":-150,"stay":3000,"path":[{"at":0,"y":-3,"scale":1.15},{"at":3400,"y":-6,"scale":1.12}]},
    {"image":F+"platform.webp","focus":46,"delay":-150,"stay":3000,"path":[{"at":0,"y":0,"scale":1.17},{"at":3400,"y":-6,"scale":1.12}]},
    {"fill":"linear-gradient(rgba(255,190,130,.08), rgba(255,140,80,.20))","front":True,"delay":-150,"stay":3000}]},
  {"name":"touchdown","ms":1300,"shake":2,"still":False,"craft":{"x":-1,"y":12.5,"scale":.84,"tilt":0,"gear":1,"lift":1,"glow":.25},
   "say":{"text":"Platform 327.","delay":300,"ms":2400},
   "layers":[puff(pale,38,200,1600,(-6,21,.4),(-34,25,1.25,-8)),puff(pale,38,300,1600,(6,21,.4),(32,26,1.3,172)),puff(pale,34,650,1500,(0,24,.5),(-3,33,1.5,-12)),puff(pale,30,100,1500,(2,18,.5),(14,17,1.3,10),False)]},
  {"name":"engines-off","ms":1700,"still":1600,"craft":{"y":13,"lift":0,"glow":0}}]}
def desert(stay=0): return {"image":P+"tatooine-desert.jpg","focus":56,**({"stay":stay} if stay else {})}
SENT={"image":F+"craft-body.webp","wing":F+"craft-wing.webp","gear":F+"craft-gear.webp","size":36,"ratio":.965,"hinge":65.8,"engine":[93.5,50.5]}
STAND={"x":-15,"y":5,"scale":.92,"tilt":0,"wing":0,"gear":1,"glow":0,"lift":0}
land={"bright":True,"craft":{**SENT,"start":{"x":46,"y":-66,"scale":.42,"tilt":-4,"glow":.9}},
 "stages":[
  {"name":"coming-in","ms":1900,"still":False,"sound":A+"engine-landing.mp3","craft":{"x":2,"y":-34,"scale":.74,"tilt":6,"gear":.2,"lift":.5,"glow":.6},"layers":[desert(3100)],
   "say":{"text":"You wake up in the desert.","delay":1300,"ms":3000}},
  {"name":"touchdown","ms":1300,"shake":2,"still":False,"craft":{**STAND,"y":4.6,"lift":1,"glow":.3},
   "layers":[puff(dust,40,-300,2000,(-20,16,.4),(-46,18,1.4,-8),life=2900),puff(dust,40,-150,2000,(-9,16,.4),(18,19,1.45,172),life=2800),puff(dust,36,250,1700,(-15,18,.5),(-14,27,1.7,-12)),puff(dust,34,0,1700,(-14,12,.5),(-4,9,1.5,10),False)]},
  {"name":"engines-idle","ms":1800,"still":1700,"craft":{"y":5,"lift":0,"glow":0}}]}
lift={"bright":True,"craft":{**SENT,"start":STAND},
 "stages":[
  {"name":"engines","ms":1500,"shake":3,"still":1100,"sound":A+"engine-liftoff.mp3","craft":{"y":4.2,"lift":1,"glow":.5},
   "layers":[desert(4700),
    puff(dust,42,250,1700,(-20,16,.4),(-50,16,1.6,-8),life=2900),puff(dust,42,380,1700,(-9,16,.4),(26,19,1.7,172),life=2800),puff(dust,34,600,1500,(-14,12,.5),(-2,6,1.7,10),False)]},
  {"name":"rise","ms":1300,"shake":1,"still":900,"craft":{"x":-13,"y":-18,"scale":.88,"tilt":9,"wing":1,"gear":0,"lift":.45,"glow":.9},
   "layers":[puff(dust,70,-700,1500,(-12,18,.5),(4,30,2.3,14),o=.95,life=2700,i=500,out=1500),puff(dust,60,-500,1700,(-16,20,.5),(-34,34,2.2,190),o=.95,life=2900,i=500,out=1500)]},
  {"name":"away","ms":1900,"still":700,"craft":{"x":-46,"y":-44,"scale":.13,"tilt":13,"lift":0,"glow":1}},
  {"name":"gone","ms":300,"still":False,"craft":{"x":-51,"y":-47,"scale":.08,"opacity":0}},
  {"name":"alone","ms":1200,"still":700}]}
FR={"images":[F+"figure-1.webp",F+"figure-2.webp",F+"figure-3.webp",F+"figure-2.webp"],"ms":210}
walk={"bright":True,"stages":[
  {"name":"far-off","ms":2300,"still":1500,"layers":[desert(3300),
    {"frames":FR,"size":10,"stay":450,"in":700,"out":450,"path":[{"at":0,"x":6,"y":-7.5,"scale":.17,"haze":1},{"at":2750,"x":4.5,"y":-3.5,"scale":.30,"haze":.55}]},
    {"fill":"radial-gradient(closest-side, rgba(255,250,228,.85), rgba(255,248,220,.45) 55%, rgba(255,248,220,0))","size":46,"ratio":.12,"front":True,"stay":450,"in":500,"out":450,"path":[{"at":0,"x":6,"y":-3.6,"opacity":.75,"haze":.6},{"at":2750,"x":4.5,"y":1,"opacity":.35,"haze":.3}]}]},
  {"name":"nearer","ms":2300,"still":1500,"layers":[
    {"fill":"radial-gradient(closest-side, rgba(60,36,10,.6), rgba(60,36,10,0))","size":17,"ratio":.2,"delay":-150,"in":450,"path":[{"at":0,"x":1.6,"y":19,"scale":.55},{"at":2450,"x":.5,"y":36,"scale":1}]},
    {"frames":FR,"size":20,"delay":-150,"in":450,"path":[{"at":0,"x":2,"y":4.5,"scale":.62,"haze":.12},{"at":2450,"x":1,"y":10,"scale":1.12,"haze":0}]}]}]}
def compact(v,ind,width=128):
    one=json.dumps(v,ensure_ascii=False)
    if len(one)+ind<=width or not isinstance(v,(dict,list)): return one
    pad=' '*(ind+2)
    if isinstance(v,dict): return '{\n'+',\n'.join(pad+json.dumps(k)+': '+compact(x,ind+2+len(k)+4 if not isinstance(x,(dict,list)) else ind+2,width) for k,x in v.items())+'\n'+' '*ind+'}'
    return '[\n'+',\n'.join(pad+compact(x,ind+2,width) for x in v)+'\n'+' '*ind+']'
def beats(l): return ''.join('        '+json.dumps(b,ensure_ascii=False,indent=2).replace('\n','\n        ')+',\n' for b in l)
def once(a,b):
    global s
    assert s.count(a)==1,(s.count(a),a); s=s.replace(a,b)
# ---- the arrival: first scene
i=s.index('        {\n          "text": "Cloud City. High above'); j=s.index('        {\n          "speaker": "Lobot",\n          "portrait": "images/sabacc/people/lobot-light.jpg",\n          "text": "Lobot is waiting for you.')
s=s[:i]+beats([{"flight":"arrival","music":A+"casino-bright.mp3"},
 {"text":"Your ship: {ship}. Your purse: 500 credits.","bg":P+"lucky-break.jpg","parked":"arrival:end"}])+s[j:]
once('      "id": "arrival",\n','      "id": "arrival",\n      "flights": {\n        "arrival": '+compact(arrival,8)+'\n      },\n')
# ---- the desert
i=s.index('        {\n          "text": "You wake up in the desert."'); j=s.index('        {\n          "speaker": "Moisture Farmer",\n          "portrait": "images/sabacc/people/farmer.jpg",\n          "text": "You look lost. And broke."')
once('        {\n          "flight": "bespin-tatooine"\n        }','        {\n          "flight": "bespin-tatooine",\n          "sound": "'+A+'engine-liftoff.mp3"\n        }')
i=s.index('        {\n          "text": "You wake up in the desert."'); j=s.index('        {\n          "speaker": "Moisture Farmer",\n          "portrait": "images/sabacc/people/farmer.jpg",\n          "text": "You look lost. And broke."')
s=s[:i]+beats([
 {"flight":"desert-landing","bg":P+"tatooine-desert.jpg","transition":"eyelid","music":A+"desert-wind.mp3"},
 {"speaker":BOM,"text":"Hrrask, krrik. Vhoka ohk-tor. (Out you get, deadbeat. Look at you. I almost feel sorry for you.)"},
 {"toss":{"credits":50,"images":[F+f"credit-{n}.webp" for n in (1,2,3,4)],"from":[41,46],"to":[62,65]},"sound":A+"credits-drop.mp3"},
 {"speaker":BOM,"text":"Zhaal vasha. Krrik ohk-tor. (Fifty credits. Even deadbeats have to eat. Win some more, and pay Lando back.)"},
 {"flight":"desert-liftoff"},
 {"speaker":"You","text":"One day, Lando.","cut":"images/sabacc/people/lando-dark.jpg","focus":52,"hold":3000},
 {"speaker":"You","text":"I'm taking back {ship}.","cut":P+"lucky-break.jpg","focus":33,"hold":3000},
 {"speaker":"You","text":"Every credit. And then some.","cut":P+"credits.jpg","hold":3400},
 {"flight":"farmer-walk"}])+s[j:]
once('"text": "Then I need enough credits to get into Jabba\'s Palace."','"text": "I\'ll play sabacc with the Jawas here and win enough credits to get into Jabba\'s Palace. That\'s my way off this wasteland."')
once('        ]\n      }' if False else '      "flights": {\n        "bespin-tatooine": ','      "flights": {\n'+''.join(f'        "{n}": '+compact(f,8)+',\n' for n,f in (("desert-landing",land),("desert-liftoff",lift),("farmer-walk",walk)))+'        "bespin-tatooine": ')
# the Lucky Break stays on the pad for as long as we are there: Lobot, the technician's table and the way out
once('The lights on his headset blink.",\n          "bg": "'+P+'platform-327.jpg",\n          "transition": "fade"\n','The lights on his headset blink."\n')
once('"background": "'+P+'platform-327.jpg"','"background": "'+P+'lucky-break.jpg"')
i=s.index('"text": "You live up to your reputation."'); j=s.index('platform-327.jpg',i); assert j-i<200; s=s[:j]+'lucky-break.jpg'+s[j+16:]
once('"say": {"speaker": "Bom Vimdin",','"say": {"speaker": "'+BOM+'",')
# the people on the pad stand aside, so the ship between them is seen
def aside(a,b):
    global s
    i=s.index(a); j=s.index(b,i); part=s[i:j]; import re
    part=re.sub(r'\n( +)("speaker": "(?:Lobot|Cloud City Technician|You)",)',r'\n\1"aside": true,\n\1\2',part); s=s[:i]+part+s[j:]
aside('Your ship: {ship}. Your purse: 500','"type": "table"')
i=s.index('"text": "You live up to your reputation."'); k=s.rindex('"beats"',0,i); j=s.index('"type": "scene"',i); t=s[k:j]
import re
t=re.sub(r'\n( +)("speaker": "(?:Lobot|Cloud City Technician)",)',r'\n\1"aside": true,\n\1\2',t); s=s[:k]+t+s[j:]
json.loads(s); open(G+'/'+R,'w').write(s); print('ok')
