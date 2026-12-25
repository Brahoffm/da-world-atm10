// small mesh kit + renderer. Units are Minecraft pixels: feet y=0, head top y=32, front is +z
const F=20, D2R=Math.PI/180, lerp=(a,b,t)=>a+(b-a)*t, hex=s=>[1,3,5].map(i=>parseInt(s.slice(i,i+2),16)/255);
const RAIN=[-1,0,0];                                                            // marker: light that runs through all colours
const mat=(base,trim,o={})=>({base:Array.isArray(base)?base:hex(base),trim:Array.isArray(trim)?trim:hex(trim),tw:o.tw??.28,te:o.te??0,be:o.be??0,kind:o.kind??0,cl:o.cl});
class Mesh{
 constructor(){this.v=[];this.i=[];this.a=[];this.T=[[1,0,0],[0,1,0],[0,0,1],[0,0,0]]}
 X(p){const m=this.T;return[0,1,2].map(k=>m[0][k]*p[0]+m[1][k]*p[1]+m[2][k]*p[2]+m[3][k])}
 at(o,f){const s=this.T,r=(o.r||[0,0,0]).map(q=>q*D2R),p=o.p||[0,0,0],t=o.t||[0,0,0],k=o.s||[1,1,1];
  const L=q=>{let[x,y,z]=q.map((c,i)=>(c-p[i])*k[i]);let c=Math.cos(r[0]),n=Math.sin(r[0]);[y,z]=[y*c-z*n,y*n+z*c];c=Math.cos(r[1]);n=Math.sin(r[1]);[x,z]=[x*c+z*n,-x*n+z*c];c=Math.cos(r[2]);n=Math.sin(r[2]);[x,y]=[x*c-y*n,x*n+y*c];return[x+p[0]+t[0],y+p[1]+t[1],z+p[2]+t[2]]};
  const O=this.X(L([0,0,0])),c=[[1,0,0],[0,1,0],[0,0,1]].map(e=>this.X(L(e)).map((q,i)=>q-O[i]));this.T=[...c,O];f();this.T=s}
 sym(f){f(1);this.at({s:[-1,1,1]},()=>f(-1))}
 grid(fn,nu,nv,m,add){const P=[],b=this.v.length/F;for(let j=0;j<=nv;j++)for(let i=0;i<=nu;i++)P.push(this.X(fn(i/nu,j/nv)));
  const q=(i,j)=>P[j*(nu+1)+i],len=(a,b)=>Math.hypot(a[0]-b[0],a[1]-b[1],a[2]-b[2]);let W=0,H=0;for(let i=0;i<nu;i++)W+=len(q(i,nv>>1),q(i+1,nv>>1));for(let j=0;j<nv;j++)H+=len(q(nu>>1,j),q(nu>>1,j+1));
  for(let j=0;j<=nv;j++)for(let i=0;i<=nu;i++){const a=q(Math.min(i+1,nu),j),c=q(Math.max(i-1,0),j),d=q(i,Math.min(j+1,nv)),e=q(i,Math.max(j-1,0)),x=[0,1,2].map(k=>a[k]-c[k]),y=[0,1,2].map(k=>d[k]-e[k]);let n=[x[1]*y[2]-x[2]*y[1],x[2]*y[0]-x[0]*y[2],x[0]*y[1]-x[1]*y[0]],l=Math.hypot(...n)||1;const p=q(i,j);
   this.v.push(...p,n[0]/l,n[1]/l,n[2]/l,m.cl?.5:i/nu,j/nv,m.cl?99:W,H,...m.base,...m.trim,m.tw,m.te,m.be,m.kind)}
  const I=add?this.a:this.i;for(let j=0;j<nv;j++)for(let i=0;i<nu;i++){const a=b+j*(nu+1)+i;I.push(a,a+1,a+nu+1,a+1,a+nu+2,a+nu+1)}}
 // a plate: outer skin, inner skin and a lit rim. fn(u,v,d) gives the point d below the surface
 plate(fn,nu,nv,m,th=.35){this.grid((u,v)=>fn(u,v,0),nu,nv,m);const r={...m,tw:9};this.grid((u,v)=>fn(u,v,th),nu,nv,{...m,tw:0});
  this.grid((u,v)=>fn(u,0,v*th),nu,1,r);this.grid((u,v)=>fn(u,1,v*th),nu,1,r);if(!m.cl){this.grid((u,v)=>fn(0,u,v*th),nv,1,r);this.grid((u,v)=>fn(1,u,v*th),nv,1,r)}}
 // curved plate round a limb. a: angles in degrees, 90 = front
 shell(o,m){const n=o.n||3,g=(a,rx,rz)=>{const c=Math.cos(a),s=Math.sin(a),e=2/n;return[rx*Math.sign(c)*Math.abs(c)**e,rz*Math.sign(s)*Math.abs(s)**e]},b=o.bulge||0,A=o.a||[0,360],c=o.c||[0,0];if(Math.abs(A[1]-A[0])>359)m={...m,cl:1};
  this.plate((u,v,d)=>{const k=b*Math.sin(Math.PI*v)-d,r=g(lerp(A[0],A[1],u)*D2R,lerp(o.rx[0],o.rx[1],v)+k,lerp(o.rz[0],o.rz[1],v)+k),lx=lerp(0,o.lean||0,v);return[c[0]+r[0]+lx,lerp(o.y[0]+(o.top?o.top(u):0),o.y[1]+(o.bot?o.bot(u):0),v),c[1]+r[1]+(o.push?o.push(v):0)]},o.nu||26,o.nv||10,m,o.th??.35)}
 // dome plate: part of an egg, az from the +x side
 dome(o,m){this.plate((u,v,d)=>{const a=lerp(o.az[0],o.az[1],u)*D2R,p=lerp(o.ph[0],o.ph[1]+(o.bot?o.bot(u):0),v)*D2R;return[o.c[0]+(o.r[0]-d)*Math.cos(a)*Math.sin(p),o.c[1]+(o.r[1]-d)*Math.cos(p),o.c[2]+(o.r[2]-d)*Math.sin(a)*Math.sin(p)]},o.nu||24,o.nv||10,m,o.th??.35)}
 // blade: a sharp, ridged shape along a path; face = the way its flat side looks
 blade(path,w,th,face,m,n=22){const f=face,at=(t)=>{const e=.004,a=path(Math.max(0,t-e)),b=path(Math.min(1,t+e)),T=[0,1,2].map(k=>b[k]-a[k]),l=Math.hypot(...T)||1,q=T.map(k=>k/l),s=[f[1]*q[2]-f[2]*q[1],f[2]*q[0]-f[0]*q[2],f[0]*q[1]-f[1]*q[0]],L=Math.hypot(...s)||1;return[path(t),s.map(k=>k/L)]};
  for(const z of[1,-1])this.grid((u,v)=>{const[p,s]=at(v),k=2*u-1,W=w(v),h=th*Math.min(1,W*1.4)*(1-Math.abs(k)**1.4)*z;return p.map((c,i)=>c+s[i]*k*W+f[i]*h)},10,n,m)}
 tube(path,r,m,n=24,k=8){const R=typeof r=='function'?r:()=>r;this.grid((u,v)=>{const e=.004,a=path(v-e),b=path(v+e),T=[0,1,2].map(i=>b[i]-a[i]),l=Math.hypot(...T)||1,t=T.map(q=>q/l),h=Math.abs(t[1])<.9?[0,1,0]:[1,0,0];let s=[t[1]*h[2]-t[2]*h[1],t[2]*h[0]-t[0]*h[2],t[0]*h[1]-t[1]*h[0]],L=Math.hypot(...s);s=s.map(q=>q/L);const w=[t[1]*s[2]-t[2]*s[1],t[2]*s[0]-t[0]*s[2],t[0]*s[1]-t[1]*s[0]],p=path(v),c=Math.cos(u*6.28319)*R(v),d=Math.sin(u*6.28319)*R(v);return p.map((q,i)=>q+s[i]*c+w[i]*d)},k,n,{...m,tw:0})}
 ball(c,r,m,n=20){const R=Array.isArray(r)?r:[r,r,r];this.grid((u,v)=>{const a=u*6.28319,p=v*3.14159;return[c[0]+R[0]*Math.cos(a)*Math.sin(p),c[1]+R[1]*Math.cos(p),c[2]+R[2]*Math.sin(a)*Math.sin(p)]},n,n>>1,{...m,tw:0})}
 ring(c,r,w,m,tilt=[0,0,0],n=64){this.at({t:c,r:tilt},()=>this.tube(t=>[r*Math.cos(t*6.28319),r*Math.sin(t*6.28319),0],w,m,n,8))}
 disc(c,r0,r1,m,tilt=[0,0,0]){this.at({t:c,r:tilt},()=>this.grid((u,v)=>{const r=lerp(r0,r1,v),a=u*6.28319;return[r*Math.cos(a),r*Math.sin(a),0]},72,6,{...m,kind:2},true))}
}
const VS=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec3 n;layout(location=2)in vec4 uv;layout(location=3)in vec3 b;layout(location=4)in vec3 t;layout(location=5)in vec4 q;
uniform mat4 M;uniform mat3 R;out vec3 P,N,V;out vec4 U;out vec3 B,T;flat out vec4 Q;flat out vec3 S;
void main(){P=p;S=p;N=R*n;U=uv;B=b;T=t;Q=q;gl_Position=M*vec4(p,1);V=gl_Position.xyz;}`;
const FS=`#version 300 es
precision highp float;in vec3 P,N,V;in vec4 U;in vec3 B,T;flat in vec4 Q;flat in vec3 S;uniform float time,add;uniform vec2 res;uniform vec3 mid,rimc,glowc;layout(location=0)out vec4 C;layout(location=1)out vec4 G;
float h(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float ns(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h(i),h(i+vec2(1,0)),f.x),mix(h(i+vec2(0,1)),h(i+vec2(1,1)),f.x),f.y);}
float fb(vec2 p){return ns(p)*.5+ns(p*2.1)*.3+ns(p*4.3)*.2;}
vec3 hue(float a){vec3 k=clamp(abs(mod(a*6.+vec3(0,4,2),6.)-3.)-1.,0.,1.);return mix(vec3(1),k,.72);}
// blocks with pixel textures: two texels to a Minecraft pixel. kind = 100 + 10*surface + pattern
void px(int k,vec3 n){int sf=(k-100)/10,pt=(k-100)%10;vec2 sz=max(vec2(1),floor(U.zw*4.+.5)),t=min(floor(U.xy*sz),sz-1.);float sd=h(S.xy*.37+S.z*.71)*50.;
 float ang=floor(atan(P.y-mid.y,P.x-mid.x)/6.2832*60.)/60.;vec3 rb=hue(ang+.19+time*.03),tr=T.x<0.?rb:T,gl=glowc.x<0.?rb:glowc;vec2 q=min(t,sz-1.-t);float d=min(q.x,q.y),m=min(sz.x,sz.y);bool rain=glowc.x<0.;
 vec3 L=normalize(vec3(-.45,.75,.65));float li=.42+.72*max(0.,dot(n,L))+.16*max(0.,dot(n,normalize(vec3(.9,.1,.1))));vec3 em=vec3(0),c;
 if(sf==5){ // the Cosmic Black Hole as pixel art
  vec2 g=floor(U.xy*Q.x)+.5-Q.x*.5;float R=length(g)/Q.x*2.,a=atan(-g.y,g.x);vec3 hu=rain?hue(a/6.2832+.19+time*.03):glowc;float w=time*.35;c=vec3(0);float al=0.;
  float ra=.34;if(R<ra){al=1.;}else if(R<ra+.045){c=vec3(1);em=mix(hu,vec3(1),.4);al=1.;}
  else{float f=(R-ra)/(1.-ra);float arm=sin(a*3.+f*7.+w*3.);float st=h(vec2(floor(R*Q.x*.5),floor(a*9.+f*9.)));if(arm>.15+f*.9&&f<.92){c=hu*(.75-.55*f)*(.75+.4*st);em=c*.7;al=1.;}
   if(rain||pt==1){float s=mod(a+w*.25-1.5708+.5236,1.0472)-.5236;vec2 e=vec2(R*cos(s),R*sin(s));float o=length((e-vec2(ra+.31,0))/vec2(.31,.105));float l=1.-smoothstep(0.,.02,0.);if(o<1.&&o>.6){c=o>.84?hu:vec3(1);em=mix(hu,vec3(1),.25);al=1.;}}}
  if(al<.5)discard;C=vec4(c,1);G=vec4(em*.8,1);return;}
 if(pt==6){float hi=t.x<=1.+floor(sz.x*.2)&&t.y<=1.+floor(sz.y*.2)&&d>=1.?1.:0.;c=mix(gl,vec3(1),d<1.?.05:hi>0.?.95:.35);em=gl*(d<1.?.5:.95);C=vec4(c,1);G=vec4(em,1);return;}
 float nz=h(t+sd),nz2=ns(t*.35+sd);vec3 b=B*(.78+.2*floor(nz*3.)/2.+.28*(nz2-.5))*(1.1-.22*U.y);
 if(sf==1){float st=step(.985,nz);vec3 nb=hue(ns(t*.07+sd)*.4+.52)*pow(ns(t*.09+sd*1.7+time*.05),2.)*.5;b=vec3(.035,.03,.06)*(.8+.5*nz)+nb;em=st*vec3(.9,.95,1.)*(.55+.45*sin(time*2.+nz*400.))+nb*.35;b+=em;}
 if(sf==2){b=B*(.82+.16*mod(t.x+t.y,2.)+.22*(nz2-.5));if(rain){float st=step(.985,nz);vec3 nb=hue(ns(t*.05+sd)*.4+.52)*pow(ns(t*.08+sd+time*.05),2.)*.6;b=vec3(.03,.025,.055)+nb;em=nb*.35+st*vec3(.8);b+=st*.8;}}
 if(sf==4)b=B*(.93+.07*nz);
 if(m<5.)b*=(t.y==0.||t.x==0.)?1.25:(q.x==0.||q.y==0.)?.72:1.;c=b;bool gw=false;bool in2=d>=2.;
 if(pt==1&&in2){float row=floor(t.y/4.),y=mod(t.y,4.),x=mod(t.x+mod(row,2.)*3.,6.);if(y==3.&&x>0.&&x<5.)c*=.5;else if(x==0.&&y<3.)c*=.55;else if(y==2.&&x>1.&&x<5.)c=mix(c,tr,.4);else if(y==0.)c*=.8;}
 if(pt==2&&d>=3.){float y=mod(t.y,5.);if(y<2.)gw=true;else if(y==2.)c*=.45;}
 if(pt==3&&d>=1.){float x=floor(sz.x*(.5+(ns(vec2(t.y*.24,sd))-.5)*.95)),x1=floor(sz.x*(.5+(ns(vec2((t.y+1.)*.24,sd))-.5)*.95));if(t.x>=min(x,x1)&&t.x<=max(x,x1))gw=true;else if(abs(t.x-x)<=1.)c*=.6;if(sz.x>7.){float y=floor(sz.y*(.25+.5*h(vec2(sd,3.)))),f=floor((ns(vec2(t.x*.3,sd+9.))-.5)*7.);if(t.y==y+f&&t.x>x)gw=true;}}
 if(pt==4&&m>=7.){vec2 z=abs(t-(sz-1.)*.5);if(d==4.)c=mix(c,tr,.75);if(d==5.)c*=.6;if(z.x+z.y<=2.6)gw=true;else if(z.x+z.y<=4.)c*=.45;if(q.x==4.&&q.y==4.)gw=true;}
 if(pt==5&&in2){float y=mod(t.y-floor(abs(t.x-(sz.x-1.)*.5))+90.,9.);if(y<1.&&d>=3.)gw=true;else if(y==1.||y==8.)c*=.55;else if(y==4.)c=mix(c,tr,.22);}
 if(pt==7&&in2){float y=mod(t.y,7.),w=mod(t.x,5.),v=floor(h(vec2(floor(t.x/5.),floor(t.y/7.)+sd))*7.99);if(d>=3.&&y<5.&&w<3.){float bt=mod(floor(v/(w+1.))+y*w+floor(v*.5)*y,3.);if(bt<1.)gw=true;}}
 if(sf==0||sf==1){if(m>=6.){if(d==1.)c*=.42;if(d==2.&&(t.y==2.||t.x==2.))c=mix(c,vec3(1),.2);if(d==2.&&(q.y==2.&&t.y>2.||t.x>2.&&q.x==2.))c*=.72;if(m>=11.&&q.x==3.&&q.y==3.&&pt!=2)c=mix(tr,vec3(1),.4);if(m>=11.&&((q.x==3.&&q.y==4.)))c*=.55;}}
 if(Q.x>=0.&&d<max(Q.x,.5)&&m>=5.){vec3 z=tr*(.82+.3*nz)*(t.y==0.||t.x==0.?1.12:.86);if(Q.y>0.){z=mix(tr,vec3(1),.2);em=tr*Q.y*.8;}else em=vec3(0);c=z;gw=false;li=mix(li,1.,Q.y);}
 if(Q.x<-.5&&U.y>.72){float y=(U.y-.72)/.28,z=h(vec2(floor(t.x/3.),sd))*.7+.15;if(y>z){discard;}if(y>z-.18){gw=true;}}
 if(gw){c=mix(gl,vec3(1),.3);em=gl*.95;li=1.;}
 C=vec4(c*li,1);G=vec4(em,1);}
void main(){int k=int(Q.w+.5);if(k>=100){vec3 fn=normalize(N);if(fn.z<0.)fn=-fn;px(k,fn);return;}vec3 em=vec3(0),c;vec3 n=normalize(N);if(n.z<0.)n=-n;float ang=atan(P.y-mid.y,P.x-mid.x)/6.2832;
 vec3 tr=T.x<0.?hue(ang+.19+time*.03):T;
 if(k==2){float a=U.x,r=U.y,m=abs(a*2.-1.);float s=fb(vec2(m*13.,r*7.-time*.2)+vec2(r*9.,0));s+=.6*ns(vec2(r*34.,m*3.+r*3.));float f=smoothstep(0.,.08,r)*pow(1.-r,1.5);vec3 q=T.x<0.?hue(a+r*.25):mix(T,vec3(1),.45*(1.-r));c=mix(q,vec3(1),.5*pow(1.-r,4.))*s*f*1.9;C=vec4(c,1);G=vec4(c*.45,1);return;}
 if(k==5){C=vec4(0,0,0,1);G=vec4(0);return;}
 vec3 L=normalize(vec3(-.45,.75,.65)),L2=normalize(vec3(.9,.15,-.1)),E=vec3(0,0,1),r=reflect(-E,n);
 float df=max(0.,dot(n,L)),d2=max(0.,dot(n,L2)),fr=pow(1.-max(0.,n.z),3.);float sp=pow(max(0.,dot(n,normalize(L+E))),k==4?8.:46.);
 float g=fb(P.xy*1.7+P.z);vec3 b=B*(.8+.4*g);
 float du=min(U.x,1.-U.x)*U.z,dv=min(U.y,1.-U.y)*U.w,d=min(du,dv),aa=fwidth(d)+.012;
 float e=Q.x>5.?1.:Q.x<=0.?0.:1.-smoothstep(Q.x-aa,Q.x+aa,d);float gr=Q.x>0.&&Q.x<5.?(smoothstep(Q.x,Q.x+aa*1.5,d)*(1.-smoothstep(Q.x+.16,Q.x+.16+aa*2.,d))):0.;
 float env=smoothstep(-.2,.9,r.y)*.55+.35*smoothstep(.02,.1,sin(r.y*7.+r.x*2.))*smoothstep(-.1,.6,r.y);
 if(k==1||k==6){vec2 s=gl_FragCoord.xy/res.y*62.+n.xy*3.;vec2 id=floor(s),f=fract(s)-.5;float q=h(id);float st=step(.93,q)*smoothstep(.22,.0,length(f-(vec2(h(id+3.),h(id+7.))-.5)*.6));float tw=.6+.4*sin(time*2.+q*90.);
  vec3 nb=hue(fb(P.xy*.09+n.xy*.3)+.35)*pow(fb(P.xy*.16+n.xy*.5+vec2(0,time*.02)),3.)*(k==6?1.5:1.25);c=vec3(.012,.01,.022)+nb*.55+(k==1?vec3(.33,.33,.42)*(env*.38+sp*1.1):vec3(.05)*df)+hue(ang+.2)*fr*.55;em=st*tw*vec3(.9,.95,1.)+nb*.25;c+=em;}
 else if(k==4){float w=.86+.14*sin(U.x*U.z*4.)*sin(U.y*U.w*4.);c=b*w*(.3+.85*df+.35*d2)+rimc*fr*.3;}
 else c=b*(.2+.75*df+.35*d2)+mix(vec3(1),b*2.,.55)*(env*.36+sp*.75)+rimc*fr*.55;
 c*=1.-.62*gr;vec3 tc=tr*(.3+.85*df+.3*d2)+vec3(1)*(sp*.8+env*.25);vec3 te=mix(tr,vec3(1),.14);
 c=mix(c,mix(tc,te,Q.y),e);em=mix(em,tr*Q.y*.9,e);
 if(Q.z>0.){vec3 q=mix(tr,vec3(1),.12+.5*pow(max(0.,n.z),2.));c=mix(c,q,Q.z);em=max(em,tr*Q.z);}
 if(k==6||k==4){float y=1.-U.y;float q=fb(vec2(U.x*U.z*.9,U.y*U.w*.35));if(Q.x<-.5){float l=y*U.w-q*5.;if(l<0.)discard;float o=1.-smoothstep(0.,.45,l);c=mix(c,mix(tr,vec3(1),.3),o);em=max(em,tr*o);}}
 C=vec4(c,1);G=vec4(em,1);}`;
const QV=`#version 300 es
out vec2 u;void main(){vec2 p=vec2(gl_VertexID%2,gl_VertexID/2)*4.-1.;u=p*.5+.5;gl_Position=vec4(p,0,1);}`;
const BF=`#version 300 es
precision highp float;in vec2 u;uniform sampler2D a;uniform vec2 d;out vec4 C;void main(){float w[5]=float[](.227,.194,.121,.054,.016);vec3 c=texture(a,u).rgb*w[0];for(int i=1;i<5;i++)c+=(texture(a,u+d*float(i)).rgb+texture(a,u-d*float(i)).rgb)*w[i];C=vec4(c,1);}`;
const CF=`#version 300 es
precision highp float;in vec2 u;uniform sampler2D a,b0,b1,b2,b3;uniform float time;out vec4 C;
float h(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
void main(){vec4 s=texture(a,u);vec2 q=u-.5;vec3 bg=mix(vec3(.075,.062,.13),vec3(.018,.016,.036),smoothstep(0.,.75,length(q)));vec2 g=u*vec2(textureSize(a,0))/9.;vec2 i=floor(g);bg+=step(.994,h(i))*smoothstep(.4,0.,length(fract(g)-.5))*.35;
 vec3 c=mix(bg,s.rgb,s.a);c+=texture(b0,u).rgb*.45+texture(b1,u).rgb*.4+texture(b2,u).rgb*.42+texture(b3,u).rgb*.38;c=1.-exp(-c*1.25);C=vec4(pow(c,vec3(.95)),1);}`;
class View{
 constructor(cv){const g=this.g=cv.getContext('webgl2',{preserveDrawingBuffer:true,antialias:false});this.cv=cv;const pr=(a,b)=>{const p=g.createProgram();for(const[t,s]of[[g.VERTEX_SHADER,a],[g.FRAGMENT_SHADER,b]]){const h=g.createShader(t);g.shaderSource(h,s);g.compileShader(h);if(!g.getShaderParameter(h,g.COMPILE_STATUS))throw Error(g.getShaderInfoLog(h));g.attachShader(p,h)}g.linkProgram(p);return p};
  this.p=pr(VS,FS);this.b=pr(QV,BF);this.c=pr(QV,CF);this.vao=g.createVertexArray();this.e=g.createVertexArray();this.vb=g.createBuffer();this.ib=g.createBuffer();this.size(cv.width,cv.height)}
 size(w,h){const g=this.g;this.w=w;this.h=h;this.cv.width=w;this.cv.height=h;const tx=(w,h)=>{const t=g.createTexture();g.bindTexture(g.TEXTURE_2D,t);g.texStorage2D(g.TEXTURE_2D,1,g.RGBA8,w,h);for(const[k,v]of[[g.TEXTURE_MIN_FILTER,g.LINEAR],[g.TEXTURE_MAG_FILTER,g.LINEAR],[g.TEXTURE_WRAP_S,g.CLAMP_TO_EDGE],[g.TEXTURE_WRAP_T,g.CLAMP_TO_EDGE]])g.texParameteri(g.TEXTURE_2D,k,v);return t},fb=(...t)=>{const f=g.createFramebuffer();g.bindFramebuffer(g.FRAMEBUFFER,f);t.forEach((q,i)=>g.framebufferTexture2D(g.FRAMEBUFFER,g.COLOR_ATTACHMENT0+i,g.TEXTURE_2D,q,0));return f};
  const S=this.S=2;this.t=[tx(w*S,h*S),tx(w*S,h*S)];this.f=fb(...this.t);g.drawBuffers([g.COLOR_ATTACHMENT0,g.COLOR_ATTACHMENT1]);const d=g.createRenderbuffer();g.bindRenderbuffer(g.RENDERBUFFER,d);g.renderbufferStorage(g.RENDERBUFFER,g.DEPTH_COMPONENT24,w*S,h*S);g.framebufferRenderbuffer(g.FRAMEBUFFER,g.DEPTH_ATTACHMENT,g.RENDERBUFFER,d);
  this.l=[2,4,8,18].map(k=>{const W=Math.max(1,w/k|0),H=Math.max(1,h/k|0),a=tx(W,H),b=tx(W,H);return{W,H,a,b,fa:fb(a),fb:fb(b)}})}
 load(m){const g=this.g;this.n=m.i.length;this.na=m.a.length;g.bindVertexArray(this.vao);g.bindBuffer(g.ARRAY_BUFFER,this.vb);g.bufferData(g.ARRAY_BUFFER,new Float32Array(m.v),g.STATIC_DRAW);g.bindBuffer(g.ELEMENT_ARRAY_BUFFER,this.ib);g.bufferData(g.ELEMENT_ARRAY_BUFFER,new Uint32Array([...m.i,...m.a]),g.STATIC_DRAW);let o=0;[3,3,4,3,3,4].forEach((n,i)=>{g.enableVertexAttribArray(i);g.vertexAttribPointer(i,n,g.FLOAT,false,F*4,o);o+=n*4})}
 draw({yaw=-.45,pitch=.1,mid=[0,17,0],span=44,time=1,rim=[.4,.4,.7],glow=[1,1,1]}){const g=this.g,S=this.S,cy=Math.cos(yaw),sy=Math.sin(yaw),cp=Math.cos(pitch),sp=Math.sin(pitch),R=[cy,sy*sp,-sy*cp,0,cp,sp,sy,-cy*sp,cy*cp],s=2/span,ax=this.h/this.w,dist=140,M=new Float32Array(16);
  for(let c=0;c<3;c++){M[c*4]=R[c*3]*s*ax;M[c*4+1]=R[c*3+1]*s;M[c*4+2]=-R[c*3+2]/90;M[c*4+3]=-R[c*3+2]/dist}M[15]=1;for(let k=0;k<4;k++)M[12+k]=-(M[k]*mid[0]+M[4+k]*mid[1]+M[8+k]*mid[2])+(k==3?1:0);
  g.bindFramebuffer(g.FRAMEBUFFER,this.f);g.viewport(0,0,this.w*S,this.h*S);g.clearColor(0,0,0,0);g.clear(g.COLOR_BUFFER_BIT|g.DEPTH_BUFFER_BIT);g.enable(g.DEPTH_TEST);g.useProgram(this.p);const U=n=>g.getUniformLocation(this.p,n);g.uniformMatrix4fv(U('M'),false,M);g.uniformMatrix3fv(U('R'),false,R);g.uniform1f(U('time'),time);g.uniform2f(U('res'),this.w*S,this.h*S);g.uniform3fv(U('mid'),mid);g.uniform3fv(U('rimc'),rim);g.uniform3fv(U('glowc'),glow);
  g.bindVertexArray(this.vao);g.drawElements(g.TRIANGLES,this.n,g.UNSIGNED_INT,0);if(this.na){g.enable(g.BLEND);g.blendFunc(g.ONE,g.ONE);g.depthMask(false);g.drawElements(g.TRIANGLES,this.na,g.UNSIGNED_INT,this.n*4);g.depthMask(true);g.disable(g.BLEND)}
  g.disable(g.DEPTH_TEST);g.bindVertexArray(this.e);g.useProgram(this.b);let src=this.t[1];g.activeTexture(g.TEXTURE0);for(const l of this.l){g.viewport(0,0,l.W,l.H);for(const[i,o,x,y]of[[src,l.fb,1/l.W,0],[l.b,l.fa,0,1/l.H]]){g.bindFramebuffer(g.FRAMEBUFFER,o);g.bindTexture(g.TEXTURE_2D,i);g.uniform2f(g.getUniformLocation(this.b,'d'),x,y);g.drawArrays(g.TRIANGLES,0,3)}src=l.a}
  g.bindFramebuffer(g.FRAMEBUFFER,null);g.viewport(0,0,this.w,this.h);g.useProgram(this.c);[this.t[0],...this.l.map(l=>l.a)].forEach((t,i)=>{g.activeTexture(g.TEXTURE0+i);g.bindTexture(g.TEXTURE_2D,t);g.uniform1i(g.getUniformLocation(this.c,['a','b0','b1','b2','b3'][i]),i)});g.drawArrays(g.TRIANGLES,0,3)}
}
