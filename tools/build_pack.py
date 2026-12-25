"""Puts the Event Horizon pack together in a folder: the mods, our own mods and next-pack/. Nobody else's settings: every mod starts with its own.
usage: python tools/build_pack.py <folder with the mods> <folder of our build output> <target folder> [server]     (the target must be empty or made by this script)"""
import glob, os, shutil, sys
src, ours, to = sys.argv[1:4]; server = 'server' in sys.argv; link = 'link' in sys.argv
OURS = {'dwquests': '1.3.1', 'dwvault': '1.0.0', 'ironstar': '0.6.1', 'stararmory': '0.1.1', 'starcharts': '0.1.0', 'starhold': '0.2.3', 'starlinks': '0.1.0', 'startouched': '0.2.3', 'starwrought': '1.3.1', 'stellarores': '0.1.1'}
AWAY = ('allthe', 'atm', 'potionsmaster', 'luckyblock', 'cc-tweaked-1.21.1-forge-1.113', 'cc-tweaked-1.21.1-forge-1.120.0', 'kubejstweaks', 'steadystar', *(o + '-' for o in OURS))
CLIENT = ('sodium', 'iris-', 'euphoria', 'colorwheel', 'darkmodeeverywhere', 'torohealth')
mark = os.path.join(to, '.event_horizon'); known = ('mods', 'config', 'kubejs', 'logs', '.curseclient', 'minecraftinstance.json')
have = [f for f in os.listdir(to)] if os.path.isdir(to) else []
assert os.path.exists(mark) or all(f in known for f in have) and not (os.path.isdir(to + '/mods') and os.listdir(to + '/mods')), f'{to} holds something else: {have[:10]}'
os.makedirs(to + '/mods', exist_ok=True); open(mark, 'w').close(); n = 0
for f in os.listdir(to + '/mods'): os.remove(f'{to}/mods/{f}')
for p in sorted(glob.glob(src + '/*.jar')):
    b = os.path.basename(p); l = b.lower()
    if l.startswith(AWAY) or server and l.startswith(CLIENT): continue
    (os.link if link else shutil.copyfile)(p, f'{to}/mods/{b}'); n += 1
for m, v in OURS.items(): shutil.copyfile(f'{ours}/{m}/libs/{m}-{v}.jar', f'{to}/mods/{m}-{v}.jar'); n += 1
shutil.copytree('next-pack/config', to + '/config', dirs_exist_ok=True); shutil.copytree('next-pack/kubejs', to + '/kubejs', dirs_exist_ok=True); print(n, 'mods in', to)
