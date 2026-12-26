"""Starts a pack the way a launcher does, with Steady Star's tour: into a flat world and out again three times, then it quits.
usage: python tools/steady_run.py <Minecraft install folder> <java.exe> <pack folder> <NeoForge version> [dump=<file>] [-Dany=thing ...]
Prints the STEADY lines and the whole time. The pack must have the Steady Star jar in its mods folder."""
import json, os, re, subprocess, sys, time
inst, java, pack, neo = sys.argv[1:5]; extra = sys.argv[5:]; lib = inst + '/libraries'; name = f'neoforge-{neo}'
base = json.load(open(f'{inst}/versions/1.21.1/1.21.1.json')); top = json.load(open(f'{inst}/versions/{name}/{name}.json'))
def fits(l):
    ok = not l.get('rules')
    for r in l.get('rules') or []:
        if (r.get('os') or {}).get('name') in (None, 'windows'): ok = r['action'] == 'allow'
    return ok
have = {}
for l in base['libraries'] + top['libraries']:
    a = (l.get('downloads') or {}).get('artifact')
    if a and fits(l): p = l['name'].split(':'); have[(p[0], p[1], *p[3:])] = f"{lib}/{a['path']}"
gone = [p for p in have.values() if not os.path.exists(p)]
if gone: print('not there:', gone[:5])
var = {'version_name': name, 'library_directory': lib, 'classpath_separator': ';'}
sub = lambda s: re.sub(r'\$\{(\w+)\}', lambda m: var[m[1]], s)
cp = ';'.join(list(have.values()) + [f'{inst}/versions/{name}/{name}.jar'])
args = [java, '-Xmx8G', '-Xms2G', *[a for a in extra if a.startswith('-')], '-Dsteadystar.tour=true', *['-Dsteadystar.dump=' + a[5:] for a in extra if a.startswith('dump=')], *[sub(a) for a in top['arguments']['jvm'] if isinstance(a, str)], '-cp', cp, top['mainClass'],
        *[a for a in top['arguments']['game'] if isinstance(a, str)], '--username', 'Tester', '--version', name, '--gameDir', pack, '--assetsDir', inst + '/assets', '--assetIndex', base['assetIndex']['id'], '--uuid', '0' * 32, '--accessToken', '0', '--userType', 'legacy', '--versionType', 'release', '--width', '1280', '--height', '720']
opt = pack + '/options.txt'
if not os.path.exists(opt): open(opt, 'w').write('version:3955\nonboardAccessibility:false\nskipMultiplayerWarning:true\npauseOnLostFocus:false\ntutorialStep:none\nsoundCategory_master:0.0\nrenderDistance:8\n')
t = time.time(); out = open(pack + '/run.log', 'w', encoding='utf-8', errors='replace')
p = subprocess.Popen(args, cwd=pack, stdout=out, stderr=subprocess.STDOUT); print('process', p.pid, flush=True)
try: code = p.wait(timeout=1500)
except subprocess.TimeoutExpired: p.kill(); code = 'stopped after 25 minutes'
print('ended', code, 'after', round(time.time() - t), 's')
for l in open(pack + '/run.log', encoding='utf-8', errors='replace'):
    if 'STEADY' in l or 'Steady Star' in l: print(l.rstrip()[:900])
