from lib import *; import os
os.makedirs(I+'campaign/scenes',exist_ok=True); F=I+'campaign/scenes/'
# ---- people
P={'bib':('JP-D-bibfortuna',(200,604,1276,1330),1.15,.9),'jabba':('JP-D-jabbathehutt',(196,598,1296,1340),1.12,.92),'gatekeeper':('JP-L-kechukekukuta',(196,600,1290,1338),1.05,.95),'malakili':('JP-D-malakili',(196,598,1296,1340),1.3,.92)}
a=[]
for n,(s,b,gain,gam) in P.items():
    im=load(s)[b[1]:b[3],b[0]:b[2]]; o=finish(descreen(im),1000,675,.7,gam,gain,1.05); save(f'people/{n}.jpg',o,82); a.append(o)
im=load('JP-D-rancor')[630:1250,204:1306]; r=finish(descreen(im),1600,900,.8,.98,1.2,1.08); save('people/rancor.jpg',r,76); a+=[cv2.resize(r,(1000,675))]
# ---- the palace at dusk, all of it
im=load('JP-D-tatooinejabbaspalace')[396:1092,196:1870]; p=finish(descreen(im),1900,None,.8,.85,1.15,1.1); save('campaign/scenes/jabbas-palace.jpg',p,76); a.append(cv2.resize(p,(1000,675)))
cv2.imwrite('/tmp/v/people.jpg',np.vstack([np.hstack([cv2.resize(x,(640,432)) for x in a[i:i+3]]) for i in(0,3)]))
# ---- the sandcrawler, out of its sky
w=finish(descreen(load('SE-D-wittinssandcrawler')[560:1300,170:1330]),1740,None,.7,.68,1.35,1.1); H,W=w.shape[:2]
poly=[(204,212),(306,136),(420,150),(965,282),(990,304),(1300,382),(1308,414),(1445,466),(1452,560),(1466,745),(1497,766),(1470,838),(1449,846),(1446,890),(1412,944),(1400,955),(740,955),(545,938),(532,915),(515,880),(512,856),(490,848),(484,826),(300,450),(218,250)]
o=4;m=np.zeros((H*o,W*o),np.uint8);cv2.fillPoly(m,[np.array(poly)*o],255);m=cv2.GaussianBlur(cv2.erode(cv2.resize(m,(W,H),interpolation=cv2.INTER_AREA),np.ones((7,7))),(0,0),1.2)
inn=cv2.erode((m>250).astype(np.uint8),np.ones((3,3)),iterations=9);band=((cv2.dilate((m>0).astype(np.uint8),np.ones((3,3)),iterations=8)>0)&(inn==0)).astype(np.uint8)
fill=cv2.inpaint(w,band,5,cv2.INPAINT_TELEA).astype(np.float32);d=cv2.distanceTransform((m>250).astype(np.uint8),cv2.DIST_L2,5);k=np.clip(d/16,0,1)[...,None];c=w*k+fill*(1-k)
# warm afternoon on rust instead of blue dusk
c=c*np.array([.80,.98,1.16])+np.array([6,8,14]); lab=cv2.cvtColor(np.clip(c/255,0,1).astype(np.float32),cv2.COLOR_BGR2LAB); e=1-np.clip(d/30,0,1); lab[...,1]=lab[...,1]*(1-e)+np.maximum(lab[...,1],7)*e; lab[...,2]=lab[...,2]*(1-e)+np.clip(lab[...,2],8,30)*e; c=cv2.cvtColor(lab,cv2.COLOR_LAB2BGR)*255; box=(190,120,1510,975)
body=np.dstack([np.clip(c,0,255),m]).astype(np.uint8)[box[1]:box[3],box[0]:box[2]]; T=1100/body.shape[1]
# its shadow on the sand belongs to the same picture, so it can't come loose from it on any screen
PADB=70; hh,ww=body.shape[0]+PADB,body.shape[1]; yy,xx=np.mgrid[0:hh,0:ww]; sh=np.clip(1-np.hypot((xx-600)/640,(yy-845)/62),0,1); sh=(sh*sh*(3-2*sh))**.8*190; sh[yy<800]=0
under=np.zeros((hh,ww,4),np.float32); under[...,:3]=(14,30,58); under[...,3]=sh; bb=np.zeros((hh,ww,4),np.float32); bb[:body.shape[0]]=body; qa=bb[...,3:]/255; ua=under[...,3:]/255*(1-qa); oa=qa+ua; body=np.dstack([(bb[...,:3]*qa+under[...,:3]*ua)/np.maximum(oa,1e-4),oa*255]); body=np.clip(body,0,255).astype(np.uint8)
rs=lambda x:cv2.resize(x,None,fx=T,fy=T,interpolation=cv2.INTER_AREA)
cv2.imwrite(F+'sandcrawler.webp',rs(body),[cv2.IMWRITE_WEBP_QUALITY,82]); print(rs(body).shape,955-120,(955-120)/(975-120))
# its tracks: the shoes run round, three pictures of them
PIT=33
fr=[]
for q in range(3):
    t=np.zeros((H,W,4),np.float32)
    def pl(p,col,al=255):
        global t
        z=np.zeros((H*3,W*3),np.uint8);cv2.fillPoly(z,[np.round(np.array(p,float)*3).astype(int)],255);z=cv2.resize(z,(W,H),interpolation=cv2.INTER_AREA).astype(np.float32)[...,None]/255*al/255;t=np.dstack([t[...,:3]*(1-z)+np.array(col,np.float32)*z,np.maximum(t[...,3:],z*255)])
    for x0,x1 in((545,800),(812,1085),(1150,1415)):
        x=x0-PIT+q*PIT/3
        while x<x1:
            a0,a1=max(x,x0),min(x+PIT*.62,x1)
            if a1-a0>4: pl([(a0,938),(a1,938),(a1-1,961),(a0+1,961)],(38,50,62)); pl([(a0,938),(a1,938),(a1,944),(a0,944)],(84,110,138))
            x+=PIT
    g=rs(cv2.copyMakeBorder(np.clip(t,0,255).astype(np.uint8)[box[1]:box[3],box[0]:box[2]],0,PADB,0,0,cv2.BORDER_CONSTANT,value=(0,0,0,0))); fr.append(g); cv2.imwrite(F+f'tracks-{q+1}.webp',g,[cv2.IMWRITE_WEBP_QUALITY,70])
def over(b,l): z=l[...,3:]/255.; return b*(1-z)+l[...,:3]*z
bg=np.full(fr[0].shape[:2]+(3,),(150,190,225),np.float32); cv2.imwrite('/tmp/v/sc.png',np.vstack([over(over(bg,rs(body)),fr[0]),over(over(bg,rs(body)),fr[1])[520:]]))
# ---- the Dune Sea
rng=np.random.RandomState(3)
im=load('Premiere-L-tatooinedunesea')[400:1088,202:1864]; e=finish(descreen(im,h=8),1700,None,.5,1.0,1.06,1.2).astype(np.float32); H,W=e.shape[:2]
yy=np.arange(H)[:,None]/H; g=(cv2.resize(rng.randn(H,W//2).astype(np.float32),(W,H))*2.2+cv2.resize(rng.randn(H//3,W//12).astype(np.float32),(W,H),interpolation=cv2.INTER_CUBIC)*2.6)*np.clip((yy-.42)/.4,0,1); e=np.clip(e+g[...,None],0,255)
cv2.imwrite(F+'dune-sea.jpg',e.astype(np.uint8),[cv2.IMWRITE_JPEG_QUALITY,76])
K=H/707; x=np.arange(W); c=np.interp(x,[0,240,430,600,760,880,1060,1300,1480,1700],np.array([462,460,480,522,550,574,585,591,579,560])*K); c=cv2.GaussianBlur(c.reshape(1,-1).astype(np.float32),(0,0),25,borderType=cv2.BORDER_REPLICATE)[0]
a=np.clip((np.arange(H)[:,None]-c[None])/5,0,1)*255; near=np.dstack([e,a]).astype(np.uint8)[int(440*K):]; print('near',near.shape,440/707)
# more sand below, so it reaches the bottom of any screen
low=np.repeat(near[-40:].mean(0,keepdims=True),260,0); low=cv2.GaussianBlur(low.astype(np.float32),(0,0),30,sigmaY=1); base=low[:1].copy(); low[...,:3]+=(cv2.resize(rng.randn(130,W//4).astype(np.float32),(W,260))*3)[...,None]; near=np.vstack([near,np.clip(low,0,255).astype(np.uint8)])
k=np.linspace(0,1,40)[:,None,None]; h0=near.shape[0]-260; near[h0-40:h0]=(near[h0-40:h0]*(1-k)+base*k).astype(np.uint8); cv2.imwrite(F+'dune-near.webp',near,[cv2.IMWRITE_WEBP_QUALITY,72]); print(near.shape)
# ---- inside the gate, looking in
im=load('JP-D-jabbaspalaceentrancecavern')[396:1092,196:1870]; cw=int(696*16/9); t=finish(descreen(im[:,380:380+cw]),1500,844,.7,.84,1.35,1.1); save('campaign/scenes/entrance-tunnel.jpg',t,74)
# ---- the gate: riveted plates, drawn
W,H=1500,1000; rng=np.random.RandomState(8)
def n(a,b,s=1): return cv2.resize(rng.randn(a,b).astype(np.float32),(W,H),interpolation=cv2.INTER_CUBIC)*s
L=np.full((H,W),66,np.float32)+n(8,10,5)+n(60,30,4)+n(300,14,3)+n(500,750,3)
def slab(x0,y0,x1,y1,d,b=9):
    L[y0:y1,x0:x1]+=d; L[y0:y0+b,x0:x1]+=26; L[y0:y1,x0:x0+b]+=12; L[y1-b:y1,x0:x1]-=30; L[y0:y1,x1-b:x1]-=20
for i in range(6):
    for j in range(5): slab(j*300+4,i*160+4,j*300+296,i*160+156,rng.randint(-7,8))
for j in range(6): x=max(0,min(W-46,j*300-23)); slab(x,0,x+46,960,10,6)
for y in(300,620): slab(0,y,W,y+44,14,7)
Y,X=np.mgrid[0:H,0:W]
def rivet(cx,cy,q=9):
    y0,y1,x0,x1=max(0,cy-22),min(H,cy+22),max(0,cx-22),min(W,cx+22); yy,xx=Y[y0:y1,x0:x1],X[y0:y1,x0:x1]; d=np.hypot(xx-cx,yy-cy); L[y0:y1,x0:x1]-=np.clip(1-np.abs(np.hypot(xx-cx-3,yy-cy-4)-q)/5,0,1)*18; b=d<q; L[y0:y1,x0:x1][b]=74+(-(xx-cx)-(yy-cy))[b]*2.6
for j in range(6):
    for y in range(40,960,80): rivet(max(12,min(W-12,j*300)),y)
for y in(322,642):
    for x in range(75,W,75): rivet(x,y,8)
slab(0,900,W,968,6,10); L[968:]=20
rust=np.clip(n(20,30)*.5+n(70,40)*.35+n(200,24)*.3,0,1.4)[...,None]; o=L[...,None]*np.array([.80,.95,1.10]); o=o*(1-.45*np.clip(rust,0,1))+np.array([22,48,92])*.45*np.clip(rust,0,1)*(L[...,None]/60)
o*=(1.12-.35*np.linspace(0,1,H)[:,None,None]); al=np.full((H,W),255,np.uint8); al[968:]=0
for x in range(0,W,60): cv2.fillPoly(al,[np.array([(x+8,966),(x+52,966),(x+44,994),(x+16,994)])],255)
cv2.imwrite(F+'gate.webp',np.dstack([np.clip(o,0,255).astype(np.uint8),al]),[cv2.IMWRITE_WEBP_QUALITY,68])
cv2.imwrite('/tmp/v/gate.jpg',np.vstack([np.clip(o,0,255).astype(np.uint8),cv2.resize(t,(1500,844)),over(np.full(near.shape[:2]+(3,),(160,100,100),np.float32),near)[:,:1500]]))
