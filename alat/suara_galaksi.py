# Suara galaksi Tasogare: misterius tapi nggak serem. Dengung berongga, siulan napas yang memanggil dan dijawab dari kejauhan, gelas yang bergesek pelan.
# Tangganya lydian (D, dengan G kres): menggantung, bikin penasaran, nggak pernah "pulang". Seluruhnya sintesis, nyambung mulus waktu diulang.
#   galaksi.ogg       : MONO, dari arah galaksinya        galaksi_ruang.ogg : STEREO, udara di sekeliling pemain
from pathlib import Path
_d=Path(__file__).resolve().parent; _s=_d/'suara_lubang_hitam.py'
exec((_s if _s.exists() else _d/'buat.py').read_text().split('# ---- sumbernya')[0])   # (alat-alat yang sama)
terang=lambda f:(1-np.exp(-(f/70)**4))/(1+(f/1700)**2)/np.sqrt(1+(f/3200)**4)
L=Lagu(52.,83); t=L.t; r=np.random.RandomState(12); n=lambda x:x/np.sqrt((x**2).mean())
def bukit(a,b,naik,turun): x=np.clip((t-a)/naik,0,1)*np.clip((b-t)/turun,0,1); return x*x*(3-2*x)
# 1. dengung berongga (cuma harmonik ganjil, kayak meniup botol raksasa), warnanya bergeser antara D dan E
def rongga(f,e): return e*sum((L.pita(.45+.25*k)*np.exp(2j*np.pi*round(f*k*L.T)/L.T*t)).real*g for k,g in((1,1),(3,.34),(5,.13),(7,.05)))
geser=.5-.5*np.cos(2*np.pi*t/L.T)
dengung=rongga(146.83,.55+.45*(1-geser))+.75*rongga(220.,.8+.2*L.goyang(.1))+.62*rongga(164.81,geser)+.40*rongga(246.94,geser**1.5)
# 2. siulan napas: satu suara memanggil, satu menjawab lebih pelan dari tempat lain. Nadanya naik sedikit di ujung, kayak bertanya
def siul(s,lama,f,g,naik=1.0):
    u=np.clip((t-s)/lama,0,1); masuk=1-.030*np.exp(-u*14); ujung=1+(naik-1)*np.clip((u-.62)/.38,0,1)**2
    vib=1+.006*np.sin(2*np.pi*4.6*t+s)*np.clip((u-.25)*3,0,1); ph=2*np.pi*np.cumsum(f*masuk*ujung*vib)/SR; e=np.sin(np.pi*u**.62)**1.4
    nada=np.sin(ph)+.16*np.sin(2*ph+.6)+.05*np.sin(3*ph); napas=(L.pita(26.)*np.exp(1j*ph)).real*.55
    return g*e*(nada*(.80+.20*L.goyang(1.2))+napas)
panggil=(siul(3.0,2.3,440.00,.75)+siul(4.9,2.0,554.37,.80)+siul(6.5,4.2,493.88,1.0,1.060)          # A, C#, B naik...
        +siul(21.0,2.2,415.30,.70)+siul(22.8,2.0,493.88,.80)+siul(24.3,4.6,659.26,.85,1.030)          # G#, B, E
        +siul(37.5,2.6,554.37,.75)+siul(39.6,4.8,415.30,.95,1.059))                                    # C#, G# naik ke A
jawab=(siul(12.2,2.0,329.63,.60)+siul(13.8,4.0,369.99,.70,1.0)+siul(30.4,2.2,277.18,.60)+siul(32.1,4.0,329.63,.68,1.059)+siul(45.6,4.2,369.99,.62))
# 3. gelas yang digesek: muncul dari nol, bening, menggantung
def gelas(s,lama,f,g): e=bukit(s,s+lama,lama*.55,lama*.45)**1.3; return g*e*((np.sin(2*np.pi*f*t+.5*L.goyang(.4))+.30*np.sin(2*np.pi*f*2.003*t))*(.72+.28*np.sin(2*np.pi*(.9+.3*r.rand())*t)))
kaca=gelas(8,9,1318.5,.55)+gelas(10.5,8,830.6,.7)+gelas(18,9,987.8,.6)+gelas(26.5,9,1108.7,.6)+gelas(28.5,8,1661.2,.32)+gelas(35,8,740.,.7)+gelas(42,8.5,1318.5,.5)+gelas(43.5,7,987.8,.55)
# 4. butir terbalik: bening yang membesar lalu lenyap tepat di puncaknya
balik=np.zeros(L.N)
for s,f in((2.8,1760.),(11.9,1318.5),(20.7,1480.),(29.9,1975.5),(37.2,1661.2),(45.2,1108.7)):
    u=s-t; m=(u>0)&(u<2.2); balik+=np.where(m,np.exp(-u*2.3)*(1-np.exp(-np.maximum(u,0)*70))*(np.sin(2*np.pi*f*u)+.4*np.sin(2*np.pi*f*2.76*u)),0)*.5
kabut=L.saring(L.r.randn(L.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/1250)/.55)**2))*np.clip(.25+.7*L.goyang(.10),0,2)
o=L.saring(.07*n(dengung)+.43*L.gema(n(dengung),3.8,6)+.12*n(panggil)+.80*L.gema(n(panggil),4.6,8)+.55*L.gema(n(jawab),6.2,14)+.34*L.gema(n(kaca),5.0,21)+.20*L.gema(n(balik),3.4,25)+.05*n(kabut),terang)
o=tulis('galaksi',o)
S=Lagu(41.,97); kan=[]
for b in(1,2):
    x=(S.tetap(146.83,.9)+.7*S.tetap(220,1.3)+.42*S.tetap(329.63,1.6)+.22*S.tetap(415.3,2.)+.13*S.tetap(739.99,2.5))*np.clip(.6+.55*S.goyang(.10),.12,2)
    k=S.saring(S.r.randn(S.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/1500)/.6)**2))*np.clip(.3+.8*S.goyang(.13),0,2)
    kan.append(S.saring(.2*n(x)+S.gema(n(x)+.13*n(k),4.5,120+b),terang))
w=tulis('galaksi_ruang',np.stack(kan,1))
if __name__=='__main__':
    for nm,x in(('sumber',o),('ruang',w.mean(1))): print(nm,'sambungan %.4f'%abs(x[0]-x[-1]),[round(float(np.sqrt((x[i*SR:(i+3)*SR]**2).mean())),2) for i in range(0,len(x)//SR-2,3)])
