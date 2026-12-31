# Suara aurora Tasogare: sungai cahaya yang bergemerisik kayak es yang sangat halus, sangat jauh. Hembusan udara dingin yang lewat pelan, kemerisik yang merambat
# naik ngikutin sinarnya, dan serpihan es yang berguguran sesekali. Suasana, bukan musik: nggak ada nada tetap. Seluruhnya sintesis, nyambung mulus waktu diulang.
#   aurora.ogg : MONO, dari arah auroranya        aurora_ruang.ogg : STEREO, udara dingin di sekeliling pemain
from pathlib import Path
_d=Path(__file__).resolve().parent; _s=_d/'suara_lubang_hitam.py'
exec((_s if _s.exists() else _d/'buat.py').read_text().split('# ---- sumbernya')[0])   # (alat-alat yang sama)
jauh=lambda f:(1-np.exp(-(f/150)**4))/(1+(f/1500)**2)/np.sqrt(1+(f/2600)**4)
n=lambda x:x/np.sqrt((x**2).mean())
lebar=lambda L,f0,okt:n(L.saring(L.r.randn(L.N),lambda f:np.exp(-(np.log2(np.maximum(f,1)/f0)/okt)**2)/np.sqrt(np.maximum(f,30)/f0)))
def gulung(L,mulai,naik,turun):                            # satu gelombang: datang pelan, reda panjang (melingkar)
    e=np.zeros(L.N)
    for s,a in mulai:
        u=(L.t-s+naik)%L.T; e+=a*np.where(u<naik,np.sin(np.pi/2*u/naik)**2,np.exp(-(np.maximum(u-naik,0)/turun)**1.4))
    return e
rata=lambda L,x,a,b,p,q:L.gema(L.gema(n(x),a,p),b,q)
L=Lagu(56.,307); r=np.random.RandomState(31)
gl=[(5.,.8),(14.,1.),(25.5,.6),(34.,1.05),(46.,.85)]
# hembusan: udara malam yang sangat dingin, luas dan lembut
E=gulung(L,gl,4.5,5.0); hembus=lebar(L,290,.60)*(.12+E)+.55*lebar(L,520,.55)*(.08+E**1.4)
# kemerisik: tiga lapis, makin tinggi makin telat, jadi rasanya merambat ke atas kayak sinarnya. Permukaannya berbutir, bukan desis rata
def butir(f0,okt,tl,B): g=np.clip(.12+L.goyang(B),0,None)**1.7; return lebar(L,f0,okt)*g*gulung(L,[(s+tl,a) for s,a in gl],3.0,2.8)**1.3
risik=n(butir(760,.42,.4,11.))+.80*n(butir(1200,.40,1.5,15.))+.55*n(butir(1850,.36,2.6,19.))
# serpihan es: gugur bergerombol, rapat lalu jarang
es=np.zeros(L.N); t0=1.5
while t0<L.T-1:
    m=r.randint(9,22); k=t0+np.cumsum(r.exponential(.045,m)*np.linspace(.7,3.2,m)); g=r.uniform(.4,1.)
    for j,q in enumerate(k):
        d=int(SR*r.uniform(.003,.010)); u=np.arange(d)/d; es[(int(q*SR)+np.arange(d))%L.N]+=g*r.uniform(.3,1.)*np.exp(-j/m*1.6)*r.randn(d)*np.sin(np.pi*np.minimum(u*5,.5))*np.exp(-u*4.5)
    t0+=r.uniform(3.2,6.8)
es=L.saring(es,lambda f:np.exp(-(np.log2(np.maximum(f,1)/1700)/.55)**2))
o=L.saring((1.0*L.gema(n(hembus),2.6,6)+.40*rata(L,risik,.9,2.8,9,10)+.36*L.gema(n(risik),.55,11)+.26*rata(L,es,.55,2.6,13,14)+.34*L.gema(n(es),.55,15))*(1+.12*L.goyang(.7)),jauh)
o=tulis('aurora',o)
S=Lagu(43.,331); kan=[]
for b in(1,2):
    e=gulung(S,[(7.+b*.9,.9),(20.5-b*.8,1.),(33.+b*.7,.8)],5.5,5.5); g=np.clip(.35+S.goyang(9.),0,None)
    x=lebar(S,310,.62)*(.20+e)+.42*lebar(S,900,.50)*g*e**1.6; kan.append(S.saring(S.gema(n(x),3.4,140+b),jauh))
w=tulis('aurora_ruang',np.stack(kan,1))
if __name__=='__main__':
    for nm,x in(('sumber',o),('ruang',w.mean(1))): print(nm,'sambungan %.4f'%abs(x[0]-x[-1]),[round(float(np.sqrt((x[i*SR:(i+3)*SR]**2).mean())),2) for i in range(0,len(x)//SR-2,3)])
