import cv2,numpy as np
from PIL import Image
S='/home/claude/work/pal/src/H-'; I='/home/claude/wt-pal-scenes/src/gemp-swccg-async/src/main/web/images/sabacc/'
def load(n): return np.array(Image.open(S+n+'-hires.webp').convert('RGB'))[:,:,::-1].copy()
def descreen(im,sig=1.7,h=5):
    """the printed card's screen dots out, its picture kept: notch what repeats, then smooth"""
    f=im.astype(np.float32); H,W=f.shape[:2]; out=np.zeros_like(f); fy=np.fft.fftfreq(H)[:,None]; fx=np.fft.fftfreq(W)[None]; r=np.hypot(fx,fy)
    low=np.exp(-(r/.135)**6)                 # the dots sit above this; edges below it stay
    pad=48; g=cv2.copyMakeBorder(f,pad,pad,pad,pad,cv2.BORDER_REFLECT)
    H2,W2=g.shape[:2]; r=np.hypot(np.fft.fftfreq(W2)[None],np.fft.fftfreq(H2)[:,None]); low=np.exp(-(r/CUT)**6)
    for c in range(3): out[...,c]=np.fft.ifft2(np.fft.fft2(g[...,c])*low).real[pad:-pad,pad:-pad]
    o=np.clip(out,0,255).astype(np.uint8); return cv2.fastNlMeansDenoisingColored(o,None,h,h+4,5,15)
CUT=.135
def finish(im,w,h=None,sharp=.7,gamma=1.,gain=1.,sat=1.):
    h=h or round(im.shape[0]*w/im.shape[1]); o=cv2.resize(im,(w,h),interpolation=cv2.INTER_AREA if w<im.shape[1] else cv2.INTER_CUBIC).astype(np.float32)
    o=o*(1+sharp)-cv2.GaussianBlur(o,(0,0),1.8)*sharp; o=np.clip(o/255*gain,0,1)**gamma; l=(o*[.114,.587,.299]).sum(2,keepdims=True); o=l+(o-l)*sat
    return np.clip(o*255,0,255).astype(np.uint8)
def save(p,im,q=80): cv2.imwrite(I+p,im,[cv2.IMWRITE_JPEG_QUALITY,q,cv2.IMWRITE_JPEG_PROGRESSIVE,1,cv2.IMWRITE_JPEG_OPTIMIZE,1])
