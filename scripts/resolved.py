"""Capture resolved project and Maven plugin realms, query OSV by exact version."""
import json,re,sys,urllib.request
from pathlib import Path
raw=Path(sys.argv[1]).read_bytes()
log=raw.decode('utf16' if raw.startswith(b'\xff\xfe') else 'utf8',errors='replace')
groups={scope:{} for scope in ['compile','test','provided','plugins']}
realm=None
for line in log.splitlines():
    if line=='[DEBUG] com.2wpower:igaming-market-sdk:jar:1.0.0':
        project=True
        continue
    match=re.fullmatch(r'\[DEBUG\] +([\w.-]+:[\w.-]+):jar:([\w.-]+):(compile|test|provided)',line)
    if match and globals().get('project'):
        groups[match[3]][match[1]+':'+match[2]]=[]
    else:
        project=False
    if 'Created new class realm plugin>' in line:
        realm=line.split('>')[-1]
        groups['plugins'][realm]=[realm]
    match=re.search(r'Included: ([\w.-]+:[\w.-]+):jar:([\w.-]+)',line)
    if match and realm:
        groups['plugins'].setdefault(match[1]+':'+match[2],[]).append(realm)
if any(not g for g in groups.values()) or len(groups['plugins'])<90:
    raise ValueError('Incomplete Maven log')
names=sorted(set().union(*groups.values()))
queries=[]
for coordinate in names:
    name, version=coordinate.rsplit(':',1)
    queries.append(dict(package=dict(ecosystem='Maven',name=name),version=version))
req=urllib.request.Request('https://api.osv.dev/v1/querybatch',json.dumps(dict(queries=queries)).encode(),{'Content-Type':'application/json'})
with urllib.request.urlopen(req,timeout=45) as response:
    results=dict(zip(names,json.load(response)['results'],strict=True))
Path('resolved-osv.json').write_text(json.dumps(dict(scopes=groups,results=results),indent=2))
for scope,coordinates in groups.items():
    print(scope,len(coordinates))
    for c in coordinates:
        if results[c]:
            print(c,results[c],coordinates[c])
sys.exit(int(any(results.values())))
