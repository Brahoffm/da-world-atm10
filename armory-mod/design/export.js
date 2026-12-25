// Turns the drawings into what the game loads: gear/<set>.bin (quads) and textures/gear/<set>.png + _glow.png (their pixels, and the light on top).
// Open export.html through serve.py and run: await exportAll()
const BONES=['body','head','armL','armR','legL','legR','cape','halo','orbit'],SLOTS=['any','head','chest','legs','feet'],FRAMES=32,LOOP=4*PI/3/.35;
let OUT=null,DET=1;
const cross=(a,b)=>[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]],sub=(a,b)=>a.map((q,i)=>q-b[i]),dot=(a,b)=>a[0]*b[0]+a[1]*b[1]+a[2]*b[2];
const place=(c,m,t)=>{const[x,y,z]=c,s=x>0?'L':'R';switch(PH){
 case'torso':return y<10.9&&Math.abs(x)>1.5?['leg'+s,'legs']:['body',y<13.2?'legs':'chest'];
 case'robe':return y>=23.9?['head','head']:y<11.9&&Math.abs(x)>1.3?['leg'+s,'legs']:['body',y<13.3?'legs':'chest'];
 case'leg':return['leg'+s,m==t.u?'legs':ROBE||y<6.4?'feet':'legs'];case'arm':return['arm'+s,'chest'];case'head':return['head','head'];case'cape':return['cape','chest'];case'halo':return['halo','chest'];case'orbit':return['orbit','chest']}return['body','any']};
let ROBE=0,THEME=null;const block0=Mesh.prototype.b,grid0=Mesh.prototype.grid;let WHERE=null;
Mesh.prototype.b=function(c,s,m,r,p){if(!OUT)return block0.call(this,c,s,m,r,p);
 if(REST&&(m==THEME.u||m==HEADK&&s[0]==8))s=s.map(q=>q+.3);if(REST&&m==HEADK&&s[0]==7.6)s=[8.3,8.3,8.3];                                   // over the wearer's own skin
 const f=()=>{const w=this.X(c);WHERE=place(w,m,THEME);block0.call(this,c,s,m);WHERE=null};r?this.at({p:p||c,r},f):f()};
Mesh.prototype.grid=function(fn,nu,nv,m,add){if(!OUT)return grid0.call(this,fn,nu,nv,m,add);const q=[[0,0],[0,1],[1,1],[1,0]].map(([u,v])=>this.X(fn(u,v))),len=(a,b)=>Math.hypot(...sub(a,b)),T=this.T,det=Math.sign(dot(cross(T[0],T[1]),T[2]));
 const mid=q[0].map((_,i)=>(q[0][i]+q[2][i])/2),W=len(q[0],q[3]),H=len(q[0],q[1]),[bone,slot]=WHERE||place(mid,m,THEME);
 let n=cross(sub(q[3],q[0]),sub(q[0],q[1])).map(k=>k*det),l=Math.hypot(...n)||1;OUT.push({q:det<0?[q[3],q[2],q[1],q[0]]:q,flip:det<0,n:n.map(k=>k/l),m,W,H,bone,slot,under:m==THEME.u})};
// ---- pixels
const BVS=`#version 300 es
uniform vec4 uq;uniform vec3 ub,ut,us;uniform vec2 usz;out vec3 P,N,V;out vec4 U;out vec3 B,T;flat out vec4 Q;flat out vec3 S;
void main(){vec2 p=vec2(gl_VertexID%2,gl_VertexID/2)*2.;U=vec4(p.x,p.y,usz);P=vec3(1,0,0);N=vec3(0,0,1);V=P;B=ub;T=ut;Q=uq;S=us;gl_Position=vec4(p*2.-1.,0,1);}`;
const rep=(s,a,b)=>{if(!s.includes(a))throw Error('gone: '+a);return s.replace(a,b)};
let BFS=rep(FS,'float li=.42+.72*max(0.,dot(n,L))+.16*max(0.,dot(n,normalize(vec3(.9,.1,.1))));','float li=1.;');
BFS=rep(BFS,'vec3 rb=hue(ang+.19+time*.03),tr=T.x<0.?rb:T,gl=glowc.x<0.?rb:glowc;','vec3 rb=vec3(1),tr=T.x<0.?rb:T,gl=glowc.x<0.?rb:glowc;');    // rainbow light: left white, the game colours and moves it
BFS=rep(BFS,'+nb*.35;b+=em;',';b+=nb*.7+em;');BFS=rep(BFS,'em=nb*.35+st*vec3(.8);','em=st*vec3(.8);b+=nb*.4;');
class Bake{
 constructor(n){const g=this.g=new OffscreenCanvas(8,8).getContext('webgl2'),pr=g.createProgram();for(const[t,s]of[[g.VERTEX_SHADER,BVS],[g.FRAGMENT_SHADER,BFS]]){const h=g.createShader(t);g.shaderSource(h,s);g.compileShader(h);if(!g.getShaderParameter(h,g.COMPILE_STATUS))throw Error(g.getShaderInfoLog(h));g.attachShader(pr,h)}g.linkProgram(pr);g.useProgram(pr);this.pr=pr;
  this.n=n;this.keys=new Map;this.list=[]}
 rect(o){const m=o.m,hole=m.kind>=150&&m.kind<160,w=hole?m.tw:Math.max(1,Math.floor(o.W*4+.5)),h=hole?m.tw:Math.max(1,Math.floor(o.H*4+.5));if(!hole&&w>400)throw Error('big '+w);
  const big=Math.min(w,h)>=7,mid=o.q[0].map((c,i)=>(c+o.q[2][i])/2),sd=big?Math.abs(Math.round(mid[0]*7+mid[1]*13+mid[2]*29))%5:0,k=[w,h,m.kind,m.base,m.trim,m.tw,m.te,sd].join();
  let r=this.keys.get(k);if(!r){r={w,h,W:hole?w*8:w,H:hole?h*FRAMES/8:h,m,sd,hole};this.keys.set(k,r);this.list.push(r)}return r}
 pack(){const L=[...this.list].sort((a,b)=>b.H-a.H||b.W-a.W);for(const[w,h]of[[512,512],[1024,512],[1024,1024],[2048,1024],[2048,2048]]){let x=0,y=0,row=0,ok=1;for(const r of L){if(x+r.W>w){x=0;y+=row;row=0}if(y+r.H>h){ok=0;break}r.x=x;r.y=y;x+=r.W;row=Math.max(row,r.H)}if(ok){this.w=w;this.h=h;return}}throw Error('no room')}
 async draw(glow){this.pack();const g=this.g,{w,h}=this,tx=()=>{const t=g.createTexture();g.bindTexture(g.TEXTURE_2D,t);g.texStorage2D(g.TEXTURE_2D,1,g.RGBA8,w,h);return t},a=tx(),b=tx(),f=g.createFramebuffer();g.bindFramebuffer(g.FRAMEBUFFER,f);g.framebufferTexture2D(g.FRAMEBUFFER,g.COLOR_ATTACHMENT0,g.TEXTURE_2D,a,0);g.framebufferTexture2D(g.FRAMEBUFFER,g.COLOR_ATTACHMENT1,g.TEXTURE_2D,b,0);g.drawBuffers([g.COLOR_ATTACHMENT0,g.COLOR_ATTACHMENT1]);g.viewport(0,0,w,h);g.clearColor(0,0,0,0);g.clear(g.COLOR_BUFFER_BIT);
  const U=n=>g.getUniformLocation(this.pr,n);g.uniform2f(U('res'),w,h);g.uniform3f(U('mid'),0,0,0);g.uniform3f(U('rimc'),.4,.4,.7);g.uniform3fv(U('glowc'),glow);g.bindVertexArray(g.createVertexArray());g.enable(g.SCISSOR_TEST);
  for(const r of this.list)for(let k=0;k<(r.hole?FRAMES:1);k++){const x=r.x+(k%8)*r.w*(r.hole?1:0),y=r.y+(r.hole?(k>>3)*r.h:0);g.viewport(x,y,r.w,r.h);g.scissor(x,y,r.w,r.h);g.uniform4f(U('uq'),r.m.tw,r.m.te,r.m.be,r.m.kind);g.uniform3fv(U('ub'),r.m.base);g.uniform3fv(U('ut'),r.m.trim);g.uniform3f(U('us'),r.sd*1.7+.3,r.sd*.6,r.sd*2.3);g.uniform2f(U('usz'),r.w/4,r.h/4);g.uniform1f(U('time'),k/FRAMES*LOOP);g.drawArrays(g.TRIANGLES,0,3)}
  g.disable(g.SCISSOR_TEST);const px=k=>{g.readBuffer(g.COLOR_ATTACHMENT0+k);const d=new Uint8ClampedArray(w*h*4);g.readPixels(0,0,w,h,g.RGBA,g.UNSIGNED_BYTE,d);return d},A=px(0),G=px(1);
  for(let i=0;i<A.length;i+=4){const e=Math.max(G[i],G[i+1],G[i+2]);if(A[i+3]&&e>60){for(let c=0;c<3;c++)A[i+c]*=.3}else G[i+3]=0;if(!A[i+3])A[i]=A[i+1]=A[i+2]=G[i]=G[i+1]=G[i+2]=G[i+3]=0}
  for(const r of this.list){r.lit=0;for(let y=r.y;y<r.y+r.H&&!r.lit;y++)for(let x=r.x;x<r.x+r.W;x++)if(G[(y*w+x)*4+3]){r.lit=1;break}}this.A=A;this.G=G;
  const png=async d=>{const c=new OffscreenCanvas(w,h);c.getContext('2d').putImageData(new ImageData(d,w,h),0,0);return c.convertToBlob()};return[await png(A),await png(G)]}
}
const collect=(n,f)=>{OUT=[];THEME=TH[n];f();const o=OUT;OUT=null;return o};
const spin=(o,a)=>{const c=C(a*D2R),s=S(a*D2R),r=p=>[p[0]*c-p[1]*s,p[0]*s+p[1]*c,p[2]];return o.map(q=>({...q,q:q.q.map(r),n:r(q.n)}))};
function meshes(n){const M={};REST=1;M.armor=collect(n,()=>armor(n));ROBE=1;M.robe=collect(n,()=>robe(n));ROBE=0;REST=0;const mk=(k,f)=>M[k]=spin(collect(n,()=>f(new Mesh,TH[n])),k=='shield'||k=='book'?0:-45);
 mk('weapon',(m,t)=>W[n](m,t));for(const p of[0,.5,1]){PULL=p;mk('bow'+p*2,(m,t)=>ITEM.bow(m,t,n))}PULL=1;for(const k of['shield','mace','tool','book'])mk(k,(m,t)=>ITEM[k](m,t,n));if(n=='omni'){M.hole=collect(n,()=>hole(new Mesh,[0,0,0],4,{pet:1,px:72,core:0}))}return M}
async function exportSet(n,write=1){const M=meshes(n),B=new Bake(n);for(const k in M)for(const q of M[k])q.r=B.rect(q);const[a,g]=await B.draw(TH[n].gc),out=[],s16=v=>{v=Math.round(v);if(v<-32768||v>32767)throw Error('range '+v);out.push(v&255,v>>8&255)},s8=v=>out.push(v&255);
 s16(B.w);s16(B.h);s8(Object.keys(M).length);for(const k in M){s8(k.length);for(const c of k)s8(c.charCodeAt(0));s16(M[k].length);for(const q of M[k]){const r=q.r,u0=q.flip?r.x+r.w:r.x,u1=q.flip?r.x:r.x+r.w,rain=n=='omni'&&!r.hole;
   for(const p of q.q)for(const c of p)s16(c*256);for(const c of q.n)s8(Math.round(c*127));s16(u0);s16(r.y);s16(u1);s16(r.y+r.h);s8(BONES.indexOf(q.bone));s8(SLOTS.indexOf(q.slot));s8((r.lit?1:0)|(rain?2:0)|(r.hole?4:0)|(q.under?8:0))}}
 const post=(f,b)=>fetch('/'+f,{method:'POST',body:b});if(write){await post(`gear/${n}.bin`,new Uint8Array(out));await post(`textures/gear/${n}.png`,a);await post(`textures/gear/${n}_glow.png`,g)}
 return{set:n,atlas:[B.w,B.h],bytes:out.length,pieces:B.list.length,quads:Object.fromEntries(Object.entries(M).map(([k,v])=>[k,v.length])),bones:[...new Set(M.armor.concat(M.robe).map(q=>q.bone+'/'+q.slot))].sort().join(' ')}}
const exportAll=async()=>{const o=[];for(const n of['tide','belt','fault','omni'])o.push(await exportSet(n));return o};
