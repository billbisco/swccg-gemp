import cv2,numpy as np
from PIL import Image
OUT='/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/images/sabacc/prologue/flight/'
src=np.array(Image.open('/tmp/v/dl/wiki-OVS15-36-YT_1300_Transport-remaster.webp').convert('RGB').crop((90,300,655,650)))[:,:,::-1].copy()
S=3
im=cv2.fastNlMeansDenoisingColored(src,None,5,9,5,15); im=cv2.resize(im,None,fx=S,fy=S,interpolation=cv2.INTER_CUBIC); im=cv2.bilateralFilter(im,9,16,7); im=np.clip(cv2.addWeighted(im.astype(np.float32),1.5,cv2.GaussianBlur(im,(0,0),3.2).astype(np.float32),-.5,0),0,255).astype(np.uint8)
H,W=im.shape[:2]
P=[(197,425),(203,385),(222,357),(255,337),(290,329),(325,335),(355,347),(375,349),(437,349),(450,335),(470,317),(500,318),(570,322),(660,324),(680,311),(710,309),(735,320),(800,327),(850,330),(900,339),(990,345),(1090,349),(1105,361),(1112,374),(1160,380),(1190,377),(1215,384),(1300,396),(1318,411),(1324,427),(1345,431),(1410,434),(1415,461),(1427,473),(1470,479),(1483,491),(1485,518),(1488,530),(1488,578),(1486,590),(1480,620),(1465,634),(1420,640),(1405,650),(1395,667),(1315,668),(1300,690),(1283,712),(1200,710),(1095,706),(1080,717),(1060,724),(1030,724),(1015,716),(900,714),(760,710),(690,706),(665,700),(640,683),(620,672),(520,665),(440,660),(428,642),(415,625),(340,612),(328,600),(325,580),(290,577),(255,570),(251,545),(251,514),(225,496),(205,466)]
o=4; m=np.zeros((H*o,W*o),np.uint8); cv2.fillPoly(m,[np.array(P)*o],255); m=cv2.resize(m,(W,H),interpolation=cv2.INTER_AREA)
# inside the outline, the black sky that shows between plates at the very edge goes too
lum=cv2.GaussianBlur(im.max(2),(0,0),2.5); ship=((lum>38)*255).astype(np.uint8)
ship=cv2.morphologyEx(ship,cv2.MORPH_CLOSE,cv2.getStructuringElement(cv2.MORPH_ELLIPSE,(41,41))); core=cv2.erode(m,np.ones((25,25)))
ship=np.maximum(ship,core); m=np.minimum(m,ship); m=cv2.GaussianBlur(cv2.erode(m,np.ones((3,3))),(0,0),1.3)
f=im.astype(np.float32)/255
# colours at the rim come from the hull, not from space
inn=cv2.erode((m>250).astype(np.uint8),np.ones((3,3)),iterations=4); band=((cv2.dilate((m>0).astype(np.uint8),np.ones((3,3)),iterations=8)>0)&(inn==0)).astype(np.uint8)
fill=cv2.inpaint(im,band,5,cv2.INPAINT_TELEA).astype(np.float32)/255; d=cv2.distanceTransform((m>250).astype(np.uint8),cv2.DIST_L2,5); k=np.clip(d/9,0,1)[...,None]; f=f*k+np.maximum(f,fill)*(1-k)
# daylight: the shadows open up (space black becomes dark grey), the blown highlights come down
l=f.max(2,keepdims=True); f=.115+f*.80; f=np.where(l>.8,f-(l-.8)*.25,f)
yy=np.linspace(0,1,H)[:,None,None]; g=np.clip((yy-.30)/.40,0,1); f=f*(1.10-.30*g)   # lit from above
rgba=np.dstack([np.clip(f*255,0,255),m]).astype(np.uint8)
A=4.6; M=cv2.getRotationMatrix2D((845,520),A,1); M[0,2]-=170; M[1,2]-=255
CW,CH=1350,560
pre=rgba.astype(np.float32); pre[...,:3]*=pre[...,3:]/255; r=cv2.warpAffine(pre,M,(CW,CH),flags=cv2.INTER_CUBIC); a=np.clip(r[...,3:],0,255); r=np.dstack([np.clip(r[...,:3]*255/np.maximum(a,1),0,255),a])
# levelled, and a touch flatter: standing on the ground it is seen from a little lower
ys=np.where(a[...,0].max(1)>128)[0]; print('hull y',ys.min(),ys.max()); xs=np.where(a[...,0].max(0)>128)[0]; print('x',xs.min(),xs.max())
SQ=.90; body=cv2.resize(r,(CW,int(CH*SQ)),interpolation=cv2.INTER_AREA); h=body.shape[0]
bottom=[ (np.where(body[:,x,3]>200)[0].max() if (body[:,x,3]>200).any() else 0) for x in range(CW)]
gear=np.zeros((h,CW,4),np.float32)
def poly(p,c):
    global gear
    q=np.zeros((h*4,CW*4),np.uint8); cv2.fillPoly(q,[np.round(np.array(p)*4).astype(int)],255); q=cv2.resize(q,(CW,h),interpolation=cv2.INTER_AREA).astype(np.float32)[...,None]/255
    gear=np.dstack([gear[...,:3]*(1-q)+np.array(c,np.float32)*q,np.maximum(gear[...,3:],q*255)])
G=max(bottom)+34; print('gear to',G,'of',h,'ratio',h/CW)
for x,back in ((455,14),(980,14),(330,0),(720,0),(1130,0)):
    b=bottom[x]-12; g=G-back; w=14 if back else 19; dk=.75 if back else 1
    c=lambda v:tuple(dk*i for i in v)
    poly([(x-w*.5,b),(x+w*.5,b),(x+w*.4,g-5),(x-w*.4,g-5)],c((78,76,74))); poly([(x-w*.18,b),(x+w*.12,b),(x+w*.1,g-5),(x-w*.15,g-5)],c((150,148,146)))
    poly([(x-w*1.9,g-7),(x+w*1.9,g-7),(x+w*2.3,g),(x-w*2.3,g)],c((58,56,55))); poly([(x-w*1.9,g-7),(x+w*1.9,g-7),(x+w*1.95,g-4.6),(x-w*1.95,g-4.6)],c((140,138,136)))
top=ys.min()*SQ-14; y0=int(top); y1=min(h,G+10)
body=body[y0:y1]; gear=gear[y0:y1]; print('canvas',body.shape,'ground at',(G-y0)/body.shape[0])
T=1000/CW
for n,p in (('ship-body',body),('ship-gear',gear)):
    p=p.copy(); p[...,:3]*=p[...,3:]/255; p=cv2.resize(p,None,fx=T,fy=T,interpolation=cv2.INTER_AREA); p[...,:3]=p[...,:3]*255/np.maximum(p[...,3:],1); p=np.clip(p,0,255).astype(np.uint8)
    cv2.imwrite(OUT+n+'.webp',p,[cv2.IMWRITE_WEBP_QUALITY,86]); cv2.imwrite(n+'.png',p); print(p.shape)
def over(b,l): q=l[...,3:]/255.; return b*(1-q)+l[...,:3]*q
b=cv2.imread('ship-body.png',-1); g=cv2.imread('ship-gear.png',-1)
cv2.imwrite('/tmp/v/ship.png',np.vstack([over(over(np.full(b.shape[:2]+(3,),c,np.float32),g),b) for c in ((225,190,150),(90,130,200))]))
