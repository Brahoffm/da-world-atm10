"""Checks that every text, texture, model and item Star Touched uses exists. From the repo folder: python startouched-mod/check.py"""
import json,glob,re,os
R='startouched-mod/src/main/resources/'; A=R+'assets/startouched/'; L=json.load(open(A+'lang/en_us.json',encoding='utf8')); bad=[]
src='\n'.join(open(f,encoding='utf8').read() for f in glob.glob('startouched-mod/src/main/java/**/*.java',recursive=True))
keys=set(re.findall(r'\btr\("([a-z0-9_.]+)"',src)); bad+=[('text',k) for k in keys if not k.endswith('.') and 'startouched.'+k not in L]
pre={k for k in keys if k.endswith('.')}; bad+=[('texts',k) for k in pre if not any(x.startswith('startouched.'+k) for x in L)]
for v in re.findall(r'enum Say \{([^}]*)\}',src)[0].split(','): bad+=[('say',v)] if 'startouched.forge.say.'+v.strip().lower() not in L else []
for v in re.findall(r'enum Rite \{([^}]*)\}',src)[0].split(','): bad+=[('rite',v)] if v.strip()!='NOT_YET' and 'startouched.rite.'+v.strip().lower() not in L else []
for k in ['0.1','0.2','0.3','1','2','3','4','5','6',*('thanks.%d'%i for i in range(1,6)),'ask.ship','ask.forge','ask.powers','ask.way']: bad+=[('talk',k)] if 'startouched.say.'+k not in L else []
def tex(t): m,p=t.split(':') if ':' in t else ('minecraft',t); return m!='startouched' or os.path.exists(A+f'textures/{p}.png')
def mod(t): m,p=t.split(':') if ':' in t else ('minecraft',t); return m!='startouched' or os.path.exists(A+f'models/{p}.json')
n=0
for f in glob.glob(A+'models/**/*.json',recursive=True):
    d=json.load(open(f)); n+=1; bad+=[(f,t) for t in d.get('textures',{}).values() if not tex(t)]; bad+=[(f,d['parent'])] if 'parent' in d and not mod(d['parent']) else []; bad+=[(f,o['model']) for o in d.get('overrides',[]) if not mod(o['model'])]
    for e in d.get('elements',[]):
        for v in e['from']+e['to']: bad+=[(f,'outside',v)] if not -16<=v<=32 else []
        for q in e['faces'].values(): bad+=[(f,q['texture'])] if q['texture'][1:] not in d['textures'] else []
for f in glob.glob(A+'blockstates/*.json'): bad+=[(f,v['model']) for v in json.load(open(f))['variants'].values() if not mod(v['model'])]
for f in re.findall(r'rl\("((?:textures|geo|animations)/[^"]+\.(?:png|json))"\)',src): bad+=[('file',f)] if not os.path.exists(A+f) else []
MODS={'ironstar':'ironstar-mod','starwrought':'machines-mod','dwquests':'mod','startouched':'startouched-mod','starhold':'starhold-mod'}; IT=set()
for m,f in MODS.items(): IT|={f'{k.split(".")[1]}:{k.split(".")[2]}' for k in json.load(open(f'{f}/src/main/resources/assets/{m}/lang/en_us.json',encoding='utf8')) if k.split('.')[0] in('item','block') and len(k.split('.'))==3}
def ids(x):
    if isinstance(x,dict): return [i for v in x.values() for i in ids(v)]
    if isinstance(x,list): return [i for v in x for i in ids(v)]
    return [x] if isinstance(x,str) and re.fullmatch(r'(ironstar|starwrought|dwquests|starhold):[a-z_0-9]+',x) else []
for f in glob.glob(R+'data/**/recipe/**/*.json',recursive=True)+[A+'guide.json']+glob.glob(R+'data/startouched/tags/item/*.json')+glob.glob(R+'data/startouched/advancement/*.json'): bad+=[(f,i) for i in ids(json.load(open(f,encoding='utf8'))) if i not in IT]
import gzip,struct
b=gzip.open(R+'ship.bin').read(); p=1; pal=[]
for _ in range(b[0]): k=struct.unpack('>H',b[p:p+2])[0]; pal.append(b[p+2:p+2+k].decode()); p+=2+k
for q in pal: bad+=[('ship',q)] if not any(i.startswith('minecraft:') or i in IT for i in q.split('|')) else []
txt=' '.join(L.values()).lower(); bad+=[('names another mod',w) for w in ('mekanism','immersive','tetra','silent gear','apotheosis','allthemod','atm') if re.search(r'\b'+w,txt)]
print(n,'models,',len(keys),'text keys, ship made of',len(pal),'blocks; problems:',bad or 'none')
