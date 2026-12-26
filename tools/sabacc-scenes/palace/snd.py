import sys; sys.path.insert(0,'/home/claude/work/r4')
import numpy as np,wave,subprocess,os
from scipy.signal import butter,sosfiltfilt,sosfilt,spectrogram
R=44100; OUT='/home/claude/wt-pal-scenes/src/gemp-swccg-async/src/main/web/audio/sabacc/campaign/'; os.makedirs(OUT,exist_ok=True); rng=np.random.RandomState(5)
def band(y,l,h,o=2): return sosfiltfilt(butter(o,[l,h],'band',fs=R,output='sos'),y)
def nz(n,l,h): x=band(rng.randn(n),l,h); return x/x.std()
def env(T,k,ms=60):
    e=np.interp(np.arange(int(T*R))/R,[a for a,_ in k],[b for _,b in k]); w=np.hanning(int(ms/1000*R)); return np.convolve(e,w/w.sum(),'same')
def write(n,x,peak,br):
    k=int(.03*R); x[:k]*=np.linspace(0,1,k); x[-k*6:]*=np.linspace(1,0,k*6); x=x/np.abs(x).max()*peak; w=wave.open(n+'.wav','wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(R); w.writeframes((x*32767).astype('<i2').tobytes()); w.close()
    subprocess.run(['ffmpeg','-y','-loglevel','error','-i',n+'.wav','-codec:a','libmp3lame','-b:a',br,'-map_metadata','-1',OUT+n+'.mp3'],check=True); return x
def ping(fs,T,d):
    t=np.arange(int(T*R))/R; return sum(np.sin(2*np.pi*f*t+rng.uniform(0,6))*np.exp(-t/(d*(fs[0]/f)**.6))*rng.uniform(.4,1) for f in fs)*(1-np.exp(-t/.0008))
# ---- sandcrawler: a big slow engine, tracks clanking round, tired metal; far off, then right beside you, then gone
T=12.2; n=int(T*R); t=np.arange(n)/R; L=env(T,[(0,.10),(3.6,.22),(4.8,.5),(7.2,1),(8.6,.95),(10.4,.35),(12.2,0)],500)
ph=2*np.pi*np.cumsum(27+1.2*np.sin(2*np.pi*.31*t))/R; eng=sum(np.sin(ph*k+k)/k**.75 for k in(1,2,3,4,5,6,8)); chug=.72+.28*np.sin(ph/4)**2
y=(np.tanh(eng*.6)*.55*chug+nz(n,30,95)*.38+nz(n,95,420)*.20*chug)*L
step=.215; tt=.1
while tt<T-.6:
    g=np.interp(tt,[0,3.6,5,7.4,8.6,10.4,12.2],[.02,.05,.3,1,.9,.2,0]); f=rng.uniform(170,240); p=ping([f,f*1.62,f*2.4,f*3.7,f*5.3],.5,.045)*.34*g; i=int(tt*R); k=min(n-i,len(p)); y[i:i+k]+=p[:k]
    c=nz(int(.12*R),900,4200)*np.exp(-np.arange(int(.12*R))/R/.02)*.055*g; k=min(n-i,len(c)); y[i:i+k]+=c[:k]; tt+=step*rng.uniform(.94,1.06)
for s0 in(5.3,6.9,8.3,9.5):   # a dry bearing
    m=int(.55*R); q=np.arange(m)/R; f=np.interp(q,[0,.2,.55],[520,690,560])*(1+.02*np.sin(2*np.pi*31*q)); sq=np.sin(2*np.pi*np.cumsum(f)/R); sq=np.tanh(sq*2)*np.sin(np.pi*q/.55)**2*(.6+.4*np.sin(2*np.pi*26*q)); i=int(s0*R); y[i:i+m]+=sq*.05*L[i:i+m]
a=write('sandcrawler',y,.5,'64k')
# ---- the palace gate: a jolt, chains and stone grinding, a stop
T=4.4; n=int(T*R); t=np.arange(n)/R; G=env(T,[(0,0),(.35,0),(.5,1),(3.2,.9),(3.45,.0),(4.4,0)],70); jud=.55+.45*np.clip(np.sin(2*np.pi*(6.2*t+.4*np.sin(2*np.pi*.7*t))),0,1)
y=(nz(n,35,130)*.6+nz(n,150,700)*.42*jud+nz(n,700,2600)*.12*jud**2)*G
f=62*(1+.05*np.sin(2*np.pi*.9*t)); y+=np.tanh(2.2*np.sin(2*np.pi*np.cumsum(f)/R))*.35*G*jud
f=np.interp(t,[0,.5,1.6,2.6,3.4],[300,340,410,360,300])*(1+.015*np.sin(2*np.pi*38*t)); y+=np.tanh(3*np.sin(2*np.pi*np.cumsum(f)/R)*jud)*.06*G
tt=.5
while tt<3.35: p=ping([rng.uniform(700,1000),1730,2650,4100],.25,.03)*.10; i=int(tt*R); y[i:i+len(p)]+=p; tt+=.155*rng.uniform(.9,1.1)
def boom(at,v):
    m=int(.9*R); q=np.arange(m)/R; b=np.sin(2*np.pi*(44*q+5*(1-np.exp(-q/.05))))*np.exp(-q/.2)+.5*nz(m,60,900)*np.exp(-q/.05)+.25*ping([130,212,341,560],.9,.16); i=int(at*R); y[i:i+m]+=b[:len(y)-i]*v
boom(.30,1.2); boom(3.3,.95); b=write('palace-gate',y,.55,'64k')
# ---- the rancor: a throat the size of a door. A rough low voice through two moving resonances, with breath
T=2.9; n=int(T*R); t=np.arange(n)/R; A=env(T,[(0,0),(.25,.45),(.6,.7),(.95,1),(1.7,.95),(2.3,.5),(2.9,0)],90)
f0=np.interp(t,[0,.5,1.0,1.6,2.9],[46,54,84,72,38]); rough=band(rng.randn(n),4,45); rough/=rough.std(); f=f0*(1+.075*rough); p=np.cumsum(f)/R; saw=2*(p%1)-1; sub=2*((p/2)%1)-1; flut=.55+.45*np.abs(np.sin(np.pi*np.cumsum(23+5*np.sin(2*np.pi*.8*t))/R))**1.5
src=(saw*.8+sub*.7)*flut+nz(n,80,3500)*.55*(.4+.6*flut)
def form(x,fc,q):   # a resonance that moves, in overlapping blocks
    o=np.zeros(n); w=2048; win=np.hanning(w); 
    for i in range(0,n-w,w//2):
        c=fc[i+w//2]; X=np.fft.rfft(x[i:i+w]*win); fr=np.fft.rfftfreq(w,1/R); o[i:i+w]+=np.fft.irfft(X/(1+((fr-c)/(c*q))**2),w)
    return o
y=form(src,np.interp(t,[0,.9,1.7,2.9],[210,470,400,190]),.32)+.55*form(src,np.interp(t,[0,.9,1.7,2.9],[700,1150,980,620]),.22)+.22*form(src,np.interp(t,[0,.9,2.9],[2100,2700,1900]),.2)+.35*sosfilt(butter(2,130,'low',fs=R,output='sos'),src)
y=np.tanh(y/np.std(y)*.9)*A; e=np.zeros(n); 
for d,v in((.061,.32),(.113,.24),(.187,.16),(.29,.09)): k=int(d*R); e[k:]+=y[:-k]*v
c=write('rancor-growl',y+e,.62,'80k')
import matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
fig,ax=plt.subplots(2,3,figsize=(16,7))
for j,(nm,y) in enumerate((('sandcrawler',a),('palace-gate',b),('rancor-growl',c))):
    ax[0,j].plot(np.arange(len(y))/R,y,lw=.3); ax[0,j].set_title(nm); f,q,s=spectrogram(y,R,nperseg=4096 if j<2 else 2048,noverlap=3000 if j<2 else 1700); ax[1,j].pcolormesh(q,f,10*np.log10(s+1e-11),cmap='magma',vmin=-90,vmax=-35,shading='auto'); ax[1,j].set_ylim(0,3500)
    print(nm,round(len(y)/R,1),'rms dB',round(20*np.log10(np.sqrt((y**2).mean())),1))
plt.tight_layout(); plt.savefig('sounds.png',dpi=60)
