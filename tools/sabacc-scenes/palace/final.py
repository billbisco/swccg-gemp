from fly import *
D='/home/claude/work/pal/shots/'
with sync_playwright() as pw:
    for vw,vh,tag in((1440,900,'desktop'),(390,800,'phone')):
        for f,step in(('crossing',800),('gates',1300),('gate-opens',650)):
            sc=scene('sandcrawler'); sc={**sc,'beats':[{'flight':f},{'text':'x','bg':'images/sabacc/campaign/rooms/antechamber.jpg'}]}
            b,pg=open_page(pw,vw,vh,sc); pg.wait_for_selector('.ss-flight-on'); pg.wait_for_timeout(500); L=pg.evaluate('run.pause(0)'); r=[]
            for t in range(0,L+1,step): pg.evaluate(f'run.pause({t})'); pg.wait_for_timeout(330); r.append(shot(pg,f'{t/1000:.1f}'))
            sheet(r,D+f'{tag}-{f}.jpg',vw,vh); b.close()
        allb=[]
        for sid in('sandcrawler','palace-door','malakili-before','malakili-after','jabba-summons'):
            sc=scene(sid); b,pg=open_page(pw,vw,vh,sc)
            for i,bt in enumerate(sc['beats']):
                pg.wait_for_function(f'beat>={i}||fin',timeout=30000)
                if 'flight' in bt: pg.wait_for_function(f'beat>{i}||fin',timeout=30000); continue
                if 'toss' in bt:
                    for w in(260,330,900): pg.wait_for_timeout(w); allb.append(shot(pg,'tip'))
                    continue
                pg.wait_for_timeout(1500); allb.append(shot(pg,f'{sid} {i}'))
                if 'hold' not in bt: pg.keyboard.press('Enter')
            pg.wait_for_function('fin',timeout=9000)
            if tag=='desktop': print(sid,pg.evaluate('played'))
            b.close()
        sheet(allb,D+f'{tag}-scenes.jpg',vw,vh)
print(errs)
