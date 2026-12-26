import json,sys,http.server,threading,functools,os
import cv2,numpy as np
from playwright.sync_api import sync_playwright
S='/home/claude/wt-r4-visuals/src/';W=S+'gemp-swccg-async/src/main/web'
class H(http.server.SimpleHTTPRequestHandler):
    def log_message(self,*a):pass
srv=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(H,directory=W));threading.Thread(target=srv.serve_forever,daemon=True).start()
U=f'http://127.0.0.1:{srv.server_port}/'
jq=[l.split('src="')[1].split('"')[0].split('?')[0] for l in open(W+'/campaign.html') if 'jquery' in l.lower() and 'src="' in l][0]
def scene(i): return [x for x in json.load(open(S+'gemp-swccg-server/src/main/resources/sabacc/prologue.json'))['sequence'] if x.get('id')==i][0]
errs=[]
def open_page(pw,vw,vh,sc,**k):
    b=pw.chromium.launch(args=['--autoplay-policy=no-user-gesture-required']); c=b.new_context(viewport={'width':vw,'height':vh},**k); pg=c.new_page()
    pg.on('pageerror',lambda e:errs.append(str(e)));pg.on('response',lambda r:errs.append(f'{r.status} {r.url}') if r.status>=400 else None)
    pg.goto(U+'images/')
    pg.set_content(f'<!doctype html><base href="{U}"><meta name=viewport content="width=device-width"><link rel=stylesheet href="css/gemp-001/sabacc-scenes.css"><body style="margin:0;background:#000">')
    pg.add_script_tag(url=U+jq);pg.add_script_tag(url=U+'js/gemp-016/sabaccScenes.js')
    pg.evaluate("""s=>{window.fin=0;window.played=[];const P=HTMLMediaElement.prototype.play;HTMLMediaElement.prototype.play=function(){played.push([Math.round(performance.now()),this.src.split('/').pop(),this.volume]);return P.call(this)};
      window.beat=-1;window.run=SabaccScenes.play(s,{vars:{ship:'the Lucky Break'},onBeat(a){window.beat=a},onSkip(){window.fin=2},onDone(){window.fin=1}})}""",sc)
    return b,pg
def sheet(ims,out,vw,vh):
    n=4 if vw>vh else 6; w=480 if vw>vh else 260; ims=[cv2.resize(i,(w,int(w*vh/vw)),interpolation=cv2.INTER_AREA) for i in ims]
    while len(ims)%n: ims.append(np.zeros_like(ims[0]))
    cv2.imwrite(out,np.vstack([np.hstack(ims[i:i+n]) for i in range(0,len(ims),n)]),[cv2.IMWRITE_JPEG_QUALITY,88])
def shot(pg,label=None):
    im=cv2.imdecode(np.frombuffer(pg.screenshot(type='jpeg',quality=88),np.uint8),1)
    if label: cv2.putText(im,label,(12,int(im.shape[0]*.12)),0,im.shape[0]/800,(0,0,0),5); cv2.putText(im,label,(12,int(im.shape[0]*.12)),0,im.shape[0]/800,(255,255,255),2)
    return im
def flight(name,sid,vw,vh,ts):
    """the frames of one flight, held still"""
    sc=scene(sid); sc={**sc,'beats':[{'flight':name},{'text':'x','bg':'images/sabacc/prologue/platform-327.jpg'}]}
    with sync_playwright() as pw:
        b,pg=open_page(pw,vw,vh,sc); pg.wait_for_selector('.ss-flight-on'); pg.wait_for_timeout(600); L=pg.evaluate('run.pause(0)'); r=[]
        for t in ts or range(0,L+1,500):
            pg.evaluate(f'run.pause({t})'); pg.wait_for_timeout(330); r.append(shot(pg,f'{t/1000:.1f}'))
        b.close(); print(name,L,errs); return r
if __name__=='__main__':
    name,sid,vw,vh,out=sys.argv[1],sys.argv[2],int(sys.argv[3]),int(sys.argv[4]),sys.argv[5]; ts=[int(x) for x in sys.argv[6].split(',')] if len(sys.argv)>6 else None
    f=flight(name,sid,vw,vh,ts); sheet(f,out,vw,vh); cv2.imwrite('/tmp/v/last.jpg',f[-1])
