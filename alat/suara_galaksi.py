# Suara galaksi Tasogare: paduan suara yang sangat jauh, dengung hangat, dan denting kaca sesekali. Seluruhnya sintesis, nyambung mulus waktu diulang.
#   galaksi.ogg       : MONO, dari arah galaksinya        galaksi_ruang.ogg : STEREO, udara di sekeliling pemain
import sys, numpy as np
from pathlib import Path
exec((Path(__file__).resolve().parent/'suara_lubang_hitam.py').read_text().split('# ---- sumbernya')[0])   # (alat-alat yang sama)
terang=lambda f:(1-np.exp(-(f/60)**4))/(1+(f/1500)**2)/np.sqrt(1+(f/2600)**4)
L=Lagu(48.,41); t=L.t
def jendela(a,b,naik=4.,turun=5.):                        # muncul dan hilang pelan
    x=np.clip((t-a)/naik,0,1)*np.clip((b-t)/turun,0,1); return x*x*(3-2*x)
def koor(f,a,b,g):                                         # satu nada koor: banyak "penyanyi" (derau pita sempit) dengan bentuk mulut "aa" ke "oo"
    e=jendela(a,b)*(1+.30*L.goyang(.5)); x=np.zeros(L.N); mulut=.5+.5*L.goyang(.10)
    for k in range(1,9):
        fk=f*k; aa=np.exp(-((fk-720)/260)**2)+.55*np.exp(-((fk-1150)/300)**2)+.35/k; oo=np.exp(-((fk-380)/170)**2)+.25*np.exp(-((fk-820)/200)**2)+.35/k
        ph=2*np.pi*round(fk*L.T)/L.T*t; x+=(L.pita(.9+.5*k)*np.exp(1j*ph)).real*(mulut*aa+(1-mulut)*oo)/k**.55
    return g*e*x
# akor terbuka yang berganti pelan (D - A - E, lalu B minor yang lapang, lalu kembali)
koorku=(koor(146.83,1,19,.85)+koor(220.0,3,21,.72)+koor(329.63,6,19,.40)+koor(440.0,9,18,.16)
       +koor(123.47,17,34,.80)+koor(185.0,19,35,.66)+koor(293.66,21,34,.44)+koor(369.99,24,33,.20)
       +koor(98.0,31,47,.62)+koor(196.0,32,47,.66)+koor(293.66,34,46.5,.38)+koor(392.0,36,45,.18))
dengung=(L.tetap(73.4,1.6)+.7*L.tetap(110,2.2)+.4*L.tetap(146.8,3))*(.55+.35*L.goyang(.08))*.42
denting=np.zeros(L.N); r=np.random.RandomState(3)
for s,f in((5.2,1174.7),(5.75,1760.),(14.3,1318.5),(23.1,1480.),(23.9,1108.7),(24.4,2217.5),(36.6,1174.7),(37.5,1568.),(43.2,1760.)):
    u=np.maximum(t-s,0); denting+=np.where(t>s,sum(g*np.sin(2*np.pi*f*m*u+r.rand()*6)*np.exp(-u*d) for m,g,d in((1,1,1.1),(2.01,.35,1.9),(2.76,.28,2.6),(5.4,.10,5.)))*(1-np.exp(-u*90)),0)*(.55+.45*r.rand())
kabut=L.saring(L.r.randn(L.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/900)/.7)**2))*np.clip(.3+.7*L.goyang(.12),0,2)*.55
n=lambda x:x/np.sqrt((x**2).mean())
kering=n(koorku)+.55*n(dengung)+.05*n(kabut)
o=L.saring(.16*kering+L.gema(kering,5.0,6)+.42*L.gema(n(denting),5.5,9)*.62,terang); o=tulis('galaksi',np.roll(o,-int(1.0*SR)))
S=Lagu(37.,57); kan=[]
for b in(1,2):
    x=(S.tetap(73.4,1.2)+.8*S.tetap(110,1.8)+.6*S.tetap(146.8,2.2)+.5*S.tetap(220,2.6)+.32*S.tetap(329.6,3)+.16*S.tetap(440,4))*np.clip(.62+.5*S.goyang(.09),.15,2)
    k=S.saring(S.r.randn(S.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/1100)/.7)**2))*np.clip(.3+.7*S.goyang(.14),0,2)
    kan.append(S.saring(.25*n(x)+S.gema(n(x)+.10*n(k),4.5,70+b),terang))
w=tulis('galaksi_ruang',np.stack(kan,1))
for nm,x in(('sumber',o),('ruang',w.mean(1))):
    y=np.fft.rfft(x); f=np.fft.rfftfreq(len(x),1/SR); y[f<180]=0; y=np.fft.irfft(y,len(x)); p=lambda z:[round(float(np.sqrt((z[i*SR:(i+3)*SR]**2).mean())),2) for i in range(0,len(z)//SR-2,3)]
    print(nm,'sambungan %.4f'%abs(x[0]-x[-1]),'\n semua',p(x),'\n >180Hz',p(y))
