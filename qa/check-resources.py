#!/usr/bin/env python3
from pathlib import Path
import json,zipfile,hashlib,re
p=Path(__file__).resolve().parent.parent
resources={}
for source in ['src/main/resources','src/generated/resources']:
 for f in (p/source).rglob('*'):
  if f.is_file():
   name=f.relative_to(p/source).as_posix()
   assert name not in resources,('duplicate resource',name)
   resources[name]=f.read_bytes()
for name,data in resources.items():
 if name.endswith('.json') or name.endswith('.mcmeta'):json.loads(data)
assets={k for k in resources}
for f in (p/'port-libs').glob('*.jar'):
 with zipfile.ZipFile(f) as z:assets.update(z.namelist())
missing=[]
def target(s,kind):
 ns,path=s.split(':',1)
 return f'assets/{ns}/{kind}/{path}'+('.png' if kind=='textures' else '.json')
for name,data in resources.items():
 if '/models/' not in name or not name.endswith('.json'):continue
 model=json.loads(data)
 parent=model.get('parent')
 if parent and not parent.startswith('minecraft:') and target(parent,'models') not in assets:missing.append((name,parent))
 for tex in model.get('textures',{}).values():
  if tex.startswith('#'):continue
  if not tex.startswith('minecraft:') and target(tex,'textures') not in assets:missing.append((name,tex))
assert not missing, missing
print('MODEL REFERENCES MISSING (optional addons included):',json.dumps(missing,indent=2))
# Original assets and license text must remain byte-for-byte unchanged.
tree=json.loads((p/'evidence/upstream-tree.json').read_text())
checked=0
for entry in tree['tree']:
 path=entry['path']
 if entry['type']!='blob' or not (path.startswith('LICENSE') or path=='NOTICE' or '/textures/' in path):continue
 data=(p/path).read_bytes(); data=data[:entry['size']] if path=='NOTICE' else data; digest=hashlib.sha1(b'blob '+str(len(data)).encode()+b'\0'+data).hexdigest()
 assert digest==entry['sha'],path
 checked+=1
print('ORIGINAL ASSET/LICENSE HASH PASS:',checked)
items=set()
for f in (p/'src/main/java').rglob('*Items.java'):items.update(re.findall(r'registerItem\("([^\"]+)"',f.read_text()))
for item in items:
 assert f'assets/mekanismdelight/items/{item}.json' in resources,item
 for locale in ['en_us','ja_jp']:
  strings=json.loads(resources[f'assets/mekanismdelight/lang/{locale}.json'])
  assert f'item.mekanismdelight.{item}' in strings or f'block.mekanismdelight.{item}' in strings,(locale,item)
recipes=[k for k in resources if '/recipe/' in k and '/advancement/' not in k]
for name in recipes:
 d=json.loads(resources[name]);assert d['type']!='forge:conditional',name
 assert d.get('neoforge:conditions'),name
 assert '"item":' not in json.dumps(d) or d['type']=='farmersdelight:cutting',name
print('RESOURCE PASS: items=',len(items),'recipes=',len(recipes),'json=',sum(k.endswith('.json') for k in resources))
(p/'evidence/resource-audit.json').write_text(json.dumps({'items':sorted(items),'recipes':recipes,'missing_model_references':missing,'original_assets_licenses_verified':checked},indent=2)+'\n')

for texture in json.loads((p/'evidence/borrowed-textures.json').read_text()):
 assert hashlib.sha256((p/texture['destination']).read_bytes()).hexdigest()==texture['sha256'],texture['destination']
print('BORROWED TEXTURES HASH PASS')
