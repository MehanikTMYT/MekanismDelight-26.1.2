#!/usr/bin/env python3
from pathlib import Path
import subprocess,time,sys,json,os
root=Path(__file__).resolve().parent.parent
for profile in sys.argv[1:] or ['base','modules','fd-only']:
 for iteration in range(1,int(os.environ.get('MD_ITERATIONS','2'))+1):
  log=root/f"evidence/{os.environ.get('MD_RUN_LABEL','live-')}server-{profile}-{iteration}.log"
  with log.open('w') as stream:
   process=subprocess.Popen(['bash',str(root/'qa/run-server.sh'),profile],stdin=subprocess.PIPE,stdout=stream,stderr=subprocess.STDOUT,text=True)
   try:
    deadline=time.monotonic()+240
    while time.monotonic()<deadline and process.poll() is None:
     text=log.read_text(errors='replace')
     if 'MD_GAMEPLAY_FAIL' in text:raise RuntimeError('gameplay probe failed: '+str(log))
     if 'MD_GAMEPLAY_PASS' in text and 'Done (' in text:break
     time.sleep(1)
    else:raise RuntimeError('server startup timed out/exited: '+str(log))
    if os.environ.get('MD_KEEP_PROFILE')==profile:
     print(profile,'VISUAL_SERVER_READY',flush=True)
     stop=root/'qa/stop-visual-server'
     deadline=time.monotonic()+900
     while time.monotonic()<deadline and not stop.exists():
      if process.poll() is not None:raise RuntimeError('visual server exited early')
      time.sleep(1)
    process.stdin.write('time set day\nsave-all flush\n');process.stdin.flush();time.sleep(3)
    process.stdin.write('stop\n');process.stdin.flush();process.wait(timeout=90)
    text=log.read_text(errors='replace')
    assert 'All dimensions are saved' in text and 'MD_GAMEPLAY_PASS' in text
    print(profile,iteration,'PASS',flush=True)
   finally:
    if process.poll() is None:
     process.terminate()
     try:process.wait(timeout=15)
     except subprocess.TimeoutExpired:process.kill();process.wait()
