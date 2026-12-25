"""Star Links, an original mod of the Event Horizon pack: the parts many mods share (dusts, wires, a plate, silicon and two blocks), so that the pack has one of each and it is ours.
Draws every picture and writes every model, name and tag into src/main/resources, and our settings for Almost Unified into next-pack. Nothing is copied from another mod.
usage: python links-mod/parts.py   (needs Pillow, numpy, and what gen.py needs). Run it before gen.py."""
import json,os,re,math,shutil,sys
import numpy as np
from PIL import Image
H=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,H+'/../tools')
ID='starlinks'; RES=H+'/src/main/resources/'; A=RES+f'assets/{ID}/'; D=RES+'data/'; CFG=H+'/../next-pack/config/almostunified/'
def js(p,o): os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w',encoding='utf-8',newline='\n').write(json.dumps(o,indent=1,ensure_ascii=False)+'\n')
# name: (English, colour, tags, fuel in ticks)
DUST=dict(coal_dust=('Coal Dust',(66,66,80),'coal',1600),charcoal_dust=('Charcoal Dust',(104,88,78),'charcoal',1600),coke_dust=('Coke Dust',(118,122,138),'coal_coke coke',3200),obsidian_dust=('Obsidian Dust',(84,58,132),'obsidian',0),
 emerald_dust=('Emerald Dust',(52,206,108),'emerald',0),lapis_dust=('Lapis Dust',(58,92,206),'lapis',0),quartz_dust=('Quartz Dust',(232,224,216),'quartz',0),ender_dust=('Ender Dust',(38,142,126),'ender_pearl',0),
 saltpeter_dust=('Saltpeter Dust',(216,220,204),'saltpeter',0),sawdust=('Sawdust',(214,170,108),'wood',100))
WIRE=dict(copper=(226,126,84),electrum=(250,226,112),aluminum=(196,210,224),gold=(252,206,60),iron=(214,206,200),lead=(104,102,148),steel=(106,114,132))
BLOCK=dict(silicon_block=('Block of Silicon',(108,112,142),'silicon',0),charcoal_block=('Block of Charcoal',(92,78,70),'charcoal',16000))
# the same thing without the shared tag: other mods could not use it
MISSING={'wires/copper':['modern_industrialization:copper_wire','theurgy:copper_wire'],'wires/electrum':['modern_industrialization:electrum_wire'],'wires/aluminum':['modern_industrialization:aluminum_wire'],'dusts/coal_coke':['modern_industrialization:coke_dust'],'storage_blocks/coal_coke':['ironstar:coke_block']}
# they share a tag, but are not the same thing and must stay themselves
KEEP=['create:sturdy_sheet','modern_industrialization:silicon_block','immersiveengineering:plate_duroplast','oritech:plastic_sheet','eternal_starlight:thioquartz_cluster','bigreactors:blutonium_ingot','regions_unexplored:overgrown_bone_block','createaddition:diamond_grit',*(f'create:crushed_raw_{m}' for m in 'iron gold copper zinc osmium platinum silver tin lead uranium aluminum nickel'.split())]
# materials that stay apart: every one of these is its own thing in each mod
APART={'wooden','plastic','plutonium','honeycombs','slime','bone_meal','biomass','fishing','aquamarine','garnet','topaz','redstone_alloy','all_metal','brass_like'}

def pal(c):
    c=np.array(c,float); n=np.array((22,16,48.)); w=np.array((255,255,250.)); return [c*.16+n*.7,c*.45+n*.4,c*.78+n*.1,c,c*.5+w*.5]
def ramp(c,v): p=np.array(pal(c)); v=np.clip(np.asarray(v,float),0,1)*4; i=np.minimum(v.astype(int),3); f=(v-i)[...,None]; return p[i]*(1-f)+p[i+1]*f
def seed(*k):
    h=2166136261
    for ch in ' '.join(k).encode(): h=(h^ch)*16777619&0xFFFFFFFF
    return np.random.RandomState(h%2**31)
Y,X=np.mgrid[0:16,0:16]
def poly(*p):
    m=np.zeros((16,16),bool)
    for y in range(16):
        for x in range(16):
            for (a,b),(c,d) in zip(p,p[1:]+p[:1]):
                if (b>y+.5)!=(d>y+.5) and x+.5<(c-a)*(y+.5-b)/(d-b)+a: m[y,x]^=True
    return m
def star(cx,cy,r): return np.sqrt(np.abs(X+.5-cx))+np.sqrt(np.abs(Y+.5-cy))<=math.sqrt(r)
def put(a,m,c,v,rim=.18):
    v=np.broadcast_to(np.asarray(v,float),(16,16)).copy(); q=np.pad(m,1)
    v[m&~q[:-2,1:-1]]+=rim; v[m&~q[1:-1,:-2]]+=rim*.6; v[m&~q[2:,1:-1]]-=rim*1.4; v[m&~q[1:-1,2:]]-=rim*1.2
    a[m,:3]=ramp(c,v)[m]; a[m,3]=255; return a
def new(): return np.zeros((16,16,4))
def dot(a,x,y,c,k=1.): a[y,x]=(*(np.array(c,float)*(1-k)+255*k),255)
# a low round heap, as the game draws its own dusts; drawn by hand, 1 is the darkest shade and 5 the lightest
HEAP="""
................
................
................
......444.......
....4543343.....
...454344332....
..34443533232...
..453434432321..
.3443243343221..
.44343432332121.
.34234323223211.
..233432322121..
...2232212211...
.....212111.....
................
................""".split()
def dust(n,c):
    r=seed('dust',n); a=new(); flip=r.rand()<.5
    for y,row in enumerate(HEAP):
        for x,ch in enumerate(row[::-1] if flip else row):
            if ch!='.': a[y,x]=(*ramp(c,min(1,max(0,(int(ch)-1)/4*.86+.07+(r.rand()-.5)*.3))),255)
    return a
def plate(c):
    a=put(new(),poly((4,1),(12,1),(15,4),(15,12),(12,15),(4,15),(1,12),(1,4)),c,.58-(X+Y-15)*.012,.2); s=star(8,8,7.6); sh=np.roll(s,(1,1),(0,1))&~s; a[sh,:3]=ramp(c,.3); a[s,:3]=ramp(c,.86)
    for x,y in((3,3),(12,3),(3,12),(12,12)): a[y,x,:3]=ramp(c,.2)
    return a
def wire(c):   # a coil seen from above, one end sticking out
    a=new(); d=np.hypot(X+.5-7.5,Y+.5-8.5); m=(d<=6.6)&(d>=2.3); put(a,m,c,.5-(X+Y-16)*.02,.2); g=m&((np.abs(d-3.7)<.42)|(np.abs(d-5.2)<.42)); a[g,:3]=ramp(c,.2)
    for x,y in((13,5),(14,4),(14,3),(13,2)): a[y,x]=(*ramp(c,.72),255)
    dot(a,14,3,c,.7); dot(a,4,5,c,.7); return a
def silicon(c):  # a thin round slice with little fields and a star of light
    a=put(new(),np.hypot(X+.5-8,Y+.5-8)<=6.9,c,.5-(X+Y-15)*.02,.2); g=(np.hypot(X+.5-8,Y+.5-8)<=5.8)&((X%4==0)|(Y%4==0)); a[g,:3]=ramp(c,.24); s=star(6,6,4); a[s,:3]=ramp((150,190,250),.95); return a
def block(n,c):
    r=seed('block',n); v=.5+(r.rand(16,16)-.5)*(.1 if n=='silicon_block' else .34); v[0]+=.2; v[:,0]+=.14; v[15]-=.24; v[:,15]-=.2; f=((X==2)|(X==13)|(Y==2)|(Y==13))&(X>=2)&(X<=13)&(Y>=2)&(Y<=13); v[f]-=.18; s=star(8,8,8.5); v[np.roll(s,(1,1),(0,1))&~s]-=.24; v[s]=.84
    a=new(); a[...,:3]=ramp(c,v); a[...,3]=255; return a
def tex(p,a): p=A+f'textures/{p}.png'; os.makedirs(os.path.dirname(p),exist_ok=True); Image.fromarray(np.clip(a,0,255).astype('uint8'),'RGBA').save(p,optimize=True)

def items():
    """every item of ours: name -> (picture, English, tags)"""
    I={n:(dust(n,c),e,[f'dusts/{t}' for t in g.split()]) for n,(e,c,g,_) in DUST.items()}
    I['obsidian_plate']=(plate((74,52,118)),'Obsidian Plate',['plates/obsidian']); I['silicon']=(silicon((96,100,132)),'Silicon',['silicon'])
    for m,c in WIRE.items(): I[m+'_wire']=(wire(c),m.title()+' Wire',[f'wires/{m}'])
    return I
def main():
    for d in(RES+'assets/',D): shutil.rmtree(d,ignore_errors=True)
    T={}; L={f'itemGroup.{ID}':'Star Links'}; tag=lambda k,t,*v:[T.setdefault((k,t),[]).append(x) for x in v]
    for n,(a,e,tags) in items().items():
        tex('item/'+n,a); js(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':f'{ID}:item/{n}'}}); L[f'item.{ID}.{n}']=e
        for t in tags:
            tag('item','c:'+t,f'{ID}:{n}')
            if '/' in t: tag('item','c:'+t.split('/')[0],'#c:'+t) if t!='dusts/coke' else None
    for n,(e,c,t,_) in BLOCK.items():
        tex('block/'+n,block(n,c)); js(A+f'models/block/{n}.json',{'parent':'minecraft:block/cube_all','textures':{'all':f'{ID}:block/{n}'}}); js(A+f'models/item/{n}.json',{'parent':f'{ID}:block/{n}'}); js(A+f'blockstates/{n}.json',{'variants':{'':{'model':f'{ID}:block/{n}'}}}); L[f'block.{ID}.{n}']=e
        for k in('item','block'): tag(k,f'c:storage_blocks/{t}',f'{ID}:{n}'); tag(k,'c:storage_blocks',f'#c:storage_blocks/{t}')
        tag('block','minecraft:mineable/pickaxe',f'{ID}:{n}')
        js(D+f'{ID}/loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{ID}:{n}'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}],'random_sequence':f'{ID}:blocks/{n}'})
    for t,v in MISSING.items():
        if t.startswith('storage'): tag('block','c:'+t,*({'id':x,'required':False} for x in v))
        tag('item','c:'+t,*({'id':x,'required':False} for x in v))
    # older names that some mods still ask for: painted planks, prismaglass, metro windows and two bees had no recipe without these
    for old,now in {**{f'{c}_dyes':f'dyes/{c}' for c in 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()},'glass':'glass_blocks','pollen':'pollens','dusts/niter':'dusts/saltpeter','storage_blocks/niter':'storage_blocks/saltpeter'}.items(): tag('item','c:'+old,{'id':'#c:'+now,'required':False})
    tag('block','c:storage_blocks/niter',{'id':'#c:storage_blocks/saltpeter','required':False})
    for (k,t),v in T.items(): n,p=t.split(':'); js(D+f'{n}/tags/{k}/{p}.json',{'values':v})
    js(D+'neoforge/data_maps/item/furnace_fuels.json',{'values':{f'{ID}:{n}':{'burn_time':v[3]} for n,v in {**DUST,**BLOCK}.items() if v[3]}}); js(A+'lang/en_us.json',L)
    # ---- Almost Unified: which version of a part every recipe gives
    import recipe_audit as ra
    w=ra.World([H+'/../stellarores-mod/src/main/resources/data',D]); base=json.load(open(CFG+'unification/materials.json',encoding='utf-8'))   # tools/next_pack.py writes it first
    pr=base['mod_priorities']=[m for m in base['mod_priorities'] if m!=ID]; pr.insert(pr.index('stellarores')+1,ID); base['tags']=[*(t for t in base['tags'] if t!='c:coal_coke'),'c:coal_coke']; base['ignored_items']=sorted({*base['ignored_items'],*KEEP})
    mats=set()
    for t in base['tags']:
        if '{material}' not in t: continue
        p=re.compile('^'+re.escape(t).replace(r'\{material\}',r'(\w+)')+'$')
        for x in w.T:
            m=p.match(x.lstrip('#'))
            if m and not m[1].startswith('raw_') and len({i.split(':')[0] for i in w.tag(m[0])})>1: mats.add(m[1])
    js(CFG+'unification/materials.json',base); js(CFG+'placeholders.json',{'material':sorted(mats-APART)})
    print(len(items()),'items,',len(BLOCK),'blocks,',len(T),'tags;',len(mats-APART),'materials share one version:',' '.join(sorted(mats-APART)))
if __name__=='__main__': main()
