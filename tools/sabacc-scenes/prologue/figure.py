import cv2,numpy as np
OUT='/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/images/sabacc/prologue/flight/'
W,H,O=260,560,4
def spline(p,n=14):
    p=np.array(p,float); q=[]
    for i in range(len(p)):
        a,b,c,d=p[i-1],p[i],p[(i+1)%len(p)],p[(i+2)%len(p)]
        for t in np.linspace(0,1,n,endpoint=False): q.append(.5*((2*b)+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3))
    return np.array(q)
def draw(ph):
    # ph 0..1 of a full step pair, seen from the front, walking towards us
    s=np.sin(ph*2*np.pi); up=abs(np.cos(ph*2*np.pi))*5; m=np.zeros((H*O,W*O),np.uint8); hl=np.zeros((H*O,W*O),np.float32)
    def f(p,sm=True,v=255,M=m):
        q=spline(p) if sm else np.array(p,float); cv2.fillPoly(M,[np.round(q*O).astype(int)],v)
    dx=s*4; cy=-up
    for side,l in ((-1,max(0,s)),(1,max(0,-s))):   # the back foot is lifted and higher up the picture
        x=130+side*21+dx*.5; fy=548-l*30
        f([(x-14,430),(x+14,430),(x+12,fy-22),(x-12,fy-22)],False); f([(x-15,fy-28),(x+15,fy-28),(x+18,fy-6),(x+13,fy),(x-13,fy),(x-18,fy-6)])
    h=s*9
    # the cloak: shoulders, arms beneath it, a hem that swings behind the step
    f([(130+dx,96+cy),(158+dx,108+cy),(186+dx,132+cy),(199+dx,190+cy),(206+dx+h*.3,280+cy),(205+h,370),(214+h*1.5,470),(190+h*1.2,482),(160+h,470),(131+h*.8,484),(100+h,472),(70+h*1.2,483),(48+h*1.5,468),(57+h,370),(54+dx+h*.3,280+cy),(61+dx,190+cy),(74+dx,132+cy),(102+dx,108+cy)])
    f([(130+dx,34+cy),(150+dx,46+cy),(154+dx,72+cy),(145+dx,98+cy),(130+dx,106+cy),(115+dx,98+cy),(106+dx,72+cy),(110+dx,46+cy)])
    # the hat: a wide brim, a low crown
    f([(130+dx,8+cy),(150+dx,12+cy),(158+dx,30+cy),(161+dx,50+cy),(99+dx,50+cy),(102+dx,30+cy),(110+dx,12+cy)])
    f([(130+dx,41+cy),(172+dx,46+cy),(198+dx,57+cy),(170+dx,66+cy),(130+dx,69+cy),(90+dx,66+cy),(62+dx,57+cy),(88+dx,46+cy)])
    a=cv2.resize(m,(W,H),interpolation=cv2.INTER_AREA).astype(np.float32)/255
    y=np.linspace(0,1,H)[:,None]; x=np.linspace(-1,1,W)[None]
    base=np.array([22,30,44],np.float32)*(1+.35*y[...,None])      # a warm near-black, sand light from below
    edge=np.clip(a-np.roll(np.roll(cv2.GaussianBlur(a,(0,0),2),4,1),3,0),0,1)*(x<.9); col=base+edge[...,None]*np.array([70,105,135])
    fold=np.zeros((H,W),np.float32)
    for k in(-38,-12,17,44): cv2.line(fold,(int(130+dx+k*.7),int(150+cy)),(int(130+h+k*1.45),462),1.,2)
    col=col+cv2.GaussianBlur(fold,(0,0),2.5)[...,None]*np.array([10,14,18])
    return np.dstack([np.clip(col,0,255),a*255]).astype(np.uint8)
fr=[draw(p) for p in (.25,.5,.75,1.0)]
for i,g in enumerate(fr[:3]): cv2.imwrite(OUT+f'figure-{i+1}.webp',g,[cv2.IMWRITE_WEBP_QUALITY,80])
sh=np.full((H,W*4+0,3),(150,210,235),np.float32)
for i,g in enumerate(fr): q=g[...,3:]/255.; sh[:,i*W:i*W+W]=sh[:,i*W:i*W+W]*(1-q)+g[...,:3]*q
cv2.imwrite('/tmp/v/fig.png',sh)
