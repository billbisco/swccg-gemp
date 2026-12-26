import cv2,numpy as np
from PIL import Image
a=np.array(Image.open('/tmp/v/dl/tiree.gif').convert('RGB'))[137:318,43:304][:,:,::-1].copy()
a=cv2.fastNlMeansDenoisingColored(a,None,4,8,5,15); H=390; s=H/a.shape[0]
a=cv2.resize(a,None,fx=s,fy=s,interpolation=cv2.INTER_LANCZOS4); a=cv2.bilateralFilter(a,7,16,5).astype(np.float32)
W=720; L=(W-a.shape[1])//2; R=W-a.shape[1]-L
o=cv2.copyMakeBorder(a,0,0,L,R,cv2.BORDER_REFLECT_101); soft=cv2.GaussianBlur(o,(0,0),11); x=np.arange(W); d=np.maximum(L-x,x-(W-R-1))
k=np.clip(d/18,0,1)[None,:,None]; o=(o*(1-k)+soft*k)*(1-.55*np.clip(d/max(L,1),0,1))[None,:,None]
Image.fromarray(np.clip(o,0,255).astype(np.uint8)[:,:,::-1]).quantize(256,dither=Image.Dither.FLOYDSTEINBERG).save('/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/images/sabacc/campaign/tiree.png',optimize=True)
