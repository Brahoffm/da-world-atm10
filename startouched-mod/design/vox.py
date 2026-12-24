"""Voxel modeller + ray-traced preview renderer. Units are blocks; S cells per block. y is up."""
import sys, math, os
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
S = 2
M = {}; COL = [(0,0,0)]; EMI = [0.0]; TEX = [0.0]; PAN = [0.0]
def mat(n, c, emit=0.0, tex=0.10, panel=0.12):
    M[n] = len(COL); COL.append(c); EMI.append(emit); TEX.append(tex); PAN.append(panel)
mat('steel',(74,84,100)); mat('dark',(43,48,60)); mat('light',(150,158,170)); mat('white',(222,224,220),tex=.05)
mat('orange',(222,112,34)); mat('yellow',(236,184,48)); mat('red',(188,46,40)); mat('rust',(128,78,54),tex=.2)
mat('grate',(98,104,112),panel=.35); mat('glass',(96,170,200),.12,.03,.25); mat('window',(250,196,110),.6,.04,.3)
mat('cyan',(70,235,240),1.0,.08,.0); mat('violet',(176,96,255),1.0,.08,.0); mat('flame',(250,112,24),.95,.12,0); mat('flamec',(255,196,90),1.0,.05,0)
mat('green',(120,255,120),1.0,.08,0); mat('beacon',(255,60,50),1.2,0,0)
mat('sand',(206,190,140),0,.12,.0); mat('gravel',(128,124,120),0,.22,.0); mat('kelp',(62,120,52),0,.25,0)
mat('grass',(98,146,66),0,.18,0); mat('dirt',(122,88,62),0,.18,0); mat('stone',(126,126,128),0,.13,.03); mat('deep',(70,70,78),0,.16,.04); mat('shale',(48,46,58),0,.2,.05)
mat('crust',(92,78,104),0,.2,.03); mat('crustd',(58,48,72),0,.2,.03); mat('crustt',(124,108,132),0,.16,.02)
mat('ore',(255,120,60),.9,.25,0); mat('skin',(240,60,60),.35,0,0); mat('concrete',(168,168,164),0,.06,.1); mat('water',(60,130,190),0,.05,.1); mat('silo',(196,200,204),0,.05,.15); mat('teal',(40,112,120))

class Vox:
    def __init__(s, lo, hi):
        s.lo = np.array(lo, float); s.n = ((np.array(hi)-np.array(lo))*S).astype(int); s.g = np.zeros(s.n, np.uint8)
    def _r(s, a, b):
        a = np.floor((np.minimum(a,b)-s.lo)*S+1e-6).astype(int); return a
    def box(s, x0,y0,z0,x1,y1,z1, m):
        a = np.round((np.array([x0,y0,z0])-s.lo)*S).astype(int); b = np.round((np.array([x1,y1,z1])-s.lo)*S).astype(int)
        a = np.clip(a,0,s.n); b = np.clip(b,0,s.n); s.g[a[0]:b[0],a[1]:b[1],a[2]:b[2]] = M[m] if m else 0
    def where(s, lo, hi, f, m):
        a = np.clip(np.floor((np.array(lo,float)-s.lo)*S).astype(int),0,s.n); b = np.clip(np.ceil((np.array(hi,float)-s.lo)*S).astype(int),0,s.n)
        if (b<=a).any(): return
        X,Y,Z = np.meshgrid(*[(np.arange(a[i],b[i])+.5)/S+s.lo[i] for i in range(3)], indexing='ij')
        k = f(X,Y,Z); s.g[a[0]:b[0],a[1]:b[1],a[2]:b[2]][k] = M[m] if m else 0
    def line(s, p, q, r, m):
        p=np.array(p,float); q=np.array(q,float); d=q-p; L=d@d
        def f(X,Y,Z):
            t=np.clip(((X-p[0])*d[0]+(Y-p[1])*d[1]+(Z-p[2])*d[2])/L,0,1)
            return (X-p[0]-t*d[0])**2+(Y-p[1]-t*d[1])**2+(Z-p[2]-t*d[2])**2 <= r*r
        s.where(np.minimum(p,q)-r, np.maximum(p,q)+r, f, m)
    def cyl(s, c, r, h, m, ax=1, r0=0):
        c=np.array(c,float); o=[i for i in range(3) if i!=ax]
        lo=c.copy(); hi=c.copy(); lo[o]-=r; hi[o]+=r; hi[ax]+=h
        def f(*P):
            d=(P[o[0]]-c[o[0]])**2+(P[o[1]]-c[o[1]])**2; return (d<=r*r)&(d>=r0*r0)&(P[ax]>=c[ax])&(P[ax]<c[ax]+h)
        s.where(lo,hi,f,m)
    def ball(s, c, r, m, half=False):
        s.where(np.array(c)-r,np.array(c)+r,lambda X,Y,Z:((X-c[0])**2+(Y-c[1])**2+(Z-c[2])**2<=r*r)&((Y>=c[1])|(not half)),m)
    def truss(s, p, q, w, h, step, m, r=.3, up=(0,1,0)):
        """box lattice from p to q"""
        p=np.array(p,float); q=np.array(q,float); d=q-p; L=np.linalg.norm(d); d/=L
        side=np.cross(d,up); side/=np.linalg.norm(side); u=np.cross(side,d); n=max(1,round(L/step))
        C=[(a*side*w/2+b*u*h/2) for a,b in((-1,-1),(1,-1),(1,1),(-1,1))]
        for c in C: s.line(p+c,q+c,r+.12,m)
        for i in range(n+1):
            a=p+d*L*i/n
            for k in range(4):
                s.line(a+C[k],a+C[(k+1)%4],r,m)
                if i<n: s.line(a+C[k],a+d*L/n+C[(k+1)%4],r,m)
    def tower(s, c, y0,y1,w0,w1,step,m,r=.3,skip=0):
        n=round((y1-y0)/step); P=[]
        for i in range(n+1):
            t=i/n; w=(w0+(w1-w0)*t)/2; y=y0+(y1-y0)*t
            P.append([np.array((c[0]+a*w,y,c[1]+b*w)) for a,b in((-1,-1),(1,-1),(1,1),(-1,1))])
        for i in range(n):
            for k in range(4):
                s.line(P[i][k],P[i+1][k],r+.2,m)
                if i>=skip: s.line(P[i][k],P[i+1][(k+1)%4],r,m); s.line(P[i][(k+1)%4],P[i+1][k],r,m)
                s.line(P[i+1][k],P[i+1][(k+1)%4],r,m)
    def rail(s, x0,z0,x1,z1,y,m='yellow'):
        for a,b in(((x0,z0),(x1,z0)),((x1,z0),(x1,z1)),((x1,z1),(x0,z1)),((x0,z1),(x0,z0))):
            s.line((a[0],y+1.25,a[1]),(b[0],y+1.25,b[1]),.26,m)
            n=int(max(abs(a[0]-b[0]),abs(a[1]-b[1]))/3)
            for i in range(n+1): s.line((a[0]+(b[0]-a[0])*i/n,y,a[1]+(b[1]-a[1])*i/n),(a[0]+(b[0]-a[0])*i/n,y+1.2,a[1]+(b[1]-a[1])*i/n),.26,m)
    def man(s, x,y,z): s.box(x,y,z,x+.5,y+2,z+1,'skin')

def hsh(*a):
    h=np.zeros(np.broadcast(*a).shape,np.uint32)
    for i,v in enumerate(a): h=(h^(v.astype(np.int64)&0xffffffff).astype(np.uint32))*np.uint32(2654435761)+np.uint32(i*7919+1); h^=h>>np.uint32(13)
    return (h&0xffff)/65535.

def march(g, o, d, tmax):
    """o,d in cells, (N,3). returns t, axis, material, cell"""
    N=len(o); n=np.array(g.shape); inv=1/np.where(np.abs(d)<1e-9,1e-9,d)
    a=(0-o)*inv; b=(n-o)*inv; tn=np.maximum(np.minimum(a,b).max(1),0); tf=np.minimum(np.maximum(a,b).min(1),tmax)
    T=np.full(N,np.inf); A=np.zeros(N,np.int8); Mt=np.zeros(N,np.uint8); C=np.zeros((N,3),np.int32)
    ax0=np.minimum(a,b).argmax(1).astype(np.int8)
    idx=np.nonzero(tn<tf)[0]
    if not len(idx): return T,A,Mt,C
    p=o[idx]+d[idx]*(tn[idx]+1e-5)[:,None]; c=np.clip(np.floor(p).astype(np.int32),0,n-1); st=np.where(d[idx]>0,1,-1).astype(np.int32)
    tm=(c+(st>0)-o[idx])*inv[idx]; dt=np.abs(inv[idx]); t=tn[idx].copy(); ax=ax0[idx]
    while len(idx):
        m=g[c[:,0],c[:,1],c[:,2]]; hit=m>0
        if hit.any():
            k=idx[hit]; T[k]=t[hit]; A[k]=ax[hit]; Mt[k]=m[hit]; C[k]=c[hit]
        ax=tm.argmin(1).astype(np.int8); r=np.arange(len(idx)); t=tm[r,ax]; c[r,ax]+=st[r,ax]; tm[r,ax]+=dt[r,ax]
        keep=~hit&(t<tf[idx])&(c[r,ax]>=0)&(c[r,ax]<n[ax])
        idx=idx[keep]; c=c[keep]; st=st[keep]; tm=tm[keep]; dt=dt[keep]; t=t[keep]; ax=ax[keep]
    return T,A,Mt,C

def blur(o, r):
    for ax in range(3):
        p=np.pad(o,[(r+1,r) if i==ax else (0,0) for i in range(3)],mode='edge').cumsum(ax)
        a=np.take(p,range(2*r+1,p.shape[ax]),ax); b=np.take(p,range(0,p.shape[ax]-2*r-1),ax); o=(a-b)/(2*r+1)
    return o

class Cam:
    def __init__(s, target, yaw, pitch, dist, fov, W, H):
        y,p=math.radians(yaw),math.radians(pitch); s.f=-np.array([math.sin(y)*math.cos(p),math.sin(p),math.cos(y)*math.cos(p)])
        s.o=np.array(target,float)-s.f*dist; s.r=np.cross(s.f,(0,1,0)); s.r/=np.linalg.norm(s.r); s.u=np.cross(s.r,s.f); s.k=math.tan(math.radians(fov)/2); s.W,s.H=W,H
    def rays(s, y0,y1):
        X,Y=np.meshgrid(np.arange(s.W)+.5,np.arange(y0,y1)+.5); a=(X/s.W*2-1)*s.k*s.W/s.H; b=(1-Y/s.H*2)*s.k
        d=s.f+a[...,None]*s.r+b[...,None]*s.u; d/=np.linalg.norm(d,axis=-1,keepdims=True); return d.reshape(-1,3)
    def proj(s, p):
        v=np.array(p,float)-s.o; z=v@s.f; return ((v@s.r/z/s.k*s.H/s.W+1)/2*s.W,(1-v@s.u/z/s.k)/2*s.H)

_G={}
def _init(path,cfg): z=np.load(path); _G.update(g=z['g'],lo=z['lo'],occ=blur((z['g']>0).astype(np.float32),3),cfg=cfg)
def _rows(a):
    y0,y1=a; g,lo,occ,c=_G['g'],_G['lo'],_G['occ'],_G['cfg']; cam=c['cam']; d=cam.rays(y0,y1); N=len(d)
    o=np.repeat(((cam.o-lo)*S)[None],N,0); T,A,Mt,C=march(g,o,d,1e9)
    rgb=c['sky'](d,cam) ; emi=np.zeros((N,3)); h=np.nonzero(np.isfinite(T))[0]
    col=np.array(COL,float)/255; e=np.array(EMI); tx=np.array(TEX); pn=np.array(PAN); sun=np.array(c['sun'],float); sun/=np.linalg.norm(sun)
    if len(h):
        P=o[h]+d[h]*T[h][:,None]; ax=A[h]; r=np.arange(len(h)); nrm=np.zeros((len(h),3)); nrm[r,ax]=-np.sign(d[h][r,ax]); m=Mt[h]
        q=P-nrm*.01; tex=np.floor(q*4).astype(np.int64); v=hsh(tex[:,0],tex[:,1],tex[:,2])-.5
        bl=q/S; fr=bl-np.floor(bl); oth=np.stack([fr[r,(ax+1)%3],fr[r,(ax+2)%3]],1); edge=((oth<.07)|(oth>.93)).any(1)
        base=col[m]*(1+v*2*tx[m])[:,None]*(1-edge*pn[m])[:,None]
        s=P+nrm*.02; lit=np.clip(nrm@sun,0,1); k=np.nonzero(lit>0)[0]
        if len(k): st=march(g,s[k],np.repeat(sun[None],len(k),0),1e9)[0]; lit[k]*=np.where(np.isfinite(st),0,1)
        ap=np.clip(np.floor(P+nrm*2.5).astype(int),0,np.array(g.shape)-1); ao=np.clip(1.12-1.15*occ[ap[:,0],ap[:,1],ap[:,2]],.3,1)
        amb=np.array(c['amb'])*(.72+.28*nrm[:,1:2])*ao[:,None]
        sh=base*(amb+lit[:,None]*np.array(c['suncol'])); em=e[m][:,None]; sh=sh*(1-np.minimum(em,1))+base*em*1.05
        for lp,lc,lr in c.get('lights',()):
            L=(np.array(lp)-lo)*S-P; D=np.linalg.norm(L,axis=1); sh+=base*np.array(lc)*(np.clip((L*nrm).sum(1)/D,0,1)/(1+(D/S/lr)**2))[:,None]*ao[:,None]
        rgb[h]=sh; emi[h]=(base*em)*(em>.5)
    if 'water' in c:
        a0,b0=[(np.array(x,float)-lo)*S for x in c['water']]; inv=1/np.where(np.abs(d)<1e-9,1e-9,d); a=(a0-o)*inv; b=(b0-o)*inv
        tn=np.minimum(a,b).max(1); tf=np.minimum(np.maximum(a,b).min(1),T); k=np.nonzero((tf>tn)&(tn>0))[0]; L=(tf-tn)[k]/S
        w=(np.minimum(a,b).argmax(1)[k]==1); pp=(o[k]+d[k]*tn[k][:,None])/S; rip=np.where(w,hsh(np.floor(pp[:,0]*2).astype(np.int64),np.floor(pp[:,2]*2).astype(np.int64))*.10,0)
        f=(1-np.exp(-L*c.get('dens',.035)))[:,None]; wc=np.array((.09,.33,.50)); rgb[k]=rgb[k]*(1-f)*np.array((.72,.93,1.))+wc*f
        rgb[k]+=np.where(w,.10+rip,.02)[:,None]*np.array((.6,.9,1.)); emi[k]*=(1-f)
    return y0,rgb.reshape(y1-y0,cam.W,3).astype(np.float32),emi.reshape(y1-y0,cam.W,3).astype(np.float32)

def render(v, cfg, out, labels, title, sub, W=1600,H=1200,ss=2,procs=10,glow=1.):
    import multiprocessing as mp
    view=cfg.pop('view'); cam=Cam(*view,W*ss,H*ss); cfg['cam']=cam; tmp=out+'.npz'; np.savez(tmp,g=v.g,lo=v.lo)
    R=np.zeros((H*ss,W*ss,3),np.float32); E=np.zeros_like(R); ch=[(y,min(y+60,H*ss)) for y in range(0,H*ss,60)]
    with mp.Pool(procs,_init,(tmp,cfg)) as p:
        for y,a,b in p.imap_unordered(_rows,ch): R[y:y+len(a)]=a; E[y:y+len(b)]=b
    os.remove(tmp)
    dn=lambda a:a.reshape(H,ss,W,ss,3).mean((1,3)); R=np.clip(dn(R),0,None); E=dn(E)
    im=Image.fromarray((np.clip(E,0,1)*255).astype(np.uint8)); G=sum(np.asarray(im.filter(ImageFilter.GaussianBlur(r)),float)/255*w for r,w in((5,.55),(18,.55),(50,.5)))
    R=R+G*glow; R=np.where(R>.8,.8+.2*np.tanh((R-.8)/.2*.8),R); im=Image.fromarray((np.clip(R,0,1)**.92*255).astype(np.uint8)); D=ImageDraw.Draw(im,'RGBA')
    F=lambda n,b=True: ImageFont.truetype('C:/Windows/Fonts/'+('seguisb.ttf' if b else 'segoeui.ttf'),n)
    D.text((44,30),title,font=F(46),fill='white',stroke_width=2,stroke_fill=(0,0,0,150)); D.multiline_text((46,92),sub.replace('  ·  ','\n'),spacing=6,font=F(24,False),fill=(230,236,245),stroke_width=2,stroke_fill=(0,0,0,150))
    f=F(22)
    for (side,ty),pt,tx in labels:
        x,y=[q/ss for q in cam.proj(pt)]; w=D.textlength(tx,font=f); lx=36 if side=='L' else W-36-w-24; ax=lx+w+24 if side=='L' else lx
        D.line([(ax,ty+19),(x,y)],fill=(255,255,255,210),width=2); D.ellipse([x-5,y-5,x+5,y+5],fill=(255,255,255,255),outline=(0,0,0,255))
        D.rounded_rectangle([lx,ty,lx+w+24,ty+38],8,fill=(14,18,30,225),outline=(255,255,255,90)); D.text((lx+12,ty+4),tx,font=f,fill='white')
    im.save(out); print(out,int((v.g>0).sum()/S**3),'blocks incl. terrain')
