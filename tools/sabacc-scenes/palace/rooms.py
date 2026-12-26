from lib import *; import os
os.makedirs(I+'campaign/rooms',exist_ok=True)
R={'entrance-cavern':('JP-L-jabbaspalaceentrancecavern',.13,1.05,1.0,1.),'antechamber':('JPSD-L-jabbaspalaceantechamber',.13,1.02,1,1.),'lower-passages':('JPSD-D-jabbaspalacelowerpassages',.10,1.18,.88,1.05),
'droid-workshop':('JP-D-jabbaspalacedroidworkshop',.2,1.35,.82,1.1),'rancor-pit':('JP-D-jabbaspalacerancorpit',.14,1.2,.88,1.05),'audience-chamber':('JP-D-jabbaspalaceaudiencechamber',.17,1.12,.9,1.05)}
a=[]
for n,(s,x,gain,gam,sat) in R.items():
    im=load(s)[396:1092,196:1870]; h,w=im.shape[:2]; cw=int(h*16/9); x0=int(x*w); x0=min(x0,w-cw); im=descreen(im[:,x0:x0+cw]); o=finish(im,1600,900,.8,gam,gain,sat); save(f'campaign/rooms/{n}.jpg',o,78); a.append(cv2.resize(o,(800,450),interpolation=cv2.INTER_AREA)); print(n,os.path.getsize(I+f'campaign/rooms/{n}.jpg'))
cv2.imwrite('/tmp/v/rooms.jpg',np.vstack([np.hstack(a[i:i+2]) for i in(0,2,4)]))
cv2.imwrite('/home/claude/work/pal/rooms-sheet.jpg',cv2.imread('/tmp/v/rooms.jpg'))
