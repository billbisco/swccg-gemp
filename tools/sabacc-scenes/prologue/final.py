import sys
from fly import *
D='/home/claude/work/round4-shots/'
def save(n,ims,vw,vh): sheet(ims,D+n,vw,vh)
table_css=open(W+'/css/gemp-001/sabacc.css').read()
with sync_playwright() as pw:
    for vw,vh,tag in((1440,900,'desktop'),(390,800,'phone')):
        for f,sid in(('arrival','arrival'),('desert-landing','exile'),('desert-liftoff','exile'),('farmer-walk','exile')):
            sc=scene(sid); sc={**sc,'beats':[{'flight':f},{'text':'x','bg':'images/sabacc/prologue/platform-327.jpg'}]}
            b,pg=open_page(pw,vw,vh,sc); pg.wait_for_selector('.ss-flight-on'); pg.wait_for_timeout(500); L=pg.evaluate('run.pause(0)'); r=[]
            for t in range(0,L+1,600 if f=='arrival' else 450): pg.evaluate(f'run.pause({t})'); pg.wait_for_timeout(330); r.append(shot(pg,f'{t/1000:.1f}'))
            save(f'{tag}-{f}.jpg',r,vw,vh); b.close()
        for sid,first,name in(('arrival',0,'platform-327'),(None,0,'after-the-technician'),('rystall',0,'downtown-plaza'),('lando-arrives',0,'montage-and-lando'),('exile',9,'desert-beats')):
            sc=scene(sid) if sid else [h['sceneAfter'] for h in scene('technician')['hands'] if 'sceneAfter' in h][0]; sc={**sc,'beats':sc['beats'][first:]}; b,pg=open_page(pw,vw,vh,sc); r=[]
            for i,bt in enumerate(sc['beats']):
                pg.wait_for_function(f'beat>={i}||fin',timeout=30000)
                if 'flight' in bt: pg.wait_for_function(f'beat>{i}',timeout=30000); continue
                if 'toss' in bt:
                    for w in (330,200,150,150,900): pg.wait_for_timeout(w); r.append(shot(pg,'pity credits'))
                    continue
                pg.wait_for_timeout(1500); r.append(shot(pg,str(i+first)))
                if 'hold' not in bt: pg.keyboard.press('Enter')
            pg.wait_for_function('fin',timeout=9000); save(f'{tag}-{name}.jpg',r,vw,vh)
            if tag=='desktop': print(name,pg.evaluate('played'))
            b.close()
print(errs)
