# Suara lubang hitam Tasogare: seluruhnya sintesis, dan nyambung mulus waktu diulang (semua gelombang & derau genap satu putaran)
import numpy as np
from scipy.io import wavfile
SR=44100; T=24.0; N=int(SR*T); t=np.arange(N)/SR; rng=np.random.RandomState(7)
q=lambda f:round(f*T)/T                                   # frekuensi dibulatkan supaya genap
lfo=lambda n,p=0:np.sin(2*np.pi*(n*t/T+p))                # n putaran per lagu
def ton(f,mod=0,h=((1,1),)): ph=2*np.pi*q(f)*t+mod; return sum(a*np.sin(k*ph) for k,a in h)
def derau(lo,hi,seed):                                    # derau melingkar, disaring di ranah frekuensi
    r=np.random.RandomState(seed); fr=np.fft.rfftfreq(N,1/SR); A=np.exp(-np.log2(np.maximum(fr,1)/np.sqrt(lo*hi))**2/(2*(np.log2(hi/lo)/2.4)**2))/np.sqrt(np.maximum(fr,1)); x=np.fft.irfft(A*np.exp(2j*np.pi*r.rand(len(fr))),N); return x/np.abs(x).max()
def pan(x,p): return np.stack([x*np.sqrt(.5-.5*p),x*np.sqrt(.5+.5*p)],1)
H=[(k,1/k**1.25) for k in range(1,9)]
o=np.zeros((N,2))
napas=(.5-.5*np.cos(2*np.pi*t*2/T))**1.4                  # dua tarikan napas per putaran (12 detik)
kering=np.zeros((N,2)); basah=np.zeros((N,2))
# 1. dengung dasar, harmoniknya terbuka pas "menarik napas" (kebawa sampai speaker HP)
for f,p,a in((41.2,-.4,.42),(41.7,.4,.42),(58.3,0,.26),(61.7,.15,.22)):
    ph=2*np.pi*q(f)*t+.9*lfo(2,p); pus=130+430*napas
    x=sum(np.exp(-(np.log2(k*f/pus)/.85)**2)*np.sin(k*ph+k*k*.7)/k**.35 for k in range(2,17))*(.25+.75*napas)
    kering+=pan((.55*np.sin(ph)+.62*x)*a,p)
# 2. geraman yang bergetar kasar
kering+=pan(derau(80,340,1)*(.10+.55*napas)*(.6+.4*np.sin(2*np.pi*q(17)*t)),-.1)
# 3. rintihan: meluncur turun, sumbang, seperti paus di ruang kosong
for st,f0,f1,d,p,a in((2.0,392,247,6.5,-.6,.50),(4.2,370,233,5.5,.3,.26),(10.0,466,294,7.0,.6,.46),(16.0,349,185,7.5,-.3,.55),(18.0,330,196,5.5,.5,.26)):
    u=np.clip((t-st)/d,0,1); f=f0*(f1/f0)**(u*u*(3-2*u))*(1+.016*np.sin(2*np.pi*4.1*t+p)*u)
    ph=2*np.pi*np.cumsum(f)/SR; e=np.sin(np.pi*u)**1.5
    x=(np.sin(ph)+.5*np.sin(1.4142*ph+1)+.35*np.sin(2.01*ph)+.18*np.sin(3.02*ph))*e*a; kering+=pan(x*.30,p); basah+=pan(x,p)
# 4. tersedot: desis yang menguat lalu putus mendadak
for st,d,p,k in((3.5,6.,.6,3),(14.5,6.5,-.6,4)):
    u=np.clip((t-st)/d,0,1); e=u**3*(1-np.clip((u-.95)/.05,0,1)); x=derau(420,2400,k)*e*1.5; kering+=pan(x*.4,p); basah+=pan(x,p)
# 5. dentum sangat jarang
for st in(.4,9.6,21.5):
    u=np.maximum(t-st,0); x=np.sin(2*np.pi*(44*u+11*(1-np.exp(-u*8)))+.8*np.sin(2*np.pi*88*u))*np.exp(-u*2.4)*(1-np.exp(-u*60))*1.0; kering+=pan(x*.6,0); basah+=pan(x*.6,0)
R=int(SR*8); ir=rng.randn(R,2)*np.exp(-np.arange(R)/SR/2.0)[:,None]; ir[:int(.04*SR)]=0
W=np.fft.rfft(np.vstack([ir,np.zeros((N-R,2))]),axis=0); fr=np.fft.rfftfreq(N,1/SR)[:,None]; W*=1/(1+(fr/1900)**2)
w=np.fft.irfft(np.fft.rfft(basah,axis=0)*W,N,axis=0); o=kering+w/np.sqrt((w**2).mean())*.24
F=np.fft.rfft(o,axis=0); F*=(1-np.exp(-(fr/32)**4)); o=np.fft.irfft(F,N,axis=0)
o=np.tanh(o/np.abs(o).max()*1.6); o*=.86/np.abs(o).max()
wavfile.write('lubang_hitam.wav',SR,(o*32767).astype(np.int16))
m=o.mean(1); S=np.abs(np.fft.rfft(m))**2; f=np.fft.rfftfreq(N,1/SR)
print('sambungan',abs(o[0]-o[-1]).max(),'rata beda antar sampel',np.abs(np.diff(o,axis=0)).mean()); print('rms',np.sqrt((o**2).mean()),'energi >150Hz %.0f%%'%(100*S[f>150].sum()/S.sum()), [round(float(np.sqrt((m[i*SR*2:(i+1)*SR*2]**2).mean())),2) for i in range(12)])
