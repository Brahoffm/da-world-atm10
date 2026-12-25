"""Star Links: writes our own recipes for a pack without the ATM team's mods and scripts.
Two jobs: no crafting grid may make two different things, and nothing may be left without a recipe.
Run `python tools/recipe_audit.py scan` first. Run tools/next_pack.py and parts.py before it when they have changed."""
import sys,os,json,re,shutil,collections
H=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,H+'/../tools')
from recipe_audit import *
sys.path.insert(0,H); from handy import handy
OUTD=H+'/src/main/resources/packs/without_atm/data/'
def I(x):
    if isinstance(x,(list,dict)): return x
    return {'tag':x[1:]} if x[0]=='#' else {'item':x}
def res(x,n=1): return {'id':x,'count':n}
def shaped(rows,out,n=1,/,**k): return dict(type='minecraft:crafting_shaped',category='misc',pattern=rows.split('|'),key={a:I(b) for a,b in k.items()},result=res(out,n))
def mix(parts,out,n=1): return dict(type='minecraft:crafting_shapeless',category='misc',ingredients=[I(p) for p in (parts.split() if isinstance(parts,str) else parts)],result=res(out,n))
def cut(a,out,n=1): return dict(type='minecraft:stonecutting',ingredient=I(a),result=res(out,n))
OFF={'type':'minecraft:crafting_shapeless','neoforge:conditions':[{'type':'neoforge:false'}],'ingredients':[{'item':'minecraft:barrier'}],'result':{'id':'minecraft:barrier','count':1}}
DYES='white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()

def hand(R):
    """what we decided ourselves; R holds each mod's own recipe"""
    F={}; edit=lambda k,**ch:F.__setitem__(k,dict(R[k],**ch)); outof=lambda k:result(R[k]); num=lambda k:R[k]['result'].get('count',1)
    def add(k,*more): F[k]=mix([x for x in R[k]['ingredients']]+list(more),outof(k),num(k))              # one more thing in the mix
    def swap(a,b,name): F['starlinks:swap/'+name]=mix([a],b); F['starlinks:swap/'+name+'_back']=mix([b],a)  # the same thing from two mods
    # --- fuel bits and fire
    for c in('coal','charcoal'):
        F[f'utilitarian:tiny_fuel/tiny_{c}']=OFF; swap(f'actuallyadditions:tiny_{c}',f'utilitarian:tiny_{c}','tiny_'+c)
    add('additional_lights:fire_for_standing_torch_s','minecraft:flint')
    # --- metals: Stellar Ores makes them, so other mods' own copies step back
    F['ad_astra:steel_block']=OFF; F['starlinks:cut/ad_astra_steel_block']=cut('stellarores:steel_block','ad_astra:steel_block')
    F['ad_astra:steel_ingot']=OFF
    F['industrialforegoing:gold_gear']=OFF; F['industrialforegoing:iron_gear']=OFF
    for n in('iron','steel'): F[f'railcraft:{n}_tank_wall']=shaped('p p|   |p p',outof(f'railcraft:{n}_tank_wall'),8,p='#c:plates/'+n)
    # --- books
    add('livingthings:lexicon','minecraft:wheat'); F['herbsandharvest:guide_book']=mix('minecraft:book minecraft:wheat_seeds','herbsandharvest:guide_book')
    # --- glass
    for k in R:
        if re.match(r'glassential:\w+_glass_trapdoor_recipe$',k):
            g=R[k]['key']['#']; F[k]=mix([g]*4+['minecraft:stick'],outof(k),num(k))
        if re.match(r'mcwholidays:\w+_ornament$',k) and 'pattern' in R[k]:
            K=R[k]['key']; F[k]=shaped(' n |ada| a ',outof(k),num(k),n='minecraft:gold_nugget',a=K['A'],d=K['B'])
        if re.match(r'create:crafting/kinetics/\w+_seat$',k) and len(R[k].get('ingredients',[]))==2 and {'tag':'minecraft:wooden_slabs'} in R[k]['ingredients']: add(k,'minecraft:stick')
        if re.match(r'handcrafted:\w+_sheet$',k) and 'ingredients' in R[k]: add(k,'minecraft:string')
        if re.match(r'handcrafted:\w+_cupboard$',k) and 'pattern' in R[k]:
            K=R[k]['key']; F[k]=shaped('###|/ /|###',outof(k),num(k)+1,**{'#':K['#'],'/':K['/']})
    k='xycraft:shaped/glass_viewer_rgb'; F[k]=shaped(' g |gdg| g ',outof(k),num(k),g=R[k]['key']['1'],d='minecraft:glowstone_dust')
    F['glassential:iron_glass']=shaped('ngn|g g|ngn','glassential:iron_glass',4,n='minecraft:iron_nugget',g='minecraft:glass')
    # --- tools, armor
    F['structurize:sceptersteel']=shaped('  i| s |n  ',outof('structurize:sceptersteel'),1,i='minecraft:iron_ingot',s='#c:rods/wooden',n='minecraft:iron_nugget')
    F['chisel:chisel']=shaped(' i|sn','chisel:chisel',1,i='#c:ingots/iron',s='#c:rods/wooden',n='minecraft:iron_nugget')
    F['everythingcopper:copper_bars']=shaped('i i|i i|i i','everythingcopper:copper_bars',16,i='#c:ingots/copper')
    A=dict(helmet='mmm|mxm',chestplate='mxm|mmm|mmm',leggings='mmm|mxm|m m',boots='mxm|m m')
    T=dict(axe='mm|mh| h',hoe='mm| h| h',pickaxe='mmm| h | h ',shovel='m|h|h',sword='m|m|h')
    for a,p in A.items():
        F[f'iceandfire:armor_copper_metal_{a}']=shaped(p,f'iceandfire:armor_copper_metal_{a}',1,m='minecraft:copper_ingot',x='minecraft:leather')
        F[f'railcraft:steel_{a}']=shaped(p,f'railcraft:steel_{a}',1,m='#c:ingots/steel',x='#c:coal_coke')
    for a,p in T.items():
        F[f'iceandfire:copper_{a}']=shaped(p,f'iceandfire:copper_{a}',1,m='minecraft:copper_ingot',h='minecraft:bone')
        F[f'railcraft:steel_{a}']=shaped(p,f'railcraft:steel_{a}',1,m='#c:ingots/steel',h='#c:rods/iron')
    F['herbsandharvest:dinner_plate']=shaped(' q |qbq| q ','herbsandharvest:dinner_plate',4,q='minecraft:quartz',b='minecraft:bowl')
    # --- storage parts of two add-ons that are the same size
    for k in [k for k in R if k.startswith('extrastorage:part/')]:
        m=re.match(r'extrastorage:part/storagepart_(\d+)(k|b_fluid)$',k); o=m and (f'extradisks:{m[1]}k_item_storage_part' if m[2]=='k' else f'extradisks:{m[1]}b_fluid_storage_part')
        if o and any(result(r)==o for r in R.values() if isinstance(r,dict)): F[k]=OFF; swap(o,outof(k),k.split('/')[1])
    # --- wood and furniture
    F['framedblocks:framed_sliced_sloped_stairs_slab']=shaped('s|h','framedblocks:framed_sliced_sloped_stairs_slab',1,s='framedblocks:framed_slab',h='framedblocks:framed_half_slope')
    F['framedblocks:framed_vertical_sliced_sloped_stairs_panel']=shaped('p|h','framedblocks:framed_vertical_sliced_sloped_stairs_panel',1,p='framedblocks:framed_panel',h='framedblocks:framed_half_slope')
    F['handcrafted:wood_plate']=shaped('sbs','handcrafted:wood_plate',3,s='#minecraft:wooden_slabs',b='minecraft:bowl')
    F['supplementaries:item_shelf']=shaped('sss|t  ','supplementaries:item_shelf',2,s='#minecraft:wooden_slabs',t='minecraft:iron_nugget')
    F['domum_ornamentum:blockbarreldeco_standing']=shaped('sws|sbs|sws','domum_ornamentum:blockbarreldeco_standing',1,s='minecraft:stick',w='#minecraft:planks',b='minecraft:barrel')
    add('herbsandharvest:board','minecraft:stick')
    F['mcwwindows:bamboo_shutter']=shaped('b b|b b|b b','mcwwindows:bamboo_shutter',2,b='minecraft:bamboo')
    F['pamhc2foodcore:tool_roller']=shaped('s|l|s',outof('pamhc2foodcore:tool_roller'),1,s='#c:rods/wooden',l='#minecraft:logs')
    F['bibliocraft:tape_reel']=shaped('sss|sbs|sss','bibliocraft:tape_reel',1,s='#c:strings',b='minecraft:slime_ball')
    # --- stone
    F['ars_additions:crafting/buttons/polished_sourcestone_button']=cut('ars_nouveau:smooth_sourcestone','ars_additions:polished_sourcestone_button')
    F['regions_unexplored:mossy_stone']=mix('minecraft:stone minecraft:moss_carpet','regions_unexplored:mossy_stone')
    F['regions_unexplored:blackstone_cluster']=cut('minecraft:blackstone','regions_unexplored:blackstone_cluster')
    F['securitycraft:reinforced_deepslate_tiles']=shaped('bb|bb','securitycraft:reinforced_deepslate_tiles',4,b='securitycraft:reinforced_deepslate_bricks')
    F['envirocore:items/obsidian_plate']=shaped('o o|   |o o','envirocore:obsidian_plate',8,o='#c:obsidians')
    # --- lights that gave the white kind where the coloured one was meant
    F['merrymaking:classic_multi_vert_corner_right']=mix('merrymaking:right_corner_template '+'merrymaking:classic_lights_multi '*3,outof('merrymaking:classic_multi_vert_corner_right'),3)
    F['merrymaking:twinkling_icicle_lights_diag_right']=mix('merrymaking:right_diag_template '+'merrymaking:twinkling_icicle_lights_horizontal '*3,outof('merrymaking:twinkling_icicle_lights_diag_right'),3)
    F['merrymaking:twinkling_icicle_multi_diag_right']=mix('merrymaking:right_diag_template '+'merrymaking:twinkling_icicle_multi_horizontal '*3,outof('merrymaking:twinkling_icicle_multi_diag_right'),3)
    # --- magic, carts, bees, plants
    add('sauce:grand_experience_gem','minecraft:amethyst_shard'); add('supplementaries:dispenser_minecart','minecraft:redstone')
    add('the_bumblezone:honey_bucket/from_honey_block','minecraft:honeycomb')
    F['regions_unexplored:yellow_dye_from_tall_yellow_bioshroom']=mix('regions_unexplored:tall_yellow_bioshroom '*2,'minecraft:yellow_dye',2)
    # --- food
    for g in('barley','rye'): F[f'herbsandharvest:{g}_slice']=mix(f'herbsandharvest:{g}_loaf',f'herbsandharvest:{g}_slice',8)
    for f in('carrotjuiceitem','chocolatemilkitem','powdereddonutitem','chickennoodlesoupitem'):
        F['pamhc2foodextended:'+f]=OFF; swap('pamhc2foodcore:'+f,'pamhc2foodextended:'+f,f[:-4])
    add('pamhc2foodextended:chocovoxelsitem','#c:cocoapowder'); add('pamhc2foodextended:pralinesitem','#c:butter'); add('pamhc2foodextended:candiedlemonitem','#c:sugar')
    for f in('figbar','blackberrycobbler','peachcobbler'): add(f'pamhc2foodextended:{f}item','#c:butter')
    F['pamhc2foodextended:popcornitem']=mix('#c:tool_saucepan #c:butter #c:salt #c:crops/corn','pamhc2foodextended:popcornitem')
    F['actuallyadditions:rice_dough']=mix('actuallyadditions:rice '*4,'actuallyadditions:rice_dough',3); F['pamhc2foodcore:tool_skillet']=shaped('cc |ccs',outof('pamhc2foodcore:tool_skillet'),1,c='#c:ingots/copper',s='#c:rods/wooden')
    F['minecolonies:feta_cheese']=mix('minecolonies:large_milk_bottle minecolonies:large_milk_bottle #c:salt','minecolonies:feta_cheese'); add('domum_ornamentum:cream_bricks','minecraft:bone_meal')
    F['supplementaries:doormat_2']=shaped('fff','supplementaries:doormat',1,f='#c:crops/flax')
    # --- one tiny pile of dust, not two
    for m in('uranium','plutonium'): F[f'oritech:{m}_dustblockinv']=OFF; swap(f'modern_industrialization:{m}_tiny_dust',f'oritech:small_{m}_dust','small_'+m)
    # --- seen when the whole pack ran without the old scripts: menril resin has its old spelling, and Create's own recipe for coke breaks once coke is shared
    F['treetap:id_menril']={**{k:v for k,v in R['treetap:id_menril'].items() if 'condition' not in k},'result':{'id':'integrateddynamics:bucket_menril_resin','count':1},'display_fluid':{'id':'integrateddynamics:menril_resin','amount':1000}}
    F['create:crushing/compat/immersiveengineering/coal_coke']={'type':'create:crushing','ingredients':[{'tag':'c:coal_coke'}],'processing_time':200,'results':[{'id':'starlinks:coke_dust'}]}
    F['create:crushing/compat/immersiveengineering/coke_block']={'type':'create:crushing','ingredients':[{'tag':'c:storage_blocks/coal_coke'}],'processing_time':200,'results':[{'id':'starlinks:coke_dust','count':9}]}
    return F
LESS={'pamhc2foodcore:vinegaritem_x1_vinegar_ingredients','pamhc2foodcore:cookingoilitem_x2_vegetables','pamhc2foodcore:flour_x1_flour_plants','pamhc2foodextended:mixedsaladitem','pamhc2foodcore:p8juiceitem'}   # these take almost anything, so they give way

def unify(w,cfg):
    """which version of a part Almost Unified makes every recipe give, by our own settings (parts.py)"""
    A=json.load(open(cfg+'unification/materials.json',encoding='utf-8')); ms=json.load(open(cfg+'placeholders.json',encoding='utf-8'))['material']; ig=set(A['ignored_items']); U={}
    for t in {t.replace('{material}',m) for t in A['tags'] for m in ms if '/ores/' not in t and 'c:ores' not in t}:
        its=[i for i in w.tag(t) if i not in ig]; best=next((i for m in A['mod_priorities'] for i in sorted(its) if i.split(':')[0]==m),None)
        if best and len(its)>1: U.update({i:best for i in its})
    return U
MAY=re.compile('utilitarian:utility/redying/|pamhc2foodextended:sprinklescupcakeitem')   # a pane that already has the colour needs no dye
def main():
    w=World([H+'/../stellarores-mod/src/main/resources/data',H+'/src/main/resources/data']); R=w.after; U=unify(w,H+'/../next-pack/config/almostunified/')
    G={k:r for k,r in R.items() if grid(w,r)}; F=hand(R); more=handy(w,U,G); HAND={k for k in more if grid(w,more[k])}; F.update({k:more[k] for k in HAND}); short={}
    unknown=[k for k in F if not k.startswith('starlinks:') and k not in w.jar]; print('overrides of recipes no mod has:',unknown)
    tags={}
    def world():
        X=dict(G); X.update(F)
        for k in [k for k in X if X[k] is OFF]: del X[k]
        return {k:(dict(r,result=dict(r['result'],id=U.get(result(r),result(r)))) if isinstance(r.get('result'),dict) else r) for k,r in X.items()}
    def less(k,take):   # the recipe no longer takes these items
        r=F.get(k,G.get(k)); name=re.sub(r'\W+','_',k); have=tags.setdefault(name,set()); new=set(take)-have; have|=new
        t=f'starlinks:not_for/{name}'; w._t[t]=have
        def f(v):
            if isinstance(v,dict) and v.get('type')=='neoforge:difference' and v['subtracted']=={'tag':t}: return v
            return {'type':'neoforge:difference','base':{'type':'neoforge:compound','children':v} if isinstance(v,list) else v,'subtracted':{'tag':t}} if items_of(w,v)&new else v
        F[k]=dict(r,key={a:f(v) for a,v in r['key'].items()}) if 'key' in r else dict(r,ingredients=[f(v) for v in r['ingredients']])
        return bool(new)
    def wide(a,b):  # what a takes and b doesn't have to leave to a
        A=[x for x in grid(w,X[a])[1] if x]; B=[x for x in grid(w,X[b])[1] if x]; return A,B
    less('pamhc2foodextended:mixedsaladitem',w.tag('c:crops/lettuce')); C=None; gone=[]
    for turn in range(6):
        X=world(); C=clashes(w,X) if C is None else clashes(w,X,{k for p in C for k in p}); left=[]; did=0
        for x in sorted({x for p in C for x in p if x in HAND and x in F}):   # a handy one never gets in the way of a real recipe
            if any(x in p and not(p[0] in HAND and p[1] in HAND and x==p[0]) for p in C): F.pop(x); more.pop(x); gone.append((x[18:],next(z for p in C if x in p for z in p if z!=x))); did+=1
        for a,b in sorted(p for p in C if all(x in F or x in G for x in p)):
            best=None
            for k,z in((a,b),(b,a)):
                A,B=wide(k,z); narrow=set().union(*(y for y in B if any(x>y for x in A)))-set().union(*(y for y in B if any(x==y for x in A)))
                if k in LESS and z not in LESS: narrow={i for y in B for i in y if any(i in x and len(x)>1 for x in A) and not i.endswith(('grinderitem','potitem','rolleritem','cuttingboarditem','juiceritem'))}
                elif k in LESS and z in LESS: continue
                if not narrow: continue
                if k not in LESS and not MAY.match(k) and any(i.startswith('minecraft:') for i in narrow): continue
                if any(not x-narrow for x in A if x&narrow): continue
                if best is None or len(narrow)<len(best[1]): best=(k,narrow)
            if best: did+=less(*best)
            else: left.append((a,b))
        print('turn',turn,'clashes',len(C),'settled',len(C)-len(left))
        if not did: break
    left=sorted(clashes(w,world())); print('whole pack once more:',len(left),'clashes')
    for a,b in left[:60]: print('  LEFT',a,'|',b)
    print(len(gone),'handy ones left out, their grid was taken:',sorted(gone)[:60]); F.update(more)
    # ---- write
    shutil.rmtree(os.path.dirname(OUTD.rstrip('/')),ignore_errors=True)
    def save(p,o): os.makedirs(os.path.dirname(OUTD+p),exist_ok=True); open(OUTD+p,'w',encoding='utf-8',newline='\n').write(json.dumps(o,indent=1)+'\n')
    for k,r in sorted(F.items()):
        n,p=k.split(':'); r=json.loads(json.dumps(r))
        if r!=OFF:
            m=sorted(({x.split(':')[0] for x in re.findall(r'"(?:id|item)": "([^"]+)"',json.dumps(r))}|{x.split(':')[0] for x in [r.get('type','')]+re.findall(r'"(?:fluid|chemical|items|block)": "([^"]+)"',json.dumps(r)) if ':' in x}|{x for x in re.findall(r'"tag": "([^":]+):',json.dumps(r))})-{'minecraft','c','starlinks','neoforge','crafting_shaped'}); r.pop('neoforge:conditions',None)
            if m: r={'neoforge:conditions':[{'type':'neoforge:mod_loaded','modid':x} for x in m],**r}
        else: r={'neoforge:conditions':[{'type':'neoforge:false'}],**{a:b for a,b in r.items() if a!='neoforge:conditions'}}
        save(f'{n}/recipe/{p}.json',r)
    for t,s in sorted(tags.items()): save(f'starlinks/tags/item/not_for/{t}.json',{'values':[{'id':i,'required':False} for i in sorted(s)]})
    open(os.path.dirname(OUTD.rstrip('/'))+'/pack.mcmeta','w',newline='\n').write(json.dumps({'pack':{'pack_format':48,'description':'Our recipes for a pack without the ATM mods'}},indent=1)+'\n')
    print(len(F),'recipes,',sum(r is OFF for r in F.values()),'of them switched off,',len(tags),'tags')
main()
