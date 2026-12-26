import cv2,numpy as np
OUT='/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/images/sabacc/prologue/flight/'
src=cv2.imread('/home/claude/work/liftoff/src/city.png'); print(src.shape); cv2.imwrite('/tmp/v/citysrc.png',src)
x0,y0=70,240; c=src[y0:700,x0:690].copy()
def smooth(im,h,s,sh):
    im=cv2.fastNlMeansDenoisingColored(im,None,h,12,5,17); im=cv2.resize(im,None,fx=s,fy=s,interpolation=cv2.INTER_CUBIC); im=cv2.bilateralFilter(im,9,18,7); return cv2.addWeighted(im,1+sh,cv2.GaussianBlur(im,(0,0),s*1.1),-sh,0)
s=smooth(c,6,2,.7); H,W=s.shape[:2]
city=[(24,237),(60,215),(110,175),(170,146),(250,132),(325,108),(400,86),(470,74),(480,62),(560,60),(640,42),(655,42),(740,64),(790,72),(850,90),(925,112),(1010,122),(1080,140),(1150,166),(1195,208),(1220,236),(1160,250),(1060,272),(1000,290),(900,318),(800,346),(716,366),(712,380),(704,382),(698,410),(664,430),(660,446),(640,466),(641,480),(649,494),(646,502),(637,518),(636,700),(634,872),(630,880),(626,880),(623,870),(622,700),(620,518),(612,502),(610,494),(616,480),(617,466),(600,446),(596,430),(562,410),(556,382),(546,380),(543,366),(470,342),(400,322),(330,302),(250,286),(180,268),(110,250),(60,241)]
o=3;m=np.zeros((H*o,W*o),np.uint8);cv2.fillPoly(m,[np.array(city)*o],255);m=cv2.GaussianBlur(cv2.resize(m,(W,H),interpolation=cv2.INTER_AREA),(0,0),1.1)
f=s.astype(np.float32)/255; l=(f*[.114,.587,.299]).sum(2,keepdims=True); f=l+(f-l)*.95
f=np.clip((f-.10)*1.14,0,1)**1.04; f*=np.array([.99,1.0,1.03])      # bright, a little more body than the scan
c4=np.dstack([np.clip(f*255,0,255),m])[20:,10:1232].astype(np.uint8); cv2.imwrite(OUT+'city-light.webp',c4,[cv2.IMWRITE_WEBP_QUALITY,82])
# the art's own bright sky with the city taken out of it: 1200x675 upwards
art=src[200:838,66:676].copy(); mm=np.zeros(art.shape[:2],np.uint8); cv2.fillPoly(mm,[(np.array(city)/2+[x0-66,y0-200]).astype(np.int32)],255); mm=cv2.dilate(mm,np.ones((13,13)))
art=cv2.medianBlur(art,5); art=cv2.fastNlMeansDenoisingColored(art,None,10,16,7,21)
sm=cv2.inpaint(cv2.resize(art,None,fx=.25,fy=.25,interpolation=cv2.INTER_AREA),(cv2.resize(mm,None,fx=.25,fy=.25)>0).astype(np.uint8)*255,9,cv2.INPAINT_TELEA)
big=cv2.GaussianBlur(cv2.resize(sm,(art.shape[1],art.shape[0]),interpolation=cv2.INTER_CUBIC),(0,0),7).astype(np.float32); k=cv2.GaussianBlur(mm,(0,0),6)[...,None]/255.
a=art*(1-k)+big*k; a=cv2.bilateralFilter(a.astype(np.float32),13,30,9); a=cv2.GaussianBlur(a,(0,0),1.2)
HH=int(1200*a.shape[0]/a.shape[1]); a=cv2.resize(a,(1200,HH),interpolation=cv2.INTER_CUBIC); rng=np.random.RandomState(4)
def noise(h,w,octs=6,base=4):
    n=np.zeros((h,w),np.float32);q=1;t=0
    for i in range(octs):
        g=rng.rand(base*2**i+2,int(base*2**i*w/h)+2).astype(np.float32); n+=q*cv2.resize(g,(w,h),interpolation=cv2.INTER_CUBIC); t+=q; q*=.55
    return n/t
lab=cv2.cvtColor(np.clip(a/255,0,1).astype(np.float32),cv2.COLOR_BGR2LAB); ab=cv2.GaussianBlur(lab[...,1:],(0,0),45); lab[...,1:]=ab*np.array([.5,1.0]); a=cv2.cvtColor(lab,cv2.COLOR_LAB2BGR)*255
a=a*(1+(noise(HH,1200)[...,None]-.5)*.10)*np.array([1.0,1.0,1.0]); a=np.clip(128+(a-128)*1.12,0,255)
cv2.imwrite(OUT+'sky-light.webp',a[:810].astype(np.uint8),[cv2.IMWRITE_WEBP_QUALITY,76])
# bright white clouds, and dust of the desert: the pale cloud, coloured again
p=cv2.imread(OUT+'cloud-pale.webp',-1).astype(np.float32); L=p[...,:3].mean(2,keepdims=True)/255
al=p[...,3:]; 
w=np.clip(.80+.30*(L-.6),0,1)*np.array([255,250,246]); cv2.imwrite(OUT+'cloud-white.webp',cv2.resize(np.dstack([np.clip(w,0,255),al]).astype(np.uint8),(720,420),interpolation=cv2.INTER_AREA),[cv2.IMWRITE_WEBP_QUALITY,60])
d=np.clip(.97+.42*(L-.70),.74,1.06)*np.array([168,212,236]); cv2.imwrite(OUT+'dust.webp',cv2.resize(np.dstack([np.clip(d,0,255),al*.9]).astype(np.uint8),(640,374),interpolation=cv2.INTER_AREA),[cv2.IMWRITE_WEBP_QUALITY,60])
def over(b,l): q=l[...,3:]/255.; return b*(1-q)+l[...,:3]*q
t=a.copy(); y=280; cc=cv2.resize(c4,None,fx=.7,fy=.7,interpolation=cv2.INTER_AREA); t[y:y+cc.shape[0],170:170+cc.shape[1]]=over(t[y:y+cc.shape[0],170:170+cc.shape[1]],cc)
u=np.full((HH,720,3),(120,180,215),np.float32); u[:420]=over(np.full((420,720,3),(200,170,120),np.float32),cv2.imread(OUT+'cloud-white.webp',-1)); u[420:794,:640]=over(u[420:794,:640],cv2.imread(OUT+'dust.webp',-1))
cv2.imwrite('/tmp/v/sky.jpg',np.hstack([t,u]))
