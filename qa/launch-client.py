#!/usr/bin/env python3
"""Launch the exact installed NeoForge client in this port's isolated directory."""
from pathlib import Path
import json,os,subprocess,shutil
p=Path(__file__).resolve().parent.parent
cache=Path(os.environ.get('MD_CLIENT_CACHE','/root/home/forks/worktrees/oceans-delight-26.1.2/qa/client'))
run=p/'qa/client';run.mkdir(exist_ok=True)
(run/'mods').mkdir(exist_ok=True)
for name in ['Mekanism-26.1.2-10.8.0.homebaked.jar','Mekanism-26.1.2-10.8.0.homebaked-tools.jar','Mekanism-26.1.2-10.8.0.homebaked-generators.jar','farmersdelight-1.3.3-fix7-26.1.2.jar']:
 shutil.copy2(p/'port-libs'/name,run/'mods'/name)
shutil.copy2(p/'artifacts/mekanismdelight-1.1.3-26.1.2-port.3.jar',run/'mods')
if os.environ.get('MD_CLIENT_EXTRAS')=='1':
 shutil.copy2(p/'port-libs/optional/mekanism_extras-26.1.2-1.4.2-fix7-atm11-0.9.0.jar',run/'mods')
 shutil.copy2('/root/build-farm/build-farm/m2/repository/mekanism/Mekanism/26.1.2-10.8.0.homebaked/Mekanism-26.1.2-10.8.0.homebaked-additions.jar',run/'mods')
vanilla=json.loads((cache/'versions/26.1.2/26.1.2.json').read_text())
neo=json.loads((cache/'versions/neoforge-26.1.2.122/neoforge-26.1.2.122.json').read_text())
lib=cache/'libraries'
# Read-only library cache; all extracted natives, configuration, saves, logs stay isolated.
(run/'natives').mkdir(exist_ok=True)
cp=[]
for meta in [neo,vanilla]:
 for dep in meta['libraries']:
  rules=dep.get('rules',[])
  if rules:
   allow=False
   for rule in rules:
    osrule=rule.get('os',{});matches=osrule.get('name','linux')=='linux' and osrule.get('arch','amd64') in ['amd64','x86_64']
    if matches:allow=rule['action']=='allow'
   if not allow:continue
  artifact=dep.get('downloads',{}).get('artifact')
  if artifact:
   file=lib/artifact['path']
   if file.exists():cp.append(str(file))
# FML GameLocator reads minecraft-client-patched from the library cache.
args=['java','-Xmx1800m','-XX:ActiveProcessorCount=2','--enable-native-access=ALL-UNNAMED',f'-Djava.library.path={run}/natives',f'-Dorg.lwjgl.system.SharedLibraryExtractPath={run}/natives',f'-DlibraryDirectory={lib}','--add-opens','java.base/java.lang.invoke=ALL-UNNAMED','--add-exports','jdk.naming.dns/com.sun.jndi.dns=java.naming','-cp',':'.join(cp),neo['mainClass']]+neo['arguments']['game']+['--username','MDPortQA','--version','26.1.2','--gameDir',str(run),'--assetsDir',str(cache/'assets'),'--assetIndex',str(vanilla['assetIndex']['id']),'--uuid','71c5ec483a9b49dbb38f9ec0d155fb04','--accessToken','0','--userType','legacy','--width','1280','--height','720']
if os.environ.get('MD_QA_SERVER'): args += ['--quickPlayMultiplayer',os.environ['MD_QA_SERVER']]
subprocess.run(args,cwd=run,check=True,input='n\n',text=True,timeout=900,env={**os.environ,'DISPLAY':':143','LIBGL_ALWAYS_SOFTWARE':'1'})
