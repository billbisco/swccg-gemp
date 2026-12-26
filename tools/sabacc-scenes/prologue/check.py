from fly import *
import time
G="()=>new Promise(r=>{const d=[];let l=0;function f(n){if(l)d.push(n-l);l=n;if(!document.querySelector('.ss-overlay.ss-in-flight'))return r(d);requestAnimationFrame(f)}requestAnimationFrame(f)})"
ex=scene('exile'); i=[k for k,b in enumerate(ex['beats']) if b.get('flight')=='desert-landing'][0]; ds={**ex,'beats':ex['beats'][i:]}
with sync_playwright() as pw:
    b,pg=open_page(pw,1440,900,scene('arrival')); pg.wait_for_selector('.ss-in-flight'); d=sorted(pg.evaluate(G)); print('arrival frames',len(d),'median ms',d[len(d)//2],'p95',d[int(len(d)*.95)],pg.evaluate('played')); b.close()
    # clicks: each flight, held cut and toss is cut short
    b,pg=open_page(pw,1440,900,ds); t=time.time()
    while not pg.evaluate('fin') and time.time()-t<60: pg.mouse.click(700,450); pg.wait_for_timeout(200)
    print('clicked through in',round(time.time()-t,1),'fin',pg.evaluate('fin'))
    b.close()
    b,pg=open_page(pw,1440,900,ds); pg.wait_for_timeout(1500); pg.click('.ss-skip'); pg.wait_for_timeout(700); print('skip fin',pg.evaluate('fin'),'left',pg.locator('.ss-overlay').count()); b.close()
    # muted: no sound effect starts
    b,pg=open_page(pw,1440,900,ds); pg.click('.ss-sound'); pg.wait_for_timeout(5500); pg.mouse.click(700,450); pg.wait_for_timeout(1500); print('muted',pg.evaluate('played'),pg.evaluate('beat')); b.close()
    b,pg=open_page(pw,1440,900,ds,reduced_motion='reduce'); t=time.time(); r=[]
    while not pg.evaluate('fin') and time.time()-t<90:
        pg.wait_for_timeout(1500); r.append(shot(pg,str(pg.evaluate('beat')))); 
        if pg.locator('.ss-next:visible').count(): pg.keyboard.press('Enter')
    print('reduced',round(time.time()-t,1),pg.evaluate('fin')); sheet(r,'/tmp/v/red.jpg',1440,900); b.close()
    # purse, hold, sound, parked end
    t={'flights':scene('arrival')['flights'],'beats':[{'parked':'arrival:end','text':'parked','aside':True,'cast':[{'name':'Lobot','portrait':'images/sabacc/people/lobot-light.jpg'},{'name':'T','portrait':'images/sabacc/people/technician.jpg'}]},{'purse':{'from':2000,'to':3000},'speaker':'Rystall','portrait':'images/sabacc/people/rystall.jpg','cast':None,'text':"Lando's gonna kill me.",'hold':1800},{'cut':'images/sabacc/prologue/credits.jpg','caption':'A caption','hold':1500}]}
    r=[]
    for vw,vh in((1440,900),(390,800)):
        b,pg=open_page(pw,vw,vh,t); pg.wait_for_timeout(1500); r.append(shot(pg)); pg.keyboard.press('Enter'); pg.wait_for_timeout(500); r.append(shot(pg)); pg.wait_for_timeout(900); r.append(shot(pg)); pg.wait_for_function('beat==2'); pg.wait_for_timeout(1000); r.append(shot(pg)); b.close()
    cv2.imwrite('/tmp/v/types.jpg',np.vstack([np.hstack([cv2.resize(x,(480,300)) for x in r[:4]]),np.hstack([cv2.resize(x,(480,985)) for x in r[4:]])])); print(errs)
