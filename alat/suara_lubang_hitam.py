# Suara lubang hitam Tasogare, versi jauh. Seluruhnya sintesis dari derau (bukan rekaman orang), dan tiap berkas nyambung mulus waktu diulang.
#   lubang_hitam.ogg : MONO, datang dari arah lubang hitamnya (raungan, gemuruh)
#   ruang.ogg        : STEREO, udara malam yang ikut bergetar di sekeliling pemain
import numpy as np, subprocess, sys
from scipy.io import wavfile
SR=44100; KELUAR=sys.argv[1] if len(sys.argv)>1 else '.'
class Lagu:
    def __init__(s,T,bibit): s.T=T; s.N=int(SR*T); s.t=np.arange(s.N)/SR; s.r=np.random.RandomState(bibit); s.f=np.fft.rfftfreq(s.N,1/SR); s.F=np.fft.fftfreq(s.N,1/SR)
    def goyang(s,B):                                       # gerak acak pelan -1..1, melingkar
        A=np.exp(-(s.f/B)**2)*(s.f>0); x=np.fft.irfft(A*np.exp(2j*np.pi*s.r.rand(len(s.f))),s.N); return x/np.abs(x).max()
    def pita(s,B):                                         # derau kompleks selebar B Hz: "napas" di sekitar satu nada
        x=np.fft.ifft(np.exp(-(s.F/B)**2)*(s.r.randn(s.N)+1j*s.r.randn(s.N))); return x/np.sqrt((np.abs(x)**2).mean())
    def saring(s,x,g): return np.fft.irfft(np.fft.rfft(x)*g(s.f),s.N)
    def tetap(s,f,B): return (s.pita(B)*np.exp(2j*np.pi*round(f*s.T)/s.T*s.t)).real
    def raung(s,mulai,lama,f0,puncak,f1,a,B=7):            # raungan: naik, menggantung, lalu runtuh; nadanya goyah kayak angin di ngarai
        u=np.clip((s.t-mulai)/lama,0,1); f=np.exp(np.interp(u,[0,.28,.55,1],np.log([f0,puncak,puncak*.93,f1]))); k=int(SR*.5)|1; w=np.hanning(k); f=np.convolve(np.pad(f,k//2,'edge'),w/w.sum(),'valid')
        f=f*(1+.022*s.goyang(1.6)+.010*s.goyang(5)); ph=2*np.pi*np.cumsum(f)/SR
        e=np.sin(np.pi*u**.8)**2*(1+.45*s.goyang(.9)); return a*e*sum(g*(s.pita(B*m)*np.exp(1j*m*ph)).real for m,g in((1,1),(1.49,.42),(2.02,.34),(2.97,.14)))
    def gema(s,x,lama,bibit):                              # ruang yang sangat luas: tanpa suara langsung, pantulan datang bertahap
        n=min(int(SR*lama*2.6),s.N); q=np.random.RandomState(bibit); tt=np.arange(n)/SR; ir=q.randn(n)*np.exp(-tt/lama*1.6)*(1-np.exp(-tt/.28))
        for d,g in((.21,60),(.47,45),(.83,32),(1.31,22)): ir[int(d*SR)]+=g*q.choice([-1,1])*.5
        y=np.fft.irfft(np.fft.rfft(x)*np.fft.rfft(np.pad(ir,(0,s.N-n))),s.N); return y/np.sqrt((y**2).mean())*np.sqrt((x**2).mean())
udara=lambda f:(1-np.exp(-(f/38)**4))/(1+(f/620)**2)/np.sqrt(1+(f/1400)**4)     # yang tersisa setelah menempuh jarak
def tulis(nama,o):
    o=o/np.abs(o).max(); o=np.tanh(o*1.25)/np.tanh(1.25)*.88; wavfile.write(nama+'.wav',SR,(o*32767).astype(np.int16)); subprocess.run(['ffmpeg','-v','error','-y','-i',nama+'.wav','-c:a','libvorbis','-q:a','5',f'{KELUAR}/{nama}.ogg'],check=True)
    return o
# ---- sumbernya
L=Lagu(40.,11); tarik=lambda a,b,p=2:np.where((L.t>a)&(L.t<b),np.clip((L.t-a)/(b-a),0,1)**p*(1-np.clip((L.t-b+.35)/.35,0,1)),0)
raungan=L.raung(1.0,9.5,150,232,118,1.0)+L.raung(4.0,8.,205,311,160,.42)+L.raung(15.,8.5,175,262,98,.85)+L.raung(24.5,11.,130,205,87,1.1)+L.raung(28.,8.,196,293,147,.50)
gemuruh=(L.tetap(52,9)+.9*L.tetap(78,14)+.7*L.tetap(121,24)+.42*L.tetap(186,38))*np.clip(.42+.75*L.goyang(.16),.10,2)*(1+.35*L.goyang(2.2))
guntur=sum(a*np.where(L.t>s,(1-np.exp(-(L.t-s)*3.))*np.exp(-np.maximum(L.t-s,0)*.62),0) for s,a in((13.2,1.),(23.6,.6),(36.4,.8)))*(L.tetap(64,22)+L.tetap(105,40)+.6*L.tetap(170,60))*(1+.6*L.goyang(5))
sedot=(tarik(8,13.2)+.8*tarik(18.5,23.6)+.9*tarik(31,36.4))*L.saring(L.r.randn(L.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/430)/.8)**2))*3.2
kering=1.15*raungan+.50*gemuruh+.62*guntur+.55*sedot
o=L.saring(.20*kering+L.gema(kering,4.2,5),udara); o=tulis('lubang_hitam',np.roll(o,-int(2.2*SR)))     # (mulai tepat sebelum raungan pertama)
# ---- ruangnya: lebih rendah, lebih lebar, panjangnya sengaja beda supaya gabungannya nggak pernah sama persis
S=Lagu(31.,23); kan=[]
for b in(1,2):
    x=(S.tetap(44,6)+S.tetap(66,10)+.7*S.tetap(99,16)+.45*S.tetap(148,24))*np.clip(.5+.6*S.goyang(.12),.12,2)+.55*S.saring(S.r.randn(S.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/300)/.9)**2))*13*np.clip(.25+.6*S.goyang(.18),0,2)
    kan.append(S.saring(.4*x+S.gema(x,3.5,30+b),lambda f:udara(f)))
w=tulis('ruang',np.stack(kan,1))
for n,x in(('sumber',o),('ruang',w.mean(1))):
    y=np.fft.rfft(x); f=np.fft.rfftfreq(len(x),1/SR); y[f<180]=0; y=np.fft.irfft(y,len(x)); p=lambda z:[round(float(np.sqrt((z[i*SR:(i+2)*SR]**2).mean())),2) for i in range(0,len(z)//SR-1,2)]
    print(n,'sambungan %.4f'%abs(x[0]-x[-1]),'\n semua',p(x),'\n >180Hz',p(y))
