"""Which items lose their recipe when the ATM team's mods and scripts are gone.
Reads the mods themselves and a dump of every recipe the pack loads now. Holds nothing of theirs.
  python tools/recipe_audit.py scan   read all jars (about a minute), keep the result
  python tools/recipe_audit.py        compare
"""
import zipfile,glob,re,sys,json,pickle,collections,io,os
from concurrent.futures import ProcessPoolExecutor
PACK=os.path.expanduser('~').replace('\\','/')+'/.starbore-pack/'; KEEP=os.environ.get('DW_AUDIT','audit.pkl')
ATM={'allthemodium','alltheores','allthecompressed','allthetweaks','allthewizardgear','allthearcanistgear','potionsmaster','atmcompat','alltheleaks','kubejstweaks','questslangsplitter','atm10','atm'}
THEIRS={'kubejs','allthemods','almostunified','atm','atm10'}|ATM
BASE=os.environ.get('DW_BASE','').split(';') if os.environ.get('DW_BASE') else []   # Minecraft's and NeoForge's own jars
def scan(f):
    R={}; T=collections.defaultdict(list); M=set(); X=set(); W=set()
    def one(z):
        for n in z.namelist():
            if n.endswith('.jar'):
                try: one(zipfile.ZipFile(io.BytesIO(z.read(n))))
                except Exception: pass
            elif n=='META-INF/neoforge.mods.toml': M.update(m for b in re.split(r'(?m)^\s*\[\[?',z.read(n).decode('utf-8','replace')) if b.startswith('mods]]') for m in re.findall(r'(?m)^\s*modId\s*=\s*["\']([\w-]+)["\']',b))
            elif n.endswith('.json') and n.startswith('data/'):
                q=re.match(r'data/([^/]+)/(loot_table|loot_modifiers|worldgen/configured_feature)/(.+)\.json$',n)
                if q:   # what drops or grows by itself; a block that only drops itself says nothing
                    own=f"{q[1]}:{q[3].split('/')[-1]}"; W.update(x for x in re.findall(r'"(?:name|Name|id|item|block)"\s*:\s*"([a-z0-9_.-]+:[a-z0-9_./-]+)"',z.read(n).decode('utf-8','replace')) if x!=own or q[2][0]=='w' or 'silk_touch' in n)
                m=re.match(r'data/([^/]+)/(recipe|tags/items?|tags/fluid)/(.+)\.json$',n)
                if not m: continue
                try: o=json.loads(z.read(n).decode('utf-8','replace'),strict=False)
                except Exception: continue
                if m[2]=='recipe': R[f'{m[1]}:{m[3]}']=o
                elif isinstance(o,dict): T[('f' if 'fluid' in m[2] else '')+f'{m[1]}:{m[3]}']+=[v if isinstance(v,str) else v.get('id','') for v in o.get('values',[])]
            elif n.startswith('assets/') and n.endswith('lang/en_us.json'):
                try: L=json.loads(z.read(n).decode('utf-8','replace'),strict=False)
                except Exception: continue
                for k in L:
                    q=re.match(r'(?:item|block)\.([\w-]+)\.([\w/.-]+)$',k)
                    if q and not re.search(r'\.(desc|tooltip|tip|info|lore|\d)',q[2]): X.add(f'{q[1]}:{q[2]}'.replace('.','/'))
    try: one(zipfile.ZipFile(f))
    except Exception as e: print(f,e)
    return f,M,R,dict(T),X,W
def scan_all():
    with ProcessPoolExecutor(8) as e: J=list(e.map(scan,glob.glob(PACK+'mods/*.jar')+BASE,chunksize=4))
    D=[json.loads(l) for l in open(PACK+'recipes_dump.jsonl',encoding='utf-8',errors='replace')]
    pickle.dump((J,D),open(KEEP,'wb')); print(len(J),'jars',sum(len(j[2]) for j in J),'recipes in them',len(D),'loaded now')
OUT=re.compile(r'result|output|product|secondar|byproduct|extra_drop|^drops$|^produces|^bonus',re.I); NOT=re.compile(r'conditions|^type$|^group$|^category$|components|^nbt$|^biome|^dimension|^sound|^entity|^research|^advancement|^stage',re.I)
ID=re.compile(r'^#?[a-z0-9_.-]+:[a-z0-9_./-]+$')
def refs(o,key='',out=False):
    """(needs, gives): needs is a list of any-of sets, gives a set"""
    N=[];G=set()
    if isinstance(o,str):
        if ID.match(o): (G.add(o) if out else N.append({o}))
    elif isinstance(o,dict):
        for k,v in o.items():
            if NOT.search(k): continue
            ou=out or bool(OUT.search(k)) and not re.search('input',k)
            if k in('tag','itemTag') and isinstance(v,str): v='#'+v.lstrip('#')
            if k in('fluid','fluid_tag','fluidTag','chemical','gas','infuse_type'): continue
            if 'fluid' in k.lower() and not isinstance(v,(int,float)): continue
            n,g=refs(v,k,ou); N+=n; G|=g
    elif isinstance(o,list):
        each=[refs(v,key,out) for v in o]
        for n,g in each: G|=g
        if key in('ingredient','input','item','items','base','addition','template','children','value','values') or (key and len(key)==1):   # any of these
            u=set().union(*[s for n,_ in each for s in n]) if each else set()
            if u: N.append(u)
        else:
            for n,_ in each: N+=n
    return N,G
class World:
    def __init__(w,extra=()):
        J,D=pickle.load(open(KEEP,'rb')); w.D=D; w.now={d['id']:d for d in D}; w.mods=set(); w.R={}; w.T=collections.defaultdict(list); w.items=set()
        w.jar={}; w.wild=set(); w.full=collections.defaultdict(list)
        for f,M,R,T,X,W in J:
            for k,v in T.items(): w.full[k]+=v
            if M&ATM: continue
            w.wild|=W
            w.mods|=M; w.items|=X
            for k,v in R.items(): w.jar[k]=v
            for k,v in T.items(): w.T[k]+=v
        for root in extra:
            for p in glob.glob(root+'/**/*.json',recursive=True):
                q=p.replace('\\','/')[len(root.rstrip('/'))+1:]; m=re.match(r'([^/]+)/(recipe|tags/items?)/(.+)\.json$',q)
                if not m: continue
                o=json.load(open(p,encoding='utf-8'))
                if m[2]=='recipe': w.jar[f'{m[1]}:{m[3]}']=o; w.mods.add(m[1])
                else: w.T[f'{m[1]}:{m[3]}']+=[v if isinstance(v,str) else v['id'] for v in o['values']]
        w.mods|={'minecraft','neoforge','c','starlinks'}; w._t={}
        w.after={k:v for k,v in w.jar.items() if k.split(':')[0] not in ATM and w.on(k,v)}
        w.made=0
        for d in D:   # written by the mods while the game starts, so not in any jar
            if d['id'] not in w.jar and d['id'].split(':')[0] not in THEIRS and ':kjs/' not in d['id']:   # kjs: from a script
                w.after[d['id']]=json.loads(re.sub(r'alltheores:',r'stellarores:',json.dumps(d['r']))); w.made+=1
    def tag(w,t,seen=()):
        t=t.lstrip('#')
        if t in w._t: return w._t[t]
        s=set()
        for v in w.T.get(t,[]):
            if v.startswith('#'):
                if v not in seen: s|=w.tag(v,seen+(v,))
            elif v.split(':')[0] in w.mods and v.split(':')[0] not in ATM: s.add(v)
        w._t[t]=s; return s
    def was(w,t):   # did the tag hold any item while ATM's mods were in?
        t=t.lstrip('#'); return any(not v.startswith('#') or v!='#'+t and w.was(v) for v in w.full.get(t,[]))
    def lost(w,s):  # this need could be met before and can't be now
        return not w.opt(s) and any(w.was(x) if x[0]=='#' else x.split(':')[0] in ATM for x in s)
    def on(w,k,o):
        c=o.get('neoforge:conditions') if isinstance(o,dict) else None
        def one(c):
            t=c.get('type','').split(':')[-1]
            if t=='mod_loaded': return c.get('modid',c.get('mod')) in w.mods
            if t=='not': return not one(c['value'])
            if t in('and','or'): return (all if t=='and' else any)(one(x) for x in c.get('values',c.get('conditions',[])))
            if t=='item_exists': return c['item'].split(':')[0] in w.mods
            if t=='tag_empty': return not w.tag(c['tag'])
            if t=='false': return False
            if t=='true': return True
            return k in w.now
        try: return all(one(x) for x in c) if isinstance(c,list) else True
        except Exception: return k in w.now
    def opt(w,s):
        r=set()
        for x in s: r|=w.tag(x) if x[0]=='#' else {x} if x.split(':')[0] in w.mods else set()
        return r
# ---- two recipes for one grid
def items_of(w,v):
    if isinstance(v,list): return frozenset().union(*(items_of(w,x) for x in v)) if v else frozenset()
    if isinstance(v,str): return frozenset(w.opt({v}))
    if not isinstance(v,dict): return frozenset()
    if v.get('type')=='neoforge:difference': return items_of(w,v['base'])-items_of(w,v['subtracted'])
    if v.get('type')=='neoforge:compound': return items_of(w,v.get('children',v.get('ingredients',[])))
    if 'type' in v: return frozenset()       # items with special data can't be judged here
    if 'tag' in v: return frozenset(w.opt({'#'+v['tag']}))
    return frozenset(w.opt({v['item']})) if isinstance(v.get('item'),str) else frozenset()
def grid(w,r):
    """(width or 0 when the place doesn't matter, what may lie in each slot, None for an empty one)"""
    t=r.get('type','').split(':')[-1] if isinstance(r,dict) else ''
    if t in('crafting_shaped','shaped') and 'pattern' in r:
        P=r['pattern']; W=max(map(len,P)); P=[p.ljust(W) for p in P]
        while P and not P[0].strip(): P=P[1:]
        while P and not P[-1].strip(): P=P[:-1]
        while P and all(p[0]==' ' for p in P): P=[p[1:] for p in P]
        while P and all(p[-1]==' ' for p in P): P=[p[:-1] for p in P]
        if not P: return
        K={c:items_of(w,v) for c,v in r.get('key',{}).items()}
        s=[None if c==' ' else K.get(c,frozenset()) for p in P for c in p]; W=len(P[0])
    elif t in('crafting_shapeless','shapeless') and 'ingredients' in r: s=[items_of(w,x) for x in r['ingredients']]; W=0
    else: return
    return None if any(x is not None and not x for x in s) else (W,s)
def fits(a,b):   # can one set of items fill both, wherever each lies?
    used=[0]*len(b)
    def go(i):
        if i==len(a): return True
        for j in range(len(b)):
            if not used[j] and a[i]&b[j]:
                used[j]=1
                if go(i+1): return True
                used[j]=0
        return False
    return go(0)
def result(r):
    x=r.get('result',{}); return x.get('id',x.get('item')) if isinstance(x,dict) else x
def clash(a,b):
    (W,s),(V,t)=a,b
    if W and V:
        if W!=V or len(s)!=len(t): return False
        m=[x for i in range(0,len(t),V) for x in reversed(t[i:i+V])]
        return any(all((x is None)==(y is None) and (x is None or x&y) for x,y in zip(s,q)) for q in (t,m))
    return fits([x for x in s if x is not None],[x for x in t if x is not None])
def clashes(w,R,only=None):
    """pairs that one grid of items could mean; with `only`, just the pairs these recipes are part of"""
    G={k:g for k,r in R.items() if (g:=grid(w,r))}; idx=collections.defaultdict(set)
    shape={k:(W,len(s)) if W else ('any',len(s)) for k,(W,s) in G.items()}; loose={k:('any',sum(x is not None for x in s)) for k,(W,s) in G.items()}
    for k,(W,s) in G.items():
        for h in {shape[k],('all',loose[k][1])}:
            for x in s:
                for i in x or (): idx[(h,i)].add(k)
    F=set()
    for k in (G if only is None else [k for k in only if k in G]):
        W,s=G[k]
        for h in ({shape[k],loose[k]} if W else {('all',loose[k][1])}):   # shaped against the same shape and against loose ones; loose against all
            if W==0 and only is None: h=shape[k]
            x=min((x for x in s if x),key=lambda x:sum(len(idx[(h,i)]) for i in x))
            for z in set().union(*(idx[(h,i)] for i in x)):
                q=(min(k,z),max(k,z))
                if z!=k and q not in F and result(R[k])!=result(R[z]) and clash(G[k],G[z]): F.add(q)
    return F
if __name__=='__main__':
    if sys.argv[1:]==['scan']: scan_all(); sys.exit()
    w=World([a for a in sys.argv[1:] if os.path.isdir(a)])
    print('jar recipes that count',len(w.after)-w.made,'made at start',w.made)
    P={}; made=collections.defaultdict(set); need={}
    for k,r in w.after.items():
        n,g=refs({x:y for x,y in r.items()} if isinstance(r,dict) else r)
        d=w.now.get(k)
        if d and d.get('out') and ':' in d['out']: g=g|{d['out'].split()[0]}
        need[k]=n; P[k]=g
        for x in g:
            for y in (w.tag(x) if x[0]=='#' else [x]): made[y].add(k)
    now=collections.defaultdict(set)
    for d in w.D:
        g=refs(d['r'])[1] if isinstance(d.get('r'),dict) else set()
        if d.get('out') and ':' in d['out']: g.add(d['out'].split()[0])
        for x in g:
            if x[0]!='#': now[x].add(d['id'])
    ok=lambda i:i.split(':')[0] in w.mods and i.split(':')[0] not in ATM and (i in w.items or i.split(':')[0]=='minecraft')
    # what can still be reached: start from everything that never had a recipe, lose what loses all its recipes, repeat
    gone={i for i in now if ok(i) and i not in w.wild and not made.get(i)}; first=set(gone); why={}
    bad=dead={k for k,n in need.items() if any(w.lost(s) for s in n)}
    while 1:
        b={k for k,n in need.items() if k in dead or any((o:=w.opt(s)) and o<=gone for s in n)}
        new={i for i in now if ok(i) and i not in gone and i not in w.wild and made[i]<=b}
        bad=b
        if not new: break
        for i in new: why[i]=next(iter(made[i]))
        gone|=new
    json.dump(dict(first=sorted(first),chain={i:why[i] for i in sorted(gone-first)}),open('/dev/null' if 0 else os.environ.get('DW_OUT','left.json'),'w'),indent=1)
    c=lambda S:collections.Counter(i.split(':')[0] for i in S).most_common(60)
    print('no recipe at all:',len(first),c(first)); print('recipe left, but something in it is gone:',len(gone-first),c(gone-first))
