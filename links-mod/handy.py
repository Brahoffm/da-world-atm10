"""Star Links: the handy recipes, extra ways to make things that already have a recipe. Made by rules from what each mod itself says (its crops, planks, tools, ores), so a new tree or crop gets its recipe when gen.py runs again.
A machine that already takes something is left alone. handy(w,U,R) gives {recipe id: recipe}; R are the crafting recipes, U says which mod's version of a part we give."""
import re,json,glob,os,zipfile,collections
from recipe_audit import refs,result,ATM,PACK
COLOUR='white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
def ing(x): return {'tag':x[1:]} if x[0]=='#' else {'item':x}
def st(x,n=1): return {'id':x,'count':n}
short=lambda x:x.lstrip('#').replace('c:','').replace(':','/').replace('/','_')

def crops(w):
    """what a grown crop drops, out of the mods' own loot tables: seed -> (block, harvest)"""
    C={}; known=set(w.items)
    for d in w.D: known|={i for i in re.findall(r'"(\w+:\w+)"',json.dumps(d['r'])) if re.search('seed|fresh_',i)}   # not every item has a name in the mod's files
    for f in sorted(glob.glob(PACK+'mods/*.jar')):
        z=zipfile.ZipFile(f)
        for n in z.namelist():
            m=re.match(r'data/(\w+)/loot_table/blocks/(\w+)\.json$',n)
            if not m or m[1] in ATM or m[1] not in w.mods or m[1]=='minecraft': continue
            t=z.read(n).decode('utf-8','replace')
            if '"age"' not in t or not re.search(r'crop|plant',m[2]) or re.search('wild|stem|bush|sapling|leaves',m[2]): continue
            try: o=json.loads(t)
            except ValueError: continue
            I=[]
            def walk(v):
                if isinstance(v,list): [walk(x) for x in v]
                elif isinstance(v,dict):
                    if v.get('type','').endswith(':item') and 'name' in v and v['name'] not in I: I.append(v['name'])
                    [walk(x) for x in v.values()]
            walk(o); I=[i for i in I if i in known]; seed=[i for i in I if 'seed' in i.split(':')[1]]; rest=[i for i in I if i not in seed]
            if m[1]=='pamhc2crops':                        # there even a harvest may be called seed: mustardseedsitem grows from mustardseedsseeditem
                seed=[i for i in I if i.endswith('seeditem')]; rest=[i for i in I if i not in seed]
            base=re.sub(r'^pam|_?(crop|plant)s?$','',m[2])
            if not seed: seed=[i for i in (f'{m[1]}:{base}{e}' for e in('_seeds','_seed','seeditem','_seeditem')) if i in known][:1]      # some crops only drop their harvest
            if not rest: rest=[i for i in (f'{m[1]}:fresh_{base}',f'{m[1]}:{base}') if i in known][:1]
            if len(rest)>1: rest=[i for i in rest if base in i.split(':')[1]][:1]
            if len(seed)==1 and len(rest)==1: C[seed[0]]=(f'{m[1]}:{m[2]}',rest[0])
            elif os.environ.get('DW_SHOW'): print('  no seed and harvest:',m[1],m[2],I)
    return C

def handy(w,U,R):
    F={}; all_=w.after; mods=w.mods
    def put(k,r): k='starlinks:handy/'+k; assert k not in F,k; F[k]=r
    def pick(t):    # the version of a tagged part that we give
        v=sorted(w.tag(t)); 
        for i in v:
            if i in U: return U[i]
        return next((i for i in v if i.split(':')[0] in('minecraft','starlinks','stellarores')),v[0] if v else None)
    # what each machine takes and gives already
    took=collections.defaultdict(set); gave=collections.defaultdict(set)
    for r in all_.values():
        if not r: continue
        t=r.get('type'); a,b=refs(r)
        for s in a: took[t]|=w.opt(s)
        for x in b: gave[t]|={U.get(i,i) for i in (w.tag(x) if x[0]=='#' else [x])}
    free=lambda t,x:not took[t]&w.opt({x})

    # ---- planks: every log a mod can turn into planks by hand gives six in a saw
    for k,r in sorted(R.items()):
        o=result(r) if r else None; P=r.get('ingredients') if r else None
        if not o or not o.endswith(('planks','_plank')) or not isinstance(P,list) or len(P)!=1 or not isinstance(P[0],dict): continue
        x='#'+P[0]['tag'] if 'tag' in P[0] else P[0].get('item'); 
        if not x or not w.opt({x}) or not re.search(r'log|stem|wood|hyphae|trunk|bundle|cap',x) or r['result'].get('count',1)!=4: continue
        n=short(o)
        if free('mekanism:sawing',x) and 'starlinks:handy/sawing/'+n not in F: put('sawing/'+n,{'type':'mekanism:sawing','input':{**ing(x),'count':1},'main_output':st(o,6),'secondary_output':st('starlinks:sawdust'),'secondary_chance':.25})
        if free('productivetrees:sawmill',x) and 'starlinks:handy/sawmill/'+n not in F: put('sawmill/'+n,{'type':'productivetrees:sawmill','input':ing(x),'output':st(o,6),'secondary':st('starlinks:sawdust',2),'tertiary':{}})
    # ---- crops: grown in the garden cloche and the planting station, seeds for sale
    for seed,(block,food) in sorted(crops(w).items()):
        n=short(seed)
        if free('immersiveengineering:cloche',seed): put('cloche/'+n,{'type':'immersiveengineering:cloche','input':ing(seed),'soil':ing('minecraft:dirt'),'time':800,'render':{'type':'immersiveengineering:crop','block':block},'results':[st(food,2),{'output':{'id':seed},'chance':.25}]})
        if free('mekmm:planting',seed): put('planting/'+n,{'type':'mekmm:planting','item_input':{**ing(seed),'count':1},'chemical_input':{'chemical':'mekmm:nutrient_solution','amount':1},'main_output':st(food,3),'secondary_output':st(seed),'secondary_chance':1.0,'per_tick_usage':True})
        if U.get(seed,seed) not in gave['farmingforblockheads:market']: put('market/'+n,{'type':'farmingforblockheads:market','category':'farmingforblockheads:seeds','preset':'minecraft:seeds','result':{'item':seed}})
    trees=[(i[:-8],i) for i in sorted(w.items) if i.endswith('_sapling') and i.split(':')[0] in mods and not re.search('potted|dead_|magic|dark_forest',i)]
    for t,s in trees:
        if s not in gave['farmingforblockheads:market'] and s.split(':')[0] in('herbsandharvest','regions_unexplored','biomeswevegone','sushigocrafting'): put('market/'+short(s),{'type':'farmingforblockheads:market','category':'farmingforblockheads:saplings','preset':'minecraft:saplings','result':{'item':s}})
    # ---- old gear: the salvager gives back the metal, gems, leather and sticks that went in
    made=collections.defaultdict(list); other=set()
    for r in all_.values():
        if not r: continue
        if r.get('type') in('minecraft:crafting_shaped','crafting_shaped','minecraft:crafting_shapeless') and result(r): made[result(r)].append(r)
        else: other|={x for x in refs(r)[1] if x[0]!='#'}
    GEAR=re.compile(r'_(sword|pickaxe|axe|shovel|hoe|paxel|helmet|chestplate|leggings|boots|shears|mace|spear|knife|hammer|sickle|bow)$'); BACK=re.compile(r'^#?(c:(ingots|gems)/\w+|c:rods/wooden|minecraft:(diamond|emerald|leather|stick|\w+_ingot|lapis_lazuli|string)|\w+:(ingot_\w+|\w+_ingot))$')
    for i,L in sorted(made.items()):
        if len(L)!=1 or i in other or i.split(':')[0] in('silentgear','mahoutsukai') or not GEAR.search(i) or not free('silentgear:salvaging',i) or 'pattern' not in L[0] or L[0]['result'].get('count',1)!=1: continue
        n=collections.Counter(c for row in L[0]['pattern'] for c in row if c!=' '); back=collections.Counter()
        for c,k in n.items():
            v=L[0]['key'].get(c); x=('#'+v['tag'] if 'tag' in v else v.get('item')) if isinstance(v,dict) else None
            if x and BACK.match(x): 
                g=pick(x) if x[0]=='#' else U.get(x,x)
                if x=='#c:rods/wooden': g='minecraft:stick'
                if g: back[g]+=k
        if any(g!='minecraft:stick' for g in back): put('salvage/'+short(i),{'type':'silentgear:salvaging','ingredient':ing(i),'results':[st(g,k) for g,k in sorted(back.items(),key=lambda x:-x[1])]})
    # ---- crushers: what one machine can crush, the others can too
    MACHINE=dict(
     sag_mill=('enderio:sag_milling',lambda x,o,n,k:{'input':ing(x),'outputs':[{'item':st(o,n)}],'energy':2400,**({'bonus':'none'} if k!='ore' else {})}),
     aa_crusher=('actuallyadditions:crushing',lambda x,o,n,k:{'ingredient':ing(x),'result':[{'result':st(o,n)}]}),
     ie_crusher=('immersiveengineering:crusher',lambda x,o,n,k:{'input':ing(x),'result':st(o,n),'secondaries':[],'energy':3200}),
     pulverizer=('oritech:pulverizer',lambda x,o,n,k:{'ingredients':[ing(x)],'results':[st(o,n)],'time':100}),
     macerator=('modern_industrialization:macerator',lambda x,o,n,k:{'eu':2,'duration':200,'item_inputs':[{**ing(x),'amount':1}],'item_outputs':[{'item':o,'amount':n}]}),
     crushing_wheels=('create:crushing',lambda x,o,n,k:{'ingredients':[ing(x)],'processing_time':250,'results':[st(o,n)]}),
     spirit_crusher=('occultism:crushing',lambda x,o,n,k:{'ingredient':ing(x),'result':{'type':'occultism:item',**st(o,n)},**({} if k=='ore' else {'ignore_crushing_multiplier':True})}))
    CRUSH={k:v for k,v in MACHINE.items()}
    mek=lambda x,o,n:{'input':{**ing(x),'count':1},'output':st(o,n)}; squeeze=lambda x,o,n:{'input_item':ing(x),'output_items':[{'item':st(o,n)}],'duration':40}
    def crush(x,o,n,kind,mode):
        for m,(t,f) in CRUSH.items():
            if free(t,x): put(f'{m}/{short(x)}',{'type':t,**f(x,o,n,kind)})
        if mode and free('mekanism:'+mode,x): put(f'mek_{mode}/{short(x)}',{'type':'mekanism:'+mode,**mek(x,o,n)})
        if kind=='ore' and free('integrateddynamics:mechanical_squeezer',x): put(f'squeezer/{short(x)}',{'type':'integrateddynamics:mechanical_squeezer',**squeeze(x,o,n)})
    mats=sorted({t.split('/')[1] for t in w.T if re.match(r'c:(ingots|gems|ores)/\w+$',t)})
    ODD={'plutonium','blutonium','brass_like','all_metal','ludicrite','netherite_scrap','prismarine'}   # prismarine: crystals and shards crush into each other
    for m in mats:
        d=pick(f'c:dusts/{m}'); 
        if m in ODD: continue
        if d and w.tag(f'c:dusts/{m}'):
            for k in('ingots','gems'):
                if w.tag(f'c:{k}/{m}') and d not in w.tag(f'c:{k}/{m}'): crush(f'#c:{k}/{m}',d,1,'dust','crushing')
        v=w.tag(f'c:ores/{m}'); raw=pick(f'c:raw_materials/{m}'); gem=pick(f'c:gems/{m}')
        if v and raw: crush(f'#c:ores/{m}',raw,2,'ore',None)
        elif v and gem: crush(f'#c:ores/{m}',gem,3,'ore','enriching')
    for x,o,n in (('mysticalagriculture_inferium','mysticalagriculture:inferium_essence',3),('mysticalagriculture_prosperity','mysticalagriculture:prosperity_shard',3),('powah_uraninite_poor','powah:uraninite_raw',2),('powah_uraninite_regular','powah:uraninite_raw',4),('powah_uraninite_dense','powah:uraninite_raw',6),
                  *((f'xycraft_xychorium_{c}',f'xycraft_world:xychorium_gem_{c}',4) for c in('red','green','blue','dark','light'))):
        x='#c:ores/'+x.split('_',1)[1]
        if w.opt({x}) and 'starlinks:handy/sag_mill/'+short(x) not in F: crush(x,o,n,'ore','enriching')
    for x,o in (('ae2:sky_stone_block','ae2:sky_dust'),('ae2:fluix_crystal','ae2:fluix_dust'),('ae2:certus_quartz_crystal','ae2:certus_quartz_dust'),('#c:ender_pearls','starlinks:ender_dust'),('minecraft:coal','starlinks:coal_dust'),('minecraft:charcoal','starlinks:charcoal_dust'),('#c:coal_coke','starlinks:coke_dust'),
                *((f'draconicevolution:{a}draconium_ingot',f'draconicevolution:{a}draconium_dust') for a in('','awakened_'))):
        if w.opt({x}) and not (x.startswith('draconic') and any(f'starlinks:handy/{m}/ingots_{x.split(":")[1][:-6]}' in F for m in CRUSH)):
            crush(x,o,1,'dust','crushing')
    crush('#c:obsidians/normal' if w.tag('c:obsidians/normal') else 'minecraft:obsidian','starlinks:obsidian_dust',4,'dust','crushing')
    # ---- by hand: the hammer of Stellar Ores beats our own parts
    def hand(n,o,k,*x): put('hand/'+n,{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[ing(i) for i in x],'result':st(o,k)})
    hammer='#stellarores:hammers'
    for x,o,k in (('minecraft:coal','coal_dust',1),('minecraft:charcoal','charcoal_dust',1),('#c:coal_coke','coke_dust',1),('minecraft:obsidian','obsidian_dust',2),('#c:gems/emerald','emerald_dust',1),('#c:gems/lapis','lapis_dust',1),('minecraft:quartz','quartz_dust',1),('#c:ender_pearls','ender_dust',1),('#minecraft:logs','sawdust',2)): hand(o,'starlinks:'+o,k,hammer,x)
    hand('obsidian_plate','starlinks:obsidian_plate',1,hammer,'minecraft:obsidian','minecraft:obsidian')
    for m in 'copper electrum aluminum gold iron lead steel'.split(): hand(m+'_wire',f'starlinks:{m}_wire',1,hammer,f'#c:rods/{m}')
    for b,p,back in(('silicon_block','#c:silicon','starlinks:silicon'),('charcoal_block','minecraft:charcoal','minecraft:charcoal')):
        put('hand/'+b,{'type':'minecraft:crafting_shaped','category':'building','pattern':['xxx']*3,'key':{'x':ing(p)},'result':st('starlinks:'+b)}); hand(b+'_back',back,9,'starlinks:'+b)
    # ---- charging: what the energizing orb can do with one, it can do with up to six at once
    one=[(k,r) for k,r in sorted(all_.items()) if r and r.get('type')=='powah:energizing' and len(r.get('ingredients',[]))==1 and not k.startswith('productivebees') and r['result'].get('count',1)*6<=64]
    CH=[('certus','#c:gems/certus_quartz','ae2:charged_certus_quartz_crystal',1,8000),('redstone','minecraft:redstone','appflux:charged_redstone',1,8000),('redstone_block','#c:storage_blocks/redstone','appflux:charged_redstone_block',1,72000),('uraninite','#c:ingots/uranium','powah:uraninite',1,60000),('uraninite_block','#c:storage_blocks/uranium','powah:uraninite_block',1,540000),('uraninite_raw','#c:raw_materials/uraninite','powah:uraninite',1,40000),('blaze_block','#c:storage_blocks/blaze_rod','powah:blazing_crystal_block',1,900000)]
    for n,x,o,c,e in CH:
        if w.opt({x}) and free('powah:energizing',x):
            for k in range(1,7): put(f'charge/{n}_{k}',{'type':'powah:energizing','energy':e*k,'ingredients':[ing(x)]*k,'result':st(o,c*k)})
    for i,r in one:
        for k in range(2,7): put(f'charge/{short(i)}_{k}',{'type':'powah:energizing','energy':r['energy']*k,'ingredients':r['ingredients']*k,'result':st(r['result']['id'],r['result'].get('count',1)*k)})
    # ---- processors: what the inscriber prints and presses, two bigger machines can as well
    for k,r in sorted(all_.items()):
        if not r or r.get('type')!='ae2:inscriber': continue
        o=result(r); P=r['ingredients']; A=lambda v,p=None:{**v,'amount':1,**({'probability':0.0} if p==0 else {})}
        if not o or o.endswith('_press') or not all(isinstance(v,dict) and ('item' in v or 'tag' in v) for v in P.values()): continue
        if r['mode']=='inscribe' and 'top' in P and 'bottom' not in P and P['top'].get('item','').endswith('_press') and o not in gave['modern_industrialization:packer']: put('print/'+short(o),{'type':'modern_industrialization:packer','eu':8,'duration':200,'item_inputs':[A(P['middle']),A(P['top'],0)],'item_outputs':[{'item':o,'amount':1}]})
        if r['mode']=='press' and len(P)==3 and o not in gave['modern_industrialization:assembler']: put('press/'+short(o),{'type':'modern_industrialization:assembler','eu':8,'duration':200,'item_inputs':[A(P[x]) for x in('top','middle','bottom')],'item_outputs':[{'item':o,'amount':1}]})
    # ---- colours: the dyes that only one mod brings follow the same rules as the sixteen others
    for d in sorted(i for i in w.items if re.match(r'dyenamics:\w+_dye$',i)):
        n=d.split(':')[1]
        put('dye_mixer/'+n,{'type':'modern_industrialization:mixer','eu':2,'duration':200,'fluid_inputs':[{'fluid':'modern_industrialization:synthetic_oil','amount':100}],'item_inputs':[{'item':d,'amount':1,'probability':0.0}],'item_outputs':[{'item':d,'amount':1}]})
        hand('dye_'+n[:-4],d,3,'occultism:otherflower',d)
    for i in sorted(w.items|{f'minecraft:{c}_concrete' for c in COLOUR}):
        m=re.match(r'(minecraft|dyenamics):(\w+)_concrete$',i)
        if m: put('concrete/'+short(i),{'type':'minecraft:crafting_shaped','category':'building','pattern':['ppp','pwp','ppp'],'key':{'p':ing(i+'_powder'),'w':ing('minecraft:water_bucket')},'result':st(i,8)})
    # ---- network cables: four thin ones are one thick one, in every colour
    for c in['fluix',*COLOUR]:
        for k in('covered','smart'):
            thin,thick=f'ae2:{c}_{k}_cable',f'ae2:{c}_{k}_dense_cable'; have=[r for r in R.values() if r and result(r)==thick and str(r.get('ingredients')).count(thin)==4]
            if not have: hand(f'cable_{c}_{k}',thick,1,*[thin]*4)
            hand(f'cable_{c}_{k}_back',thin,4,thick)
    # ---- the same storage disk in two mods: empty ones swap one for one
    empty=lambda x:{'type':'neoforge:components','items':x,'components':{},'strict':True}
    for i in sorted(w.items):
        m=re.match(r'extradisks:(\d+[kb])_(item|fluid)_storage_(part|disk|block)$',i)
        o=f"extrastorage:{'storagepart' if m[3]=='part' else m[3]}_{m[1]}{'_fluid' if m[2]=='fluid' else ''}" if m else ''
        if o in w.items:
            for a,b in((i,o),(o,i)): put('disk/'+short(a),{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[ing(a) if m[3]=='part' else empty(a)],'result':st(b)})
    # ---- clear what a part remembers, so that it stacks again
    for i in sorted(w.items):
        if re.match(r'powah:energizing_rod_\w+$|envirotech:\w+_void_miner_ccu$|envirocore:(flash_memory|laser_lens_holder)$|draconicevolution:(\w+_io_crystal|\w+_relay_crystal|\w*crafting_injector|dislocator_receptacle)$',i): hand('clear_'+short(i),i,1,i)
    # ---- essences: a sapling and wood essence give its logs; plants out of plant essences
    wood='mysticalagriculture:wood_essence'; E=lambda n:f'mysticalagriculture:{n}_essence'
    for t,s in trees:
        if t+'_log' in w.items and s.split(':')[0] not in('bonsaitrees',): hand('logs_'+short(t),t+'_log',8,s,wood,wood)
    for n,k,*x in (('twisting_vines',8,E('nature'),E('nether'),'minecraft:warped_fungus'),('weeping_vines',8,E('nature'),E('nether'),'minecraft:crimson_fungus'),('shroomlight',4,E('glowstone'),E('nether'),'#c:mushrooms'),('moss_block',8,E('nature'),E('dirt'),'minecraft:vine'),
        ('ochre_froglight',4,E('glowstone'),E('slime'),'minecraft:yellow_dye'),('verdant_froglight',4,E('glowstone'),E('slime'),'minecraft:green_dye'),('pearlescent_froglight',4,E('glowstone'),E('slime'),'minecraft:purple_dye'),
        ('sunflower',2,E('nature'),E('dye'),'minecraft:dandelion'),('rose_bush',2,E('nature'),E('dye'),'minecraft:poppy'),('peony',2,E('nature'),E('dye'),'minecraft:pink_tulip'),('lilac',2,E('nature'),E('dye'),'minecraft:allium'),('sculk',4,E('sculk'),'minecraft:echo_shard')):
        hand('essence_'+n,'minecraft:'+n,k,*x)
    # ---- a few single ones
    for g in ('calcite','tuff','dripstone_block','end_stone','cobbled_deepslate','basalt','netherrack'):
        if 'minecraft:'+g not in gave['modern_industrialization:mixer']: put('stone/'+g,{'type':'modern_industrialization:mixer','eu':2,'duration':100,'fluid_inputs':[{'fluid':f'minecraft:{f}','amount':1,'probability':0.0} for f in('water','lava')],'item_inputs':[{'item':'minecraft:'+g,'amount':1}],'item_outputs':[{'item':'minecraft:'+g,'amount':2}]})
    put('celestigem_paxel',{'type':'minecraft:smithing_transform','template':ing('justdirethings:celestigem_pickaxe'),'base':ing('justdirethings:celestigem_axe'),'addition':ing('justdirethings:celestigem_shovel'),'result':st('justdirethings:celestigem_paxel')})
    put('blood_vial',{'type':'irons_spellbooks:alchemist_cauldron_empty','input':ing('minecraft:glass_bottle'),'fluid':{'id':'evilcraft:blood','amount':250},'result':st('irons_spellbooks:blood_vial')})
    return {k:r for k,r in F.items()}
