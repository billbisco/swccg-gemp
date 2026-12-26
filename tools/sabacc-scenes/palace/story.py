import json
G='/home/claude/wt-pal-scenes/src/'; O=G+'gemp-swccg-server/src/main/resources/sabacc/campaign-scenes.json'
P="images/sabacc/"; S=P+"campaign/scenes/"; R=P+"campaign/rooms/"; F=P+"prologue/flight/"; A="audio/sabacc/campaign/"; L="audio/sabacc/prologue/"
dust=F+"dust.webp"; TR={"images":[S+f"tracks-{i}.webp" for i in(1,2,3)]}
BIB={"speaker":"Bib Fortuna","portrait":P+"people/bib.jpg"}; JAB={"speaker":"Jabba the Hutt","portrait":P+"people/jabba.jpg"}; MAL={"speaker":"Malakili","portrait":P+"people/malakili.jpg"}; GK={"speaker":"Gatekeeper droid","portrait":P+"people/gatekeeper.jpg"}; YOU={"speaker":"You"}
def crawler(path,ms,**k):
    # the hull and its running tracks: two layers on one path, so they never part
    return [{"image":S+"sandcrawler.webp",**k,"path":path},{"frames":{**TR,"ms":ms},**k,"path":path}]
def puff(size,delay,stay,frm,to,o=.7,life=2600,front=True,i=400,out=1200):
    return {"image":dust,"size":size,"delay":delay,"stay":stay,"in":i,"out":out,**({"front":True} if front else {}),"path":[{"at":0,"x":frm[0],"y":frm[1],"scale":frm[2],"opacity":o},{"at":life,"x":to[0],"y":to[1],"scale":to[2],"tilt":to[3]}]}
far=[{"at":0,"x":60,"y":12.5,"scale":.15,"tilt":.8},{"at":1500,"x":44,"y":13.2,"scale":.165,"tilt":-.8},{"at":3000,"x":27,"y":14,"scale":.185,"tilt":.6},{"at":4900,"x":4,"y":15,"scale":.215,"tilt":-.4}]
near=[{"at":0,"x":118,"y":-3,"scale":.92,"tilt":.3},{"at":900,"x":88,"y":-2.4,"scale":.95,"tilt":-.7},{"at":1900,"x":54,"y":-3,"scale":.99,"tilt":.6},{"at":3000,"x":14,"y":-2,"scale":1.03,"tilt":-.6},{"at":4100,"x":-30,"y":-2.6,"scale":1.07,"tilt":.5},{"at":5200,"x":-78,"y":-1.6,"scale":1.11,"tilt":-.5},{"at":6300,"x":-128,"y":-2,"scale":1.15,"tilt":.3}]
crossing={"bright":True,"stages":[
 {"name":"far-off","ms":4300,"still":2600,"sound":A+"sandcrawler.mp3",
  "say":{"text":"The Jawas haul you across the Dune Sea in their sandcrawler\u2026","delay":700,"ms":4000},
  "layers":[
   {"image":S+"dune-sea.jpg","focus":45,"stay":600,"path":[{"at":0,"x":0,"scale":1.05},{"at":4900,"x":2,"scale":1.1}]},
   {"image":S+"dune-near.webp","focus":45,"stay":600,"path":[{"at":0,"x":0,"y":38,"scale":1.05},{"at":4900,"x":4,"y":36.5,"scale":1.16}]},
   *[{"image":dust,"size":16,"delay":d,"stay":600,"in":500,"out":700,"path":[{"at":0,"x":x,"y":y,"scale":.3,"opacity":.75},{"at":1900,"x":x+5,"y":y-1.6,"scale":1.0,"tilt":10}]} for d,x,y in((500,63,17.5),(1000,57,18.2),(1500,52,18.8),(2000,46,19.4),(2500,41,20),(3000,35,20.6),(3500,29.5,21.2))],
   *crawler(far,130,size=100,stay=600)]},
 {"name":"beside-you","ms":6000,"shake":3,"still":2900,
  "say":{"text":"\u2026to the gates of Jabba's Palace.","delay":2000,"ms":3300},
  "layers":[
   {"image":S+"dune-sea.jpg","focus":60,"delay":-300,"stay":1900,"in":500,"path":[{"at":0,"x":-4,"y":14,"scale":1.5},{"at":8200,"x":5,"y":14,"scale":1.56}]},
   {"image":S+"dune-near.webp","focus":55,"delay":-300,"stay":1900,"in":500,"path":[{"at":0,"x":-6,"y":38,"scale":1.5},{"at":8200,"x":12,"y":38,"scale":1.56}]},
   *crawler(near,75,size=92,delay=-100,stay=200),
   *[puff(46,d,1800,(x,y,.4),(x+16,y-6,1.8,14),o=.85,life=2700) for d,x,y in((1000,64,28),(1700,42,30),(2400,34,29),(3000,10,31),(3600,8,28),(4200,-14,31),(4700,-20,29))],
   puff(60,3300,1900,(22,36,.6),(30,24,2.1,-14),o=.8,life=3200),puff(60,4300,1900,(-8,38,.6),(6,26,2.2,170),o=.8,life=3200),
   {"fill":"linear-gradient(rgba(58,30,92,.62) 0%, rgba(168,66,92,.42) 42%, rgba(214,104,48,.34) 100%)","front":True,"delay":500,"stay":1900,"in":5200}]},
 {"name":"evening","ms":1700,"still":False}]}
gates={"stages":[
 {"name":"the-palace","ms":5200,"still":3500,"layers":[
  {"image":S+"jabbas-palace.jpg","focus":33,"path":[{"at":0,"x":0,"y":0,"scale":1.02},{"at":5200,"x":4.5,"y":7,"scale":1.2}]},
  *[{"image":dust,"size":70,"delay":d,"stay":0,"in":1200,"out":1400,"path":[{"at":0,"x":-60,"y":y,"scale":1,"opacity":.16},{"at":4200,"x":50,"y":y-5,"scale":1.5,"tilt":9}]} for d,y in((0,34),(900,24))]]}]}
gate={"stages":[
 {"name":"shut","ms":500,"still":200,"layers":[
  {"image":S+"entrance-tunnel.jpg","focus":47,"stay":4100,"path":[{"at":0,"scale":1.0},{"at":4600,"x":0,"y":1,"scale":1.12}]},
  {"fill":"linear-gradient(rgba(0,0,0,.9), rgba(0,0,0,.55))","stay":3300,"path":[{"at":0,"opacity":1},{"at":3700,"opacity":0}]},
  {"image":S+"gate.webp","front":True,"stay":3500,"path":[{"at":0,"y":2.5,"scale":1.06},{"at":420,"y":2.5},{"at":620,"y":-4},{"at":1200,"y":-26},{"at":1500,"y":-33},{"at":2200,"y":-62},{"at":2500,"y":-69},{"at":3300,"y":-108},{"at":3700,"y":-114}]}],"sound":A+"palace-gate.mp3"},
 {"name":"grinding","ms":2900,"shake":4,"still":1500,"layers":[puff(50,0,900,(-34,46,.5),(-50,30,1.6,-14),o=.55),puff(50,150,900,(32,46,.5),(48,31,1.6,166),o=.55),puff(44,500,900,(0,47,.5),(3,36,1.7,10),o=.5)]},
 {"name":"open","ms":1200,"still":900}]}
scenes=[
 {"id":"sandcrawler","flights":{"crossing":crossing,"gates":gates,"gate-opens":gate},"beats":[
  {"text":"R'kik's pouch is empty, and his pride is worse. A deal is a deal.","bg":S+"dune-sea.jpg","transition":"fade","music":L+"desert-wind.mp3"},
  {"flight":"crossing"},
  {"bg":S+"jabbas-palace.jpg","transition":"fade","flight":"gates"},
  {**GK,"text":"Ke chu ke kukuta? (Who's there? What do you want?)","bg":S+"jabbas-palace.jpg","parked":"gates:end"},
  {**YOU,"text":"I'm here to see Jabba. And I have plenty of credits."},
  {**GK,"text":"Balka! (Why didn't you say so?)"},
  {"flight":"gate-opens"},
  {"bg":S+"entrance-tunnel.jpg","parked":"gate-opens:end","hold":400}]},
 {"id":"palace-door","beats":[
  {**BIB,"text":"Achuta, pateesa. Moulee-rah? (Welcome, friend. And what did you bring for poor Bib?)","bg":R+"entrance-cavern.jpg","transition":"fade","aside":True},
  {"toss":{"images":[F+f"credit-{n}.webp" for n in(1,2,3,4)],"from":[56,108],"to":[58,66],"near":True},"sound":L+"credits-drop.mp3","aside":True},
  {**BIB,"text":"Dopa, dopa. Kee-bah. Jabba yanee chuba. (Good, good. Wait in line. When Jabba is ready, you will be called.)","aside":True},
  {"text":"Every gambler in the palace owes Jabba something. Win enough from them, and the Hutt himself might deal you in sooner.","cast":None}]},
 {"id":"malakili-before","beats":[
  {**MAL,"text":"Mind the bones. It's been fed.","bg":R+"rancor-pit.jpg","transition":"fade"},
  {**YOU,"text":"And if you leave the room?"},
  {**MAL,"text":"Then it's still hungry. Sit."}]},
 {"id":"malakili-after","beats":[
  {**MAL,"text":"That was the meat money! What's it supposed to eat now?","bg":R+"rancor-pit.jpg"},
  {"text":"Malakili looks at the dark end of the pit. Then he looks at you."},
  {"cut":P+"people/rancor.jpg","focus":22,"effect":"shake","sound":A+"rancor-growl.mp3","hold":2900},
  {**MAL,"text":"Run. I'm counting to three, and I can't count."},
  {"text":"You don't stay to hear two.","bg":R+"lower-passages.jpg","transition":"flash","effect":"shake"}]},
 {"id":"jabba-summons","beats":[
  {**BIB,"text":"Achuta, pateesa. Jabba yanee chuba. Boska! (There you are, friend. Jabba has summoned you. Come!)","bg":R+"antechamber.jpg","transition":"fade"},
  {**BIB,"text":"Bo shuda! Sooga Jabba! (On your best manners. His Eminence, Jabba the Hutt!)","bg":R+"audience-chamber.jpg","transition":"fade","aside":True},
  {**JAB,"text":"Ho ho! Chuba, koochoo. Ke chu? (Ho ho! The little gambler. And what do you want?)","cast":None and []},
  {**YOU,"text":"A ship. And safe passage out of this system."},
  {**JAB,"text":"Keepuna? Dopa. Boska? Ho ho, na. (A ship, I can find. Safe passage? Ho ho. No promises.)"},
  {**JAB,"text":"Coona bata keepuna. Kava keepuna, mee jah! (Imperial Star Destroyers love to stop a ship for inspection. The nice ones, they keep.)"},
  {**YOU,"text":"I thought nothing leaves Tatooine without your say."},
  {**JAB,"text":"Ho ho ho! Jabba yanee. Chuba sabacc sooga? Bata! (Ho ho ho! I'll think about it. They call you a legend at sabacc. Show me.)"},
  {**BIB,"text":"Kee-bah, pateesa. Nolya dopa. (Sit, friend. And lose politely.)","cast":[{"name":"Bib Fortuna","portrait":BIB["portrait"]},{"name":"Jabba the Hutt","portrait":JAB["portrait"]}]}]}]
for s in scenes:
    for b in s["beats"]:
        if b.get("speaker")=="Jabba the Hutt": b.pop("cast",None)
def compact(v,ind,width=128):
    one=json.dumps(v,ensure_ascii=False)
    if len(one)+ind<=width or not isinstance(v,(dict,list)): return one
    pad=' '*(ind+2)
    if isinstance(v,dict): return '{\n'+',\n'.join(pad+json.dumps(k)+': '+compact(x,ind+2+(0 if isinstance(x,(dict,list)) else len(k)+4),width) for k,x in v.items())+'\n'+' '*ind+'}'
    return '[\n'+',\n'.join(pad+compact(x,ind+2,width) for x in v)+'\n'+' '*ind+']'
doc={"about":"The Sabacc campaign's scenes between its tables (swccg-guild/work#1802): each is a scene like the prologue's, played by sabaccScenes.js. Pictures are cut from the cards (rooms, people, the sandcrawler: Wittin's Sandcrawler); the gate is drawn; the sounds were made for GEMP (audio/sabacc/campaign/LICENSES.md).",
"huttese":{"about":"Huttese in these scenes is made of the words in dealer-lines.json and campaign-lines.json, and these, all from the card Ke Chu Ke Kukuta? (6_69).","words":["ke","chu","kukuta","balka"]},
"scenes":{s["id"]:{"id":s["id"],"type":"scene",**{k:v for k,v in s.items() if k!="id"}} for s in scenes}}
open(O,'w').write(compact(doc,0)+'\n'); json.load(open(O)); print('ok')
