#!/usr/bin/env python3
"""Stop only this port's isolated failed QA client; requires process visibility."""
from pathlib import Path
import os,signal
root=Path(__file__).resolve().parent.parent
expected=root/'qa/client'
killed=[]
for entry in Path('/proc').iterdir():
 if not entry.name.isdigit(): continue
 try:
  if (entry/'cwd').resolve()!=expected:continue
  argv=(entry/'cmdline').read_bytes().split(b'\0')
  if b'net.neoforged.fml.startup.Client' not in argv:continue
  os.kill(int(entry.name),signal.SIGTERM);killed.append(int(entry.name))
 except (OSError,ValueError):continue
print('Stopped only QA-client PIDs:',killed)
if not killed:print('No matching process visible in this namespace.')

if killed:
    import time
    time.sleep(2)
    log=root/'evidence/client-launch.log'
    if log.exists():
        with log.open('r+b') as f:
            excerpt=f.read(20000);f.seek(0);f.write(excerpt);f.truncate()
        print('Retained first 20KB of failed client log.')
