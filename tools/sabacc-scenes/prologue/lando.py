import cv2,numpy as np
from PIL import Image
scan=np.array(Image.open('/home/claude/work/scene-art/lando-light.gif').convert('RGB'))[:,:,::-1].copy()
X0,Y0,X1,Y1=99,297,644,674
im=cv2.fastNlMeansDenoisingColored(scan[Y0:Y1,X0:X1].copy(),None,4,9,5,15)
W='/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/images/sabacc/'
def ss(x): x=np.clip(x,0,1); return x*x*(3-2*x)
def make(CW,CH,scale,ox,oy,skin=(.555,.395),V=.13):
    a=cv2.resize(im,None,fx=scale,fy=scale,interpolation=cv2.INTER_LANCZOS4); a=cv2.bilateralFilter(a,7,14,5); a=np.clip(cv2.addWeighted(a,1.3,cv2.GaussianBlur(a,(0,0),1.8),-.3,0),0,255).astype(np.float32)
    h,w=a.shape[:2]; R=CW-ox-w; B=CH-oy-h
    # left: the curtain, stretched sideways; right: the bright window goes on
    k=int(w*.17); left=cv2.resize(a[:,2:k],(ox+k,h),interpolation=cv2.INTER_CUBIC)
    edge=cv2.GaussianBlur(a[:,w-14:w-4].mean(1,keepdims=True),(0,0),1,sigmaY=22)
    white=np.array([254,253,252],np.float32); fade=ss(np.arange(R)/150)[None,:,None]; row=np.hstack([left,a[:,k:],edge*(1-fade)+white*fade])
    b=np.clip((np.arange(k)-k*.45)/(k*.5),0,1)[None,:,None]; row[:,ox:ox+k]=left[:,ox:]*(1-b)+a[:,:k]*b
    b=np.clip((np.arange(40))/36,0,1)[None,:,None]; row[:,ox+w-40:ox+w]=row[:,ox+w-40:ox+w]*(1-b)+edge*b
    # above: the row just over his hair goes on up
    t0=cv2.GaussianBlur(row[1:3].mean(0,keepdims=True),(0,0),2); 
    hx0,hx1=ox+int(w*.33),ox+int(w*.62); seg=np.arange(hx0,hx1); f=((seg-hx0)/(hx1-hx0))[:,None]
    clean=t0.copy(); dark=t0[0,hx0:hx1].min(1,keepdims=True)<200
    out=np.vstack([np.repeat(clean,oy,0),row])
    # below: background first, then his jacket, widening as shoulders do
    bg=np.repeat(cv2.GaussianBlur(row[h-14:h-8].mean(0,keepdims=True),(0,0),3),B,0)
    r=row[h-9:h-5].mean(0); lum=r.mean(1); xs=np.arange(CW,dtype=np.float32); c=ox+w*.47
    mid=int(c); l=mid
    while l>0 and r[l].max()<118 or abs(l-mid)<w*.14: l-=1
    q=mid
    while q<CW-1 and r[q].max()<118 or abs(q-mid)<w*.16: q+=1
    jac=cv2.GaussianBlur(r[None].astype(np.float32),(0,0),3)[0]
    red=(r[:,2]-r[:,0]); s=[x for x in range(l,q) if red[x]>28]; s0,s1=int(ox+w*.415),int(ox+w*.592)
    print('shoulders',l,q,'skin',s0,s1)
    # the jacket's own colours beside the neck, across it
    cloth=jac.copy(); cloth[s0-14:s1+15]=np.linspace(jac[s0-15],jac[s1+15],s1-s0+29)
    low=np.zeros((B,CW,3),np.float32); side=r.copy(); side[l-6:q+7]=np.linspace(r[max(l-10,0)],r[min(q+10,CW-1)],q-l+13)
    side=cv2.GaussianBlur(side[None].astype(np.float32),(0,0),5)[0]
    for y in range(B):
        g=y/h; L=l-g*h*.95+ (g*h)**2/(h*1.1); Q=q+g*h*.8-(g*h)**2/(h*1.4)
        u=np.interp(xs,[L,s0,s1,Q],[l+12,s0,s1,q-34]); cl=np.stack([np.interp(u,xs,cloth[:,i]) for i in range(3)],1)
        sk=np.stack([np.interp(u,xs,jac[:,i]) for i in range(3)],1)
        t=g/V; half=(s1-s0)/2*(1-t); cc=(s0+s1)/2; ms=np.clip((half-np.abs(xs-cc))/3+.5,0,1)[:,None] if half>0 else 0
        j=cl*(1-ms)+sk*(1-.35*min(t,1))*ms
        m=(ss((xs-L)/3+.5)*ss((Q-xs)/3+.5))[:,None]
        low[y]=side*(1-m)+j*m
    f=out[-6:].copy(); out=np.vstack([out,low]); y=oy+h
    b=np.linspace(0,1,8)[:,None,None]; out[y-8:y]=out[y-8:y]*(1-b)+np.repeat(low[:1],8,0)*b
    n=np.random.RandomState(3).randn(CH,CW,1)*1.1
    return np.clip(out+n,0,255).astype(np.uint8)
if __name__=='__main__':
    a=make(1000,675,1.40,100,42); cv2.imwrite('ls.png',a); b=make(1160,628,1.30,218,26); cv2.imwrite('lt.png',b)
    o=np.zeros((675,2200,3),np.uint8);o[:675,:1000]=a;o[:628,1020:2180]=b; cv2.imwrite('/tmp/v/lando.png',o)
    cv2.imwrite(W+'people/lando-light.jpg',a,[cv2.IMWRITE_JPEG_QUALITY,88]); Image.fromarray(cv2.resize(b,(720,390),interpolation=cv2.INTER_AREA)[:,:,::-1]).quantize(256,method=Image.Quantize.MEDIANCUT,dither=Image.Dither.FLOYDSTEINBERG).save(W+'lando-light.png',optimize=True)
