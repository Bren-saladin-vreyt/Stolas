# Suara nebula Tasogare: lautan gas yang bernapas. Ombak yang sangat besar dan sangat jauh, denyut lembut dari bintang mudanya, sulur debu yang bergesek,
# dan bara yang gemeretak halus. Suasana, bukan musik: nggak ada nada tetap. Seluruhnya sintesis, nyambung mulus waktu diulang.
#   nebula.ogg : MONO, dari arah nebulanya        nebula_ruang.ogg : STEREO, udara di sekeliling pemain
from pathlib import Path
_d=Path(__file__).resolve().parent; _s=_d/'suara_lubang_hitam.py'
exec((_s if _s.exists() else _d/'buat.py').read_text().split('# ---- sumbernya')[0])   # (alat-alat yang sama)
jauh=lambda f:(1-np.exp(-(f/110)**4))/(1+(f/900)**2)/np.sqrt(1+(f/2100)**4)
n=lambda x:x/np.sqrt((x**2).mean())
lebar=lambda L,f0,okt:n(L.saring(L.r.randn(L.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/f0)/okt)**2)/np.sqrt(np.maximum(f,30)/f0)))
def gulung(L,mulai,naik,turun):                            # satu ombak: datang pelan, pecah lembut, surut panjang (melingkar)
    e=np.zeros(L.N)
    for s,a in mulai:
        u=(L.t-s+naik)%L.T; e+=a*np.where(u<naik,(u/naik)**2.2,np.exp(-(u-naik)/turun))
    return e
L=Lagu(60.,211); r=np.random.RandomState(8)
# ombak: pas naik suaranya makin terbuka, pas surut tinggal dalamnya
om=[(6.,1.),(17.5,.72),(27.,.95),(40.5,1.05),(51.5,.68)]
E1=gulung(L,om,5.5,4.2); E2=gulung(L,[(s+.6,a) for s,a in om],3.8,2.4)
ombak=lebar(L,190,.55)*(.07+E1**1.3)+1.05*lebar(L,370,.60)*(.015+E2**1.5)+.70*lebar(L,760,.60)*E2**2.4
# denyut bintangnya: tekanan yang lewat, terasa lebih daripada terdengar
den=np.zeros(L.N); s=2.2
while s<L.T-4: 
    u=(L.t-s)%L.T; den+=r.uniform(.6,1.)*np.where(u<8,(1-np.exp(-u*5.))**2*np.exp(-u*1.05),0); s+=r.uniform(6.6,9.4)
denyut=lebar(L,128,.42)*den+.45*lebar(L,240,.40)*den
# sulur debu yang bergesek: serak pelan yang lewat dari jauh
gesek=lebar(L,560,.42)*np.clip(L.goyang(.085),0,1)**1.4*(1+.45*L.goyang(9.))
# bara: letikan kecil yang jarang, bergerombol
bara=np.zeros(L.N); w=np.clip(.15+L.goyang(.10),0,None)**1.7; c=np.cumsum(w); c/=c[-1]
for i in np.searchsorted(c,r.rand(420)):
    m=int(SR*r.uniform(.004,.022)); u=np.arange(m)/m; bara[(i+np.arange(m))%L.N]+=r.randn(m)*np.sin(np.pi*np.minimum(u*6,.5))*np.exp(-u*5)*r.rand()**2.4
rata=lambda x,a,b,p,q:L.gema(L.gema(n(x),a,p),b,q)
o=L.saring((1.0*L.gema(n(ombak),2.3,6)+.36*L.gema(n(denyut),2.6,9)+.26*rata(gesek,1.4,4.2,13,14)+.34*rata(bara,.7,3.4,17,18))*(1+.14*L.goyang(.6)),jauh)
o=tulis('nebula',o)
S=Lagu(47.,239); kan=[]
for b in(1,2):
    e=gulung(S,[(8.+b*.7,.9),(23.5-b*.6,1.),(37.+b*.5,.75)],6.5,5.5); x=lebar(S,185,.60)*(.12+e**1.3)+.62*lebar(S,390,.60)*e**1.8
    kan.append(S.saring(S.gema(n(x),3.2,120+b),jauh))
w=tulis('nebula_ruang',np.stack(kan,1))
if __name__=='__main__':
    for nm,x in(('sumber',o),('ruang',w.mean(1))): print(nm,'sambungan %.4f'%abs(x[0]-x[-1]),[round(float(np.sqrt((x[i*SR:(i+3)*SR]**2).mean())),2) for i in range(0,len(x)//SR-2,3)])
