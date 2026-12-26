import numpy as np,subprocess,wave
from scipy.signal import butter,sosfilt,sosfiltfilt,spectrogram
R=44100; OUT='/home/claude/wt-r4-visuals/src/gemp-swccg-async/src/main/web/audio/sabacc/prologue/'
rng=np.random.RandomState(7)
def save(n,x,br='64k',ch=1):
    x=x/np.abs(x).max(); return x
def write(n,x,peak,br):
    x=x/np.abs(x).max()*peak; w=wave.open(n+'.wav','wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(R); w.writeframes((x*32767).astype('<i2').tobytes()); w.close()
    subprocess.run(['ffmpeg','-y','-loglevel','error','-i',n+'.wav','-codec:a','libmp3lame','-b:a',br,'-map_metadata','-1',OUT+n+'.mp3'],check=True); return x
# ---- credits: struck metal is a handful of inharmonic partials, each dying away at its own pace (high ones first), behind a click
def bodyof(f0):
    # the ringing modes of a small free plate/disc (ratios of a thin disc, a little detuned per credit)
    r=np.array([1,1.73,2.33,3.01,3.91,4.79,5.98])*(1+rng.randn(7)*.018); f=f0*r; f=np.sort(np.r_[f,f[:4]*(1+rng.uniform(.004,.011,4))])   # mode pairs beat
    return f[f<17500]
def hit(f,v,damp,n=int(.75*R)):
    t=np.arange(n)/R; y=np.zeros(n)
    for k in f:
        a=rng.uniform(.35,1)*(f[0]/k)**.35*(v**(.25*k/f[0]/2)); d=damp*rng.uniform(.8,1.2)*(f[0]/k)**.75
        y+=a*np.sin(2*np.pi*k*t+rng.uniform(0,6.28))*np.exp(-t/d)
    c=rng.randn(n)*np.exp(-t/.0016); c=sosfilt(butter(2,[2500,14000],'band',fs=R,output='sos'),c); y=y/len(f)*2.2+c*.8
    y*=1-np.exp(-t/.00022); return y*v
AT=[0,110,190,330,470]; B=[230,130,70]           # as sabaccScenes.js throws them (TOSS): ms after the first lands, and the bounces
F=[2350,3150,2050,2750,3600]
x=np.zeros(int(1.9*R))
def add(ms,y):
    i=max(0,int(ms/1000*R)); y=y[:len(x)-i]; x[i:i+len(y)]+=y
for a,f0 in zip(AT,F):
    f=bodyof(f0); t=a
    for j,v in enumerate((1,.5,.26,.13)):
        add(t+rng.uniform(-3,3),hit(f,v*rng.uniform(.85,1.1),.13 if j else .10)); t+=B[j] if j<3 else 0
    for j in range(5): t+=max(14,42-7*j); add(t,hit(f,.09*.72**j,.05))      # it settles, chattering
x+=.22*np.r_[np.zeros(int(.021*R)),x[:-int(.021*R)]]*0.35   # a whisper of the ground's echo
coins=write('credits-drop',x,.62,'96k')
# ---- engines: low filtered noise, and a whine that falls or rises
def band(y,l,h,o=2): return sosfiltfilt(butter(o,[l,h],'band',fs=R,output='sos'),y)
def env(T,k): return np.interp(np.arange(int(T*R))/R,[a for a,_ in k],[b for _,b in k])
def smooth(e,ms=60): w=np.hanning(int(ms/1000*R)); return np.convolve(e,w/w.sum(),'same')
def engine(T,loud,cut,pitch,whine,thud=None):
    n=int(T*R); w=rng.randn(n); lo=band(w,38,120); mid=band(rng.randn(n),110,420); hi=band(rng.randn(n),400,2200); lo/=lo.std(); mid/=mid.std(); hi/=hi.std()
    L=smooth(env(T,loud),160); C=smooth(env(T,cut),160); t=np.arange(n)/R; P=smooth(env(T,pitch),200)*(1+.004*np.sin(2*np.pi*4.7*t)); ph=2*np.pi*np.cumsum(P)/R
    flut=1+.16*band(rng.randn(n),2,14,1)/.02*.02
    y=L*(lo*.55+mid*.42*(.4+C)+hi*.20*C)*flut
    wh=(np.sin(ph)+.55*np.sin(ph*1.507+1)+.3*np.sin(ph*2.013+2)+.18*np.sin(ph*3.02))*(1+.15*np.sin(2*np.pi*23*t)); y+=smooth(env(T,whine),200)*wh*.30
    if thud:
        i=int(thud*R); m=min(n-i,int(.6*R)); q=np.arange(m)/R; y[i:i+m]+=1.5*np.sin(2*np.pi*(52*q+6*np.exp(-q/.05)))*np.exp(-q/.12)*(1-np.exp(-q/.004)); m=min(n-i,int(1.1*R)); q=np.arange(m)/R; hs=band(rng.randn(m),1800,6500); y[i:i+m]+=.16*hs/hs.std()*np.exp(-q/.28)*(1-np.exp(-q/.05))
    f=np.ones(n); k=int(.12*R); f[:k]=np.linspace(0,1,k); f[-k*4:]=np.linspace(1,0,k*4); return np.tanh(y*.55)*f
land=write('engine-landing',engine(5.6,[(0,.12),(1.6,.8),(3.0,1),(3.3,.75),(4.2,.18),(5.6,0)],[(0,.2),(2.6,.9),(3.4,.5),(4.4,.05),(5.6,0)],[(0,620),(2.6,520),(3.3,430),(5.6,95)],[(0,.10),(2,.34),(3.4,.42),(5,.12),(5.6,0)],3.2),.42,'64k')
lift=write('engine-liftoff',engine(5.6,[(0,.08),(1.0,.75),(2.0,1),(3.2,.7),(4.6,.22),(5.6,0)],[(0,.1),(1.2,.8),(2.2,1),(4,.35),(5.6,0)],[(0,120),(1.4,430),(2.6,640),(4,760),(5.6,700)],[(0,.12),(1.6,.42),(3,.34),(4.6,.10),(5.6,0)]),.42,'64k')
import matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
fig,ax=plt.subplots(2,3,figsize=(16,7))
for j,(n,y,top) in enumerate((('credits-drop',coins,18000),('engine-landing',land,4000),('engine-liftoff',lift,4000))):
    ax[0,j].plot(np.arange(len(y))/R,y,lw=.4); ax[0,j].set_title(n+'.mp3: waveform'); f,t,s=spectrogram(y,R,nperseg=1024 if j==0 else 4096,noverlap=900 if j==0 else 3000); ax[1,j].pcolormesh(t,f,10*np.log10(s+1e-11),cmap='magma',vmin=-95,vmax=-35,shading='auto'); ax[1,j].set_ylim(0,top); ax[1,j].set_ylabel('Hz'); ax[1,j].set_xlabel('s')
    k=y[:]; S=np.abs(np.fft.rfft(k))**2; fr=np.fft.rfftfreq(len(k),1/R); print(n,'s',round(len(y)/R,2),'centroid',int((S*fr).sum()/S.sum()),'rms dB',round(20*np.log10(np.sqrt((y**2).mean())),1))
plt.tight_layout(); plt.savefig('/home/claude/work/round4-shots/sounds.png',dpi=70)
