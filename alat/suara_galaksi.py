# Suara galaksi Tasogare: suasana, bukan musik. Nggak ada satu pun nada tetap: semuanya terus bergeser pelan dan nggak ikut tangga nada mana pun.
# Angin berongga yang luas, debu bintang yang gemerisik, dan sesekali kicauan halus yang naik (terinspirasi gelombang plasma di luar angkasa).
# Seluruhnya sintesis, nyambung mulus waktu diulang.
#   galaksi.ogg : MONO, dari arah galaksinya        galaksi_ruang.ogg : STEREO, udara di sekeliling pemain
from pathlib import Path
_d=Path(__file__).resolve().parent; _s=_d/'suara_lubang_hitam.py'
exec((_s if _s.exists() else _d/'buat.py').read_text().split('# ---- sumbernya')[0])   # (alat-alat yang sama)
jauh=lambda f:(1-np.exp(-(f/95)**4))/(1+(f/820)**2)/np.sqrt(1+(f/2300)**4)      # yang tersisa setelah menempuh jarak yang sangat jauh
n=lambda x:x/np.sqrt((x**2).mean())
def fasa(L,f):                                             # fase dari frekuensi yang berubah, dipaskan supaya genap satu putaran
    ph=np.cumsum(f)/SR; return 2*np.pi*(ph-L.t/L.T*(ph[-1]-np.round(ph[-1])))
def angin(L,tengah,rentang,lebar,laju):                    # derau yang pusatnya mengembara: kayak angin lewat mulut gua yang sangat besar
    f=tengah*2**(rentang*L.goyang(laju)); return (L.pita(lebar)*np.exp(1j*fasa(L,f))).real
def pasang(L,lo,p=1.5): return lo+(1-lo)*np.clip(.5+.75*L.goyang(.075),0,1)**p      # surut dan pasang, acak
def debu(L,banyak,f0,f1,bibit,ombak):                      # butiran sangat pendek dengan tinggi acak: gemerisik, bukan denting
    r=np.random.RandomState(bibit); o=np.zeros(L.N); w=np.clip(ombak,0,None)**1.6; c=np.cumsum(w); c/=c[-1]
    for s in np.searchsorted(c,r.rand(banyak)):
        m=int(SR*(.012+.05*r.rand()**2)); u=np.arange(m)/m; f=np.exp(r.uniform(np.log(f0),np.log(f1))); g=np.sin(2*np.pi*f*(1+.12*(r.rand()-.5)*u)*u*m/SR+6.28*r.rand())*np.sin(np.pi*u)**2*np.exp(-u*2)*r.rand()**2.2
        i=(s+np.arange(m))%L.N; o[i]+=g
    return o
def kicau(L,kelompok,bibit):                               # sapuan naik yang lembut dan berdesis, bergerombol, tinggi dan panjangnya nggak pernah sama
    r=np.random.RandomState(bibit); o=np.zeros(L.N)
    for s0 in kelompok:
        s=s0
        for k in range(r.randint(3,7)):
            m=int(SR*r.uniform(.35,1.15)); u=np.arange(m)/m; f=r.uniform(380,760)*(1+r.uniform(.35,1.1)*u**1.7); ph=2*np.pi*np.cumsum(f)/SR; i=(int(s*SR)+np.arange(m))%L.N
            o[i]+=(L.pita(34.)[i]*np.exp(1j*ph)).real*np.sin(np.pi*u**.8)**2*r.uniform(.25,1.); s+=r.uniform(.25,1.3)
    return o
L=Lagu(56.,131); om=.35+.8*L.goyang(.11)
badan=1.0*n(angin(L,205,.42,17,.07))*pasang(L,.25)+.85*n(angin(L,330,.55,26,.09))*pasang(L,.10)+.55*n(angin(L,560,.60,48,.11))*pasang(L,.03,2)+.26*n(angin(L,980,.60,95,.13))*pasang(L,.0,2.2)
lewat=np.zeros(L.N)                                       # sesuatu yang luas lewat pelan
for s,d,p in((6.,9.,620),(24.,11.,500),(43.,9.,700)):
    u=np.clip((L.t-s)/d,0,1); lewat+=(L.pita(70)*np.exp(1j*2*np.pi*np.cumsum(230+p*np.sin(np.pi*u)**1.5)/SR)).real*np.sin(np.pi*u)**2
gemerisik=debu(L,5200,1300,5200,5,om)+.6*debu(L,1500,700,1600,9,om)
kic=kicau(L,(12.5,33.0,51.0),17)
# nggak ada yang sampai langsung ke telinga: semuanya cuma pantulan, lewat dua ruang berurutan, dan kuatnya goyah kayak suara yang kebawa udara
rata=lambda x,a,b,p,q:L.gema(L.gema(n(x),a,p),b,q)
o=L.saring((.95*L.gema(n(badan),5.2,6)+.60*rata(lewat,2.4,5.0,11,12)+.62*rata(gemerisik,1.6,4.6,15,16)+.55*rata(kic,2.2,5.6,19,20))*(1+.20*L.goyang(.7)+.12*L.goyang(2.)),jauh)
o=tulis('galaksi',o)
S=Lagu(43.,167); kan=[]
for b in(1,2):
    x=n(angin(S,170,.40,20,.08))*pasang(S,.35)+.55*n(angin(S,420,.60,60,.10))*pasang(S,.08); k=debu(S,2600,1600,5600,40+b,.4+.8*S.goyang(.12))
    kan.append(S.saring(S.gema(n(x),5.0,120+b)+.20*S.gema(n(k),4.4,140+b),jauh))
w=tulis('galaksi_ruang',np.stack(kan,1))
if __name__=='__main__':
    for nm,x in(('sumber',o),('ruang',w.mean(1))): print(nm,'sambungan %.4f'%abs(x[0]-x[-1]),[round(float(np.sqrt((x[i*SR:(i+4)*SR]**2).mean())),2) for i in range(0,len(x)//SR-3,4)])
