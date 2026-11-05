#!/usr/bin/env python3
"""Reproducible javac/jar fallback; does not claim Gradle BUILD PASS."""
from pathlib import Path
import subprocess, shutil, zipfile
p=Path(__file__).resolve().parent.parent
classes=p/'build/classes/java/main';classes.mkdir(parents=True,exist_ok=True)
cp=(p/'qa/classpath.txt').read_text().splitlines()+[str(f) for f in (p/'port-libs').glob('*.jar')]
args=['javac','--release','25','-encoding','UTF-8','-classpath',':'.join(cp),'-d',str(classes)]+[str(f) for f in (p/'src/main/java').rglob('*.java')]
subprocess.run(args,check=True)
stage=p/'build/offline-jar'
if stage.exists():shutil.rmtree(stage)
shutil.copytree(classes,stage)
for r in ['src/main/resources','src/generated/resources']:
 shutil.copytree(p/r,stage,dirs_exist_ok=True)
for f in ['LICENSE','NOTICE']:shutil.copy2(p/f,stage/f)
shutil.copytree(p/'LICENSES',stage/'LICENSES')
out=p/'build/libs/mekanismdelight-1.1.3-26.1.2-port.1.jar';out.parent.mkdir(exist_ok=True)
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
 for f in sorted(stage.rglob('*')):
  if f.is_file():
   info=zipfile.ZipInfo(f.relative_to(stage).as_posix(),(2026,2,20,12,0,0));info.compress_type=zipfile.ZIP_DEFLATED;info.external_attr=0o644<<16;z.writestr(info,f.read_bytes())
print(out)
