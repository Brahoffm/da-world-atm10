import sys,math,vox
from vox import *
K=sys.argv[1] if len(sys.argv)>1 else 'belt'
vox.S={'forge':6,'being':16}.get(K,2)
mat('c1',(46,44,78),0,.10,.10); mat('c2',(66,56,112),0,.10,.10); mat('c3',(36,66,92),0,.10,.10); mat('c4',(96,78,150),0,.08,.08); mat('bone',(206,198,226),0,.06,.06); mat('in',(34,28,52),0,.12,.15)
mat('vein',(60,255,214),1.1,.1,0); mat('mag',(255,80,214),1.1,.1,0); mat('hole',(6,3,12),0,0,0); mat('disk',(255,150,70),1.0,.15,0); mat('disk2',(255,226,170),1.1,.1,0); mat('end',(222,224,164),0,.10,.02); mat('obs',(24,18,36),0,.2,.05); mat('dim',(30,120,120),.35,.15,0)
mat('bot',(226,222,240),0,.03,0); mat('botd',(44,42,70),0,.05,0); mat('eye',(90,255,226),1.2,0,0); mat('pupil',(8,30,40),0,0,0); mat('edge',(200,160,255),1.0,.05,0); mat('grip',(92,60,40),0,.1,0); mat('skn',(206,160,120)); mat('shirt',(40,170,175)); mat('pants',(60,64,150)); mat('hair',(70,46,30))
mat('void',(5,2,10),0,0,0); mat('rim',(190,90,255),1.15,.15,0); mat('rim2',(255,170,250),1.2,.1,0); mat('fleck',(150,110,255),.9,0,0)
mat('b1',(30,24,58),0,.12,0); mat('b2',(50,38,92),0,.12,0); mat('b3',(24,54,78),0,.12,0); mat('st',(200,220,255),1.1,0,0); mat('robe',(74,40,112),0,.10,0); mat('robed',(44,24,74),0,.10,0)
C=('c1','c2','c3','c1','c2','c4')
rnd=np.random.RandomState(11)
def fib(n):
    i=np.arange(n)+.5; ph=np.arccos(1-2*i/n); th=math.pi*(1+5**.5)*i; return np.stack([np.cos(th)*np.sin(ph),np.cos(ph),np.sin(th)*np.sin(ph)],1)
def orb(v,c,R,n,open_,a0,a1,far):
    """shell of loose plates; those near the opening are gone, the next ones have drifted off"""
    c=np.array(c,float); F=fib(n); o=np.array(open_,float); o/=np.linalg.norm(o); size=R*math.sqrt(4*math.pi/n)
    for i,f in enumerate(F):
        a=math.degrees(math.acos(np.clip(f@o,-1,1))); 
        if a<a0: continue
        off=f*(far*(1-(a-a0)/(a1-a0))*rnd.uniform(.5,1.2)+.3) if a<a1 else f*(rnd.rand()<.25)*.6
        k=np.argsort(((F-f)**2).sum(1))[1:9]; m=hue(f,a); q=c+off+f*R
        def cell(X,Y,Z):
            P=np.stack([X,Y,Z],-1)-c-off; d=np.linalg.norm(P,axis=-1); u=P/np.maximum(d,1e-6)[...,None]; g=u@f
            return d,(g[...,None]-u@F[k].T).min(-1)*R
        v.where(q-size,q+size,lambda X,Y,Z:(lambda d,g:(g>.22)&(d>R-1)&(d<R+np.minimum(1.9,1.25*np.sqrt(np.maximum(g-.1,0)))))(*cell(X,Y,Z)),m)    # each plate is a dome
        if i%4==1: v.where(q-size,q+size,lambda X,Y,Z:(lambda d,g:(g>.9)&(g<1.45)&(d>R+.6)&(d<R+1.9))(*cell(X,Y,Z)),'bone')
        if a>=a1: v.where(q-size,q+size,lambda X,Y,Z:(lambda d,g:(g<=.22)&(g>-.3)&(d<R+.1)&(d>R-1))(*cell(X,Y,Z)),'vein' if i%3 else 'in')
        if i%5==0: v.where(q-size,q+size,lambda X,Y,Z:(lambda d,g:(g>2.1)&(d<R+2.4)&(d>R))(*cell(X,Y,Z)),'mag')
def hue(f,a):
    """colours that flow over the hull instead of changing from plate to plate: teal round the opening, violet on top, dark below"""
    w=.5*math.sin(f[0]*4+f[2]*3)+.35*math.sin(f[1]*6-f[0]*3+1); return 'c3' if a<66+14*w else 'c4' if f[1]+.35*w>.6 else 'c2' if f[1]+.5*w>-.05 else 'c1' if f[1]+.4*w>-.72 else 'c3'
def horn(v,pts,r0,r1,seg=9,spine=None,cut=None):
    """a curved horn of overlapping armour rings with light in the joints"""
    P=np.array(pts,float); t=np.linspace(0,1,220); n=len(P)-1
    B=sum(math.comb(n,i)*(1-t)[:,None]**(n-i)*t[:,None]**i*P[i] for i in range(n+1)); L=np.r_[0,np.cumsum(np.linalg.norm(np.diff(B,axis=0),axis=1))]
    T=np.gradient(B,axis=0); T/=np.linalg.norm(T,axis=1)[:,None]
    s=0
    while s<L[-1]:
        c=np.array([np.interp(s,L,B[:,j]) for j in range(3)]); d=np.array([np.interp(s,L,T[:,j]) for j in range(3)]); u=s/L[-1]; r=r0+(r1-r0)*u**.8; q=(s%seg)/seg; off=0
        if cut and cut[0]<u<cut[1]: s+=.5; continue
        if cut and u>=cut[1]: off=cut[2]
        c=c+off; big=r0>2; rr=r*(1.0+.14*math.sin(min(1,q/.3)*math.pi/2)-.36*q**1.6); m='vein' if q>.92 else 'bone' if q<.07 else ('c1','c2','c2','c4')[min(3,int(u*3.2+.5*(int(s//seg)%2)))] if int(s//seg)%4!=2 else 'c3'; rr=rr*.78 if q>.92 else rr
        def disc(X,Y,Z):
            a=(X-c[0])*d[0]+(Y-c[1])*d[1]+(Z-c[2])*d[2]; return (np.abs(a)<.5)&((X-c[0])**2+(Y-c[1])**2+(Z-c[2])**2-a*a<rr*rr)
        v.where(c-rr-1,c+rr+1,disc,m)
        if big and .16<q<.84 and rr>1.4:      # a ridge down the back, and a line of light down each side
            up=np.array(spine if spine is not None else (0,1,0),float); up-=d*(up@d); up/=np.linalg.norm(up); sd=np.cross(up,d)
            v.ball(c+up*rr*.98,max(.55,rr*.2),'bone' if q<.3 else m)
            if .3<q<.72:
                for z in(-1,1): v.ball(c+sd*z*(rr-.1),.5,'vein')
        if spine is not None and q<.05 and r>1.2: v.line(c+np.array(spine)*r*.8,c+np.array(spine)*r*2.0+d*r*1.5,max(.3,r*.16),'bone')
        s+=.5
OPEN=(.12,.10,1)      # where the way in looks to
def gyro(v,c,R,w,tilt,gaps,m,glow):
    c=np.array(c,float); n=np.array((math.sin(tilt[0]),math.cos(tilt[0])*math.cos(tilt[1]),math.sin(tilt[1]))); n/=np.linalg.norm(n); a=np.cross(n,(0,0,1)); a/=np.linalg.norm(a); b=np.cross(n,a)
    def f(X,Y,Z,lo,hi,hh,g=False):
        P=np.stack([X,Y,Z],-1)-c; h=P@n; x=P@a; y=P@b; d=np.hypot(x,y); an=(np.degrees(np.arctan2(y,x))+360)%360
        o=np.array(OPEN,float); o/=np.linalg.norm(o); l=np.sqrt(X*X+Y*Y+Z*Z); near=(X*o[0]+Y*o[1]+Z*o[2]>.7*l)&(Z>4); s=np.where(near,np.clip((np.hypot(X-o[0]*24,Y-o[1]*24)-17)/9,0,1)**.6,1)      # runs to a point where it nears the way in
        k=(np.abs(h)<hh*s)&(np.abs(d-(lo+hi)/2)<(hi-lo)/2*s)
        for g0,g1 in gaps: k&=~((an>g0)&(an<g1))
        return k&((an%15<2.2) if g else (an%15>.8))
    v.where(c-R-3,c+R+3,lambda X,Y,Z:f(X,Y,Z,R-w,R+w,1.3),m); v.where(c-R-3,c+R+3,lambda X,Y,Z:f(X,Y,Z,R-w-.5,R+w+.5,.45),'bone'); v.where(c-R-3,c+R+3,lambda X,Y,Z:f(X,Y,Z,R-w-.4,R+w+.7,1.6,True),glow)
def hole(v,c,R,k=.22,w=2.4):
    x,y,z=c; v.ball(c,R,'hole')
    def disk(X,Y,Z): d=np.sqrt((X-x)**2+(Z-z)**2); return (np.abs(Y-y-(X-x)*k)<(.3 if vox.S==2 else .16))&(d>R+.35)&(d<R+w)
    b=R+w+1; v.where((x-b,y-3,z-b),(x+b,y+3,z+b),disk,'disk'); v.where((x-b,y-3,z-b),(x+b,y+3,z+b),lambda X,Y,Z:disk(X,Y,Z)&((X-x)**2+(Z-z)**2<(R+w*.45)**2),'disk2')
def person(v,x,y,z):
    v.box(x-.25,y,z-.12,x,y+.75,z+.13,'pants'); v.box(x,y,z-.12,x+.25,y+.75,z+.13,'pants'); v.box(x-.25,y+.75,z-.12,x+.25,y+1.5,z+.13,'shirt'); v.box(x-.5,y+.75,z-.12,x-.25,y+1.5,z+.13,'skn'); v.box(x+.25,y+.75,z-.12,x+.5,y+1.5,z+.13,'skn'); v.box(x-.25,y+1.5,z-.25,x+.25,y+2,z+.25,'skn'); v.box(x-.25,y+1.75,z-.25,x+.25,y+2,z+.25,'hair')
def ship(kind):
    v=Vox((-74,-48,-44),(74,50,44)); R=17; O=(.12,.10,1)
    # inside: floor, ribs, forge
    v.cyl((0,-9,0),14.5,1,'in'); v.cyl((0,-8,0),14.2,.5,'c1'); v.cyl((0,-7.9,0),9.6,.5,'vein',1,9); v.cyl((0,-8,0),6,1.2,'c3'); v.cyl((0,-7,0),4.4,.7,'bone')
    v.ball((0,0,0),R-1,None) if 0 else None
    hole(v,(0,0,0),3.4,.2,3.2)
    for k in range(5):
        a=math.radians(-90+36+k*72); x,z=math.cos(a),math.sin(a); horn(v,[(x*8,-8,z*8),(x*12,-2,z*12),(x*9,7,z*9),(x*4.2,8,z*4.2)],1.1,.35,3)
        v.ball((x*4,8,z*4),.8,'mag')
    orb(v,(0,0,0),R,96,O,44,74,7)
    # two great horns that sweep round, a crown and a long keel
    horn(v,[(-13,2,-6),(-44,16,-20),(-74,2,6),(-52,-6,38)],7.6,.7,9,(-.35,.9,-.25))
    horn(v,[(13,2,-6),(44,16,-20),(74,2,6),(52,-6,38)],7.6,.7,9,(.35,.9,-.25),(.52,.60,np.array((7,5,3.))))
    horn(v,[(-12,-6,-8),(-34,-16,-26),(-50,-26,-8),(-40,-30,16)],4.6,.6,7,(-.4,-.8,-.2)); horn(v,[(12,-6,-8),(34,-16,-26),(50,-26,-8),(40,-30,16)],4.6,.6,7,(.4,-.8,-.2))
    horn(v,[(0,14,-7),(0,30,-16),(0,44,-6),(0,46,8)],5,.6,7,(0,.3,-1)); horn(v,[(0,-14,-3),(0,-26,-10),(0,-38,-4),(0,-46,6)],5.2,.5,7,(0,-.1,-1))
    for s in(-1,1): horn(v,[(s*8,13,-7),(s*20,26,-20),(s*25,36,-10),(s*20,40,2)],3.2,.5,6,(s*.4,.5,-.7))
    # fangs round the opening, and tendrils that trail from the hull and the keel
    o=np.array(O,float); o/=np.linalg.norm(o); a=np.cross(o,(0,1,0)); a/=np.linalg.norm(a); b=np.cross(a,o)
    gyro(v,(0,0,0),26,1.6,(.30,.20),((62,100),(205,214),(300,318)),'c4','vein'); gyro(v,(0,0,0),31.5,1.0,(-.55,-.12),((20,34),(80,130),(240,252)),'c3','mag')
    v.where((-34,-34,4),(34,34,40),lambda X,Y,Z:(lambda n,h:(n>20.5)&(h>.78*n)&(n<36))(np.sqrt(X*X+Y*Y+Z*Z),X*o[0]+Y*o[1]+Z*o[2])&(np.hypot(X-o[0]*24,Y-o[1]*24)<17),None)    # nothing hangs before the way in
    for k in range(14):
        t=(k+.5)*math.tau/14; e=a*math.cos(t)+b*math.sin(t); q=math.radians(55); p=(o*math.cos(q)+e*math.sin(q))*(R+.2); L=7.5 if k%2 else 11
        for j in range(60): z=j/59; v.ball(p+o*L*(z-.25*z*z)+e*L*(.55*z-.75*z*z),1.5*(1-z)**.75+.26,'mag' if z>.95 else 'bone' if z>.22 else 'c4' if z<.16 else 'vein')
    rt=np.random.RandomState(21)
    for k in range(16):
        t=k*2.4; p=np.array((math.cos(t)*(4+k*.62),-14.5+.028*(4+k*.62)**2,-2+math.sin(t)*(3+k*.45))); L=rt.uniform(9,21); w=rt.uniform(0,6)
        for j in range(int(L*3)): z=j/(L*3); q=p+np.array((math.sin(w+z*5)*2.2*z+p[0]*.25*z,-L*z,math.cos(w+z*4)*1.8*z)); v.ball(q,.62-.3*z,'vein' if j%11==10 else 'c4' if k%2 else 'c2')
        v.ball(q,.8,'mag' if k%2 else 'vein')
    person(v,-4.5,-7.5,9.5); being(v,5.2,-7.5,9.3)
    def edge(X,Y):
        a=np.arctan2(Y/.80,X); d=np.hypot(X,Y/.80); return d/(50*(1+.10*np.sin(a*3+1)+.09*np.sin(a*7)+.10*np.abs(np.sin(a*5.5+.6))**3+.05*np.sin(a*17)))
    zr=-13
    v.where((-70,-48,-44),(70,50,zr-1.5),lambda X,Y,Z:np.ones_like(X,bool),None)
    v.where((-72,-48,zr-1.5),(72,50,zr-.5),lambda X,Y,Z:edge(X,Y)<.93,'void')
    v.where((-72,-48,zr-1),(72,50,zr-.5),lambda X,Y,Z:(edge(X,Y)<.93)&(hsh(np.floor(X*2).astype(np.int64)+500,np.floor(Y*2).astype(np.int64)+500)>.992),'fleck')
    def sw(X,Y): return (np.sin(np.arctan2(Y/.8,X)*3+edge(X,Y)*11)>.93)&(edge(X,Y)>.42)&(edge(X,Y)<.95)
    v.where((-72,-48,zr-1),(72,50,zr-.5),lambda X,Y,Z:sw(X,Y),'c4')
    v.where((-72,-48,zr-1.5),(72,50,zr+.5),lambda X,Y,Z:(edge(X,Y)>.93)&(edge(X,Y)<.985),'rim'); v.where((-72,-48,zr-1),(72,50,zr+1),lambda X,Y,Z:(edge(X,Y)>.95)&(edge(X,Y)<.968),'rim2')
    rr=np.random.RandomState(9)
    for k in range(15):
        a=k*.419+rr.uniform(-.12,.12); p=np.array((math.cos(a)*49,math.sin(a)*39,zr)); 
        for j in range(3): q=p+np.array((math.cos(a+rr.uniform(-.7,.7))*rr.uniform(4,8),math.sin(a+rr.uniform(-.7,.7))*rr.uniform(3,7),0)); v.line(p,q,.5-.12*j,'rim'); p=q
    r=np.random.RandomState(5)
    if True:
        for _ in range(60):
            c=r.uniform((-72,-46,-42),(72,48,26)); q=r.uniform(.8,3.6)
            if math.hypot(c[0],c[1]*1.1)<40 or abs(c[0])<30 and c[1]>24: continue
            v.where(c-q*1.3,c+q*1.3,lambda X,Y,Z:np.sqrt((X-c[0])**2+((Y-c[1])*1.3)**2+(Z-c[2])**2)<q*(1+.2*np.sin(X*1.7+Y)*np.cos(Z*1.5)),(('crust','crustd','crustt') if kind=='belt' else ('end',)*3)[r.randint(3)])
            if r.rand()<.4 and kind=='belt': v.ball(c+(q*.6,q*.3,q*.5),q*.4,'ore')
    for _ in range(70):
        a=r.uniform(0,6.28); c=np.array((math.cos(a)*r.uniform(8,20),math.sin(a)*r.uniform(8,20),r.uniform(17,30))); q=r.uniform(.25,.8); v.box(*c,*(c+q),C[r.randint(6)] if r.rand()>.12 else 'vein')
    return v
def sky_belt(d,cam):
    q=np.floor(d*(300 if K!='forge' else 260)).astype(np.int64); h=hsh(q[:,0]+999,q[:,1]+999,q[:,2]+999)
    n=np.clip(.5+.5*np.sin(d[:,0]*5+3*d[:,1])*np.cos(d[:,1]*6-d[:,0]*2),0,1)[:,None]; b=np.exp(-((d[:,1]+.12+.35*d[:,0])/.25)**2)[:,None]
    return np.array((.025,.02,.06))+b*(n*np.array((.34,.10,.40))+(1-n)*np.array((.05,.13,.34)))+((h>.9968)*(h-.9968)/.0032)[:,None]*np.array((1,.95,1.))
def sky_end(d,cam):
    q=np.floor(d*90).astype(np.int64); h=hsh(q[:,0]+999,q[:,1]+999,q[:,2]+999)[:,None]; return np.array((.085,.06,.115))+h*.05*np.array((1,.8,1.2))
def being(v,x,y,z,big=False):
    """one of the ship's people: crescent head, four arms, a captured star in the chest, no feet"""
    e=1/vox.S; B=lambda X,Y,Z:np.where(hsh(np.floor(X*vox.S).astype(np.int64)+900,np.floor(Y*vox.S).astype(np.int64)+900,np.floor(Z*vox.S).astype(np.int64)+900)>.975,1,0)
    def body(p,q,r0,r1,m='b1'):
        p=np.array(p,float)+(x,y,z); q=np.array(q,float)+(x,y,z); d=q-p; L=d@d
        def f(X,Y,Z): t=np.clip(((X-p[0])*d[0]+(Y-p[1])*d[1]+(Z-p[2])*d[2])/L,0,1); return (X-p[0]-t*d[0])**2+(Y-p[1]-t*d[1])**2+(Z-p[2]-t*d[2])**2<=(r0+(r1-r0)*t)**2
        lo,hi=np.minimum(p,q)-max(r0,r1),np.maximum(p,q)+max(r0,r1); v.where(lo,hi,f,m); v.where(lo,hi,lambda X,Y,Z:f(X,Y,Z)&(B(X,Y,Z)>0),'st')
    body((0,1.5,0),(0,2.35,0),.26,.52); body((0,2.35,0),(0,2.75,0),.52,.2); body((0,2.7,0),(0,3.05,.05),.13,.13,'b2')
    # long robe in strips that end in loose shards
    for k in range(9):
        a=math.radians(k*40+10); u,w=math.cos(a),math.sin(a); body((u*.28,1.75,w*.24),(u*.62,.55+.18*(k%3),w*.52),.15,.13,'robe' if k%2 else 'robed'); body((u*.62,.55+.18*(k%3),w*.52),(u*.66,.35+.18*(k%3),w*.56),.13,.03,'c4')
        for j in range(2): 
            c=(x+u*(.6-.17*j),y+.22-.2*j+.12*(k%3),z+w*(.5-.14*j)); h=.09-.02*j; v.box(c[0]-h,c[1]-h,c[2]-h,c[0]+h,c[1]+h,c[2]+h,'vein' if (k+j)%4==0 else 'c4')
    body((0,1.6,0),(0,.75,0),.24,.08,'b2')
    # the star in the chest
    v.ball((x,y+2.2,z+.4),.27,'void'); v.where((x-.7,y+1.7,z-.1),(x+.7,y+2.8,z+1),lambda X,Y,Z:(np.abs(Y-y-2.2-(X-x)*.35)<.05)&(np.hypot(X-x,Z-z-.4)>.3)&(np.hypot(X-x,Z-z-.4)<.5),'disk2')
    for s in(-1,1):
        v.line((x+s*.12,y+2.68,z+.28),(x+s*.5,y+2.45,z+.35),.05,'bone'); v.line((x+s*.5,y+2.45,z+.35),(x+s*.34,y+1.8,z+.36),.05,'bone')
        # shoulders of bone
        for j in range(3): v.line((x+s*(.4+.12*j),y+2.62-.1*j,z-.05),(x+s*(.85+.16*j),y+3.05-.24*j,z-.22),.075,'bone')
    # arms: the upper pair raised over their work, the lower pair folded
    for s,el,ha in((-1,(-1.05,2.0,.45),(-1.25,2.75,.95)),(1,(1.1,2.15,.4),(1.35,3.0,.85)),(-1,(-.75,1.55,.4),(-.25,1.45,.85)),(1,(.75,1.55,.4),(.25,1.4,.85))):
        up=abs(ha[0])>1; body((s*.42,2.5 if up else 2.15,0),el,.12,.09); body(el,ha,.09,.07); v.line((x+el[0],y+el[1]-.08,z+el[2]),(x+el[0]+s*.12,y+el[1]-.02,z+el[2]-.22),.05,'bone')
        c=.5*(np.array(el)+ha); v.ball(c+(x,y,z),.115,'vein')
        for f in(-1,0,1): v.line((x+ha[0],y+ha[1],z+ha[2]),(x+ha[0]+f*.1,y+ha[1]+(.27 if up else -.03),z+ha[2]+(.05 if up else .24)),.035 if big else .05,'b2')
        if up: v.where((x+ha[0]-.3,y+ha[1]+.3,z+ha[2]-.3),(x+ha[0]+.3,y+ha[1]+.9,z+ha[2]+.3),lambda X,Y,Z:np.abs(X-x-ha[0])+np.abs(Y-y-ha[1]-.58)*.7+np.abs(Z-z-ha[2])<.17,'vein' if s<0 else 'mag')
    # head: a long smooth mask under a broken crescent
    v.where((x-.5,y+2.9,z-.4),(x+.5,y+4,z+.6),lambda X,Y,Z:((X-x)/(.30-.16*np.clip((y+3.4-Y)/.5,0,1)))**2+((Y-y-3.42)/.47)**2+((Z-z-.08)/.32)**2<1,'bone')
    v.where((x-.5,y+2.9,z+.1),(x+.5,y+4,z+.6),lambda X,Y,Z:(((X-x)/.2)**2+((Y-y-3.42)/.33)**2<1)&(((X-x)/.30)**2+((Y-y-3.42)/.47)**2+((Z-z-.08)/.32)**2>.62)&(((X-x)/.30)**2+((Y-y-3.42)/.47)**2+((Z-z-.08)/.32)**2<1.02)&(Z>z+.2),'void')
    for ex,ey in((-.1,3.5),(.1,3.5),(0,3.68)): v.box(x+ex-.045,y+ey-.04,z+.3,x+ex+.05,y+ey+.05,z+.47,'eye' if ey<3.6 else 'mag')
    def moon(X,Y,Z): d=np.hypot(X-x,Y-y-3.55); i=np.hypot(X-x,Y-y-3.80); return (d<1.0)&(i>.82)&(np.abs(Z-z+.12)<.09)&(np.hypot(X-x,Y-y-3.4)>.2)
    v.where((x-1.1,y+2.4,z-.4),(x+1.1,y+4.7,z+.2),moon,'c4'); v.where((x-1.1,y+2.4,z-.4),(x+1.1,y+4.7,z+.2),lambda X,Y,Z:moon(X,Y,Z)&(np.hypot(X-x,Y-y-3.80)<.88),'vein')
    for k in range(5):
        a=math.radians(90+(k-2)*24); c=(x+math.cos(a)*1.02,y+3.62+math.sin(a)*1.02,z-.12); h=.07+.03*(k==2); v.box(c[0]-h,c[1]-h*1.6,c[2]-h,c[0]+h,c[1]+h*1.6,c[2]+h,'mag' if k==2 else 'bone')
def portrait():
    v=Vox((-3.2,-.8,-2),(3.2,5.2,3)); v.where((-3.2,-.8,-2),(3.2,-.4,3),lambda X,Y,Z:np.hypot(X,Z)<1.9,'c1'); v.where((-3.2,-.8,-2),(3.2,-.35,3),lambda X,Y,Z:np.abs(np.hypot(X,Z)-1.6)<.05,'vein'); being(v,0,.1,0,True); person(v,2.35,-.6,.3); v.box(1.8,-.8,-.2,2.9,-.6,.8,'c1'); return v
def room():
    v=Vox((-17,-2,-14),(17,17,11)); R=16
    v.where((-17,-2,-14),(17,0,11),lambda X,Y,Z:(X/16.5)**2+(Z/(13.5))**2<1,'in')
    def fl(X,Y,Z): d=np.hypot(X,Z); a=np.degrees(np.arctan2(Z,X))%30; return ((np.abs(d-7.2)<.14)|(np.abs(d-11.5)<.14)|((np.abs(a-15)<60/np.maximum(d,1)*.16)&(d>7.2)&(d<11.5)))&((X/16.5)**2+(Z/13.5)**2<1)
    v.where((-17,-.25,-14),(17,0,11),fl,'dim')
    # living wall of plates, with gaps to the stars
    F=fib(150)
    def wall(X,Y,Z):
        P=np.stack([X/1.02,Y-2,Z/.84],-1); d=np.linalg.norm(P,axis=-1); u=P/np.maximum(d,1e-6)[...,None]; s=u.astype(np.float32)@F.T.astype(np.float32); i=s.argmax(-1); s.partition(148,axis=-1); p=s; return d,i,(p[...,-1]-p[...,-2])*R
    X,Y,Zz=np.meshgrid(*[(np.arange(v.n[i])+.5)/vox.S+v.lo[i] for i in range(3)],indexing='ij'); k=(Zz<2.5)&(Y>0); d,i,g=wall(X[k],Y[k],Zz[k])
    m=np.array([M[C[rnd.randint(6)]] for _ in F],np.uint8); gone=np.array([(f[2]<-.3 and -.05<f[1]<.55 and (j%3==0)) for j,f in enumerate(F)])
    out=np.zeros(d.shape,np.uint8); w=(d<R)&(d>R-1.2)&~gone[i]; out[w&(g>.12)]=m[i][w&(g>.12)]; q=w&(g<=.10)&(d>R-.9); out[q]=np.where(i[q]%4==0,M['vein'],M['dim']); t=(d<=R-1.2)&(d>R-1.7)&(g>1.0)&~gone[i]; out[t]=m[i][t]
    kk=v.g[k]; kk[out>0]=out[out>0]; v.g[k]=kk
    for a in(-150,-115,-65,-30): x,z=math.cos(math.radians(a)),math.sin(math.radians(a)); horn(v,[(x*14.5,0,z*12),(x*15,8,z*12.5),(x*10,14,z*8.5),(x*5,15.5,z*4)],.95,.35,2.6)
    v.cyl((0,0,0),5.6,.5,'c1'); v.cyl((0,.5,0),4.7,.35,'bone'); v.cyl((0,.85,0),4.2,.25,'c3'); v.cyl((0,1.1,0),3.2,.12,'vein',1,2.9); v.cyl((0,1.1,0),1.2,.25,'mag')
    hole(v,(0,4.6,0),1.7,.24,2.1)
    for n in range(4):
        a=math.radians(45+n*90); x,z=math.cos(a),math.sin(a); horn(v,[(x*4.9,.5,z*4.9),(x*7.2,4,z*7.2),(x*5.6,9.2,z*5.6),(x*2.6,9.4,z*2.6)],.62,.2,1.6,(x,.3,z)); v.ball((x*2.4,9.4,z*2.4),.34,'mag')
    v.box(-.35,6.9,-.12,.35,10.8,.13,'edge'); v.box(-.12,6.6,-.12,.13,10.8,.13,'hole'); v.box(-.12,6.3,-.12,.13,6.8,.13,'edge'); v.box(-1.1,10.8,-.2,1.1,11.15,.2,'trim' if 'trim' in M else 'bone'); v.box(-.15,11.15,-.15,.15,12.2,.15,'grip'); v.ball((0,12.4,0),.3,'mag')
    # pods that hold singularities
    for n,m in enumerate(('red','green','cyan','yellow','violet')):
        a=math.radians(-62+n*15.5); x,z=math.cos(a)*11.6,math.sin(a)*9.4; y=2.6+.5*(n%2); horn(v,[(x,0,z),(x*1.03,1,z*1.03),(x,y-.9,z)],.5,.28,1.2); v.where((x-1,y-1,z-1),(x+1,y,z+1),lambda X,Y,Z:(lambda d:(d<.95)&(d>.72)&(Y<y-.35))(np.sqrt((X-x)**2+(Y-y)**2+(Z-z)**2)),'bone')
        v.ball((x,y+.2,z),.4,'hole'); v.where((x-1.2,y-.8,z-1.2),(x+1.2,y+1.2,z+1.2),lambda X,Y,Z:(np.abs(Y-y-.2-(X-x)*.35)<.13)&((X-x)**2+(Z-z)**2>.25)&((X-x)**2+(Z-z)**2<.8),m)
    being(v,-6.6,.5,6.2); person(v,6.2,0,6.0)
    return v
if __name__=='__main__':
    W,H,ss=(int(a) for a in sys.argv[2:5]); out=f'../alien_{K}.png'
    li=[((0,1,8),(1.8,.9,.45),9),((-7,-3,8),(.3,1.0,.9),7),((8,8,14),(.8,.3,.9),8),((-30,4,14),(.15,.5,.55),16),((34,2,14),(.5,.2,.5),16)]
    if K=='forge': v=room(); cfg=dict(view=((0,5.9,0),7,10,29,42),sky=sky_belt,sun=(-.35,.8,.7),suncol=(.52,.48,.58),amb=(.46,.42,.58),lights=[((0,5,4.5),(1.6,.8,.4),4),((-7,4,7),(.3,.9,.9),3.5),((0,10,3),(.9,.5,1.2),4),((9,5,-3),(.6,.4,.9),5)]); lab=[(('L',190),(-6.6,4.3,6.2),'Your guide'),(('R',130),(.4,9.6,.2),'Your weapon'),(('R',H-210),(9.6,3.4,-4.5),'Singularities'),(('L',H-96),(-4.2,.6,3.2),'The Rift Forge')]; t='Inside: the Rift Forge',''
    elif K=='being': v=portrait(); cfg=dict(view=((.25,2.55,0),14,5,10.8,34),sky=sky_belt,sun=(-.5,.6,.75),suncol=(.8,.72,.85),amb=(.52,.46,.64),lights=[((0,2.2,1.6),(1.1,.6,.3),1),((-1.6,3.4,1.6),(.2,.8,.7),1.2),((1.6,3.6,1.6),(.8,.3,.8),1.2)]); lab=[]; t='Your guide','The last of the people who built the ship'
    elif K=='belt': v=ship(K); cfg=dict(view=((0,4,0),19,11,200,32),sky=sky_belt,sun=(-.45,.65,.7),suncol=(.85,.78,.9),amb=(.44,.40,.56),lights=li); lab=[(('R',150),(1,3,3),'The Rift Forge'),(('L',H-130),(-4.5,-5.8,9.6),'You, for scale'),(('R',H-130),(5.2,-4,9.6),'Your guide')]; t='The ship in the Shattered Belt','Tearing its way out of the void, about 130 blocks across'
    else: v=ship(K); cfg=dict(view=((0,-3,0),-24,9,190,32),sky=sky_end,sun=(.45,.7,.65),suncol=(.72,.66,.76),amb=(.42,.37,.50),lights=li); lab=[]; t='The same ship in the End','Its rift opens over an outer island'
    render(v,cfg,out,lab,*t,W=W,H=H,ss=ss,procs=6,glow=.75)
