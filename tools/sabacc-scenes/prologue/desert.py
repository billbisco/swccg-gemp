import cv2,numpy as np
OUT='/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/images/sabacc/prologue/tatooine-desert.jpg'
s=cv2.imread('/home/claude/work/liftoff/src/desert.png')[137:398,64:682].copy(); rng=np.random.RandomState(2); S=1920/618
h=cv2.cvtColor(s,cv2.COLOR_BGR2LAB).astype(int)
sky=((h[...,2]<=136)).astype(np.uint8); sky[110:]=0; sky=cv2.morphologyEx(sky,cv2.MORPH_OPEN,np.ones((3,3),np.uint8))
# only what hangs together with the top edge is sky; per column down to its first sand
low=np.array([ (np.where(sky[:,x]==0)[0][np.where(sky[:,x]==0)[0]>12].min() if (sky[12:,x]==0).any() else 110) for x in range(sky.shape[1])],np.float32)
low=cv2.medianBlur(low.reshape(1,-1),5)[0]; low=cv2.GaussianBlur(low.reshape(1,-1),(0,0),1.5)[0]
g=(cv2.fastNlMeansDenoisingColored(s,None,5,12,3,15)*.55+cv2.fastNlMeansDenoisingColored(s,None,9,12,5,17)*.15+cv2.GaussianBlur(s,(0,0),.7)*.30).astype(np.uint8); s=s[:258]; g=g[:258]; g=cv2.resize(g,(1920,int(258*S)),interpolation=cv2.INTER_CUBIC); g=cv2.bilateralFilter(g,9,14,5).astype(np.float32); H,W=g.shape[:2]
g=g*1.25-cv2.GaussianBlur(g,(0,0),4)*.25
line=np.interp(np.arange(W)/S,np.arange(618),low)*S
# sky: the posterised steps melt into one soft gradient, clouds kept
sk=cv2.resize(cv2.medianBlur(s,7),(W,H),interpolation=cv2.INTER_CUBIC).astype(np.float32)
fill=sk.copy()
for x in range(W): y=max(4,int(line[x])-8); fill[y:,x]=fill[y-3:y,x].mean(0)
sk=cv2.GaussianBlur(fill,(0,0),13)*.72+cv2.GaussianBlur(fill,(0,0),30)*.28
yy=np.arange(H)[:,None]; m=np.clip((yy-line[None])/3+.5,0,1)[...,None]
def noise(a,b): return cv2.resize(rng.randn(H//a,W//b).astype(np.float32),(W,H),interpolation=cv2.INTER_CUBIC)
d=np.clip((yy/H-.25)/.7,0,1); grain=noise(1,1)*2.6+noise(2,3)*2.4*d+noise(4,14)*2.6*d
out=sk*(1-m)+(g+grain[...,None]*m)*m
cv2.imwrite(OUT,np.clip(out,0,255).astype(np.uint8),[cv2.IMWRITE_JPEG_QUALITY,74,cv2.IMWRITE_JPEG_PROGRESSIVE,1,cv2.IMWRITE_JPEG_OPTIMIZE,1]); print(out.shape)
