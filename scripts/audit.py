"""Query OSV for exact Maven coordinates without sending project files."""
import json
import urllib.request
import sys

packages = sys.argv[1:] or ['com.fasterxml.jackson.core:jackson-core:2.23.1',
    'com.fasterxml.jackson.core:jackson-databind:2.23.1',
    'com.fasterxml.jackson.core:jackson-annotations:2.23']
queries = []
for coordinate in packages:
    name, version = coordinate.rsplit(':',1)
    queries.append(dict(package=dict(ecosystem='Maven',name=name),version=version))
data = json.dumps(dict(queries=queries)).encode()
req = urllib.request.Request('https://api.osv.dev/v1/querybatch',data,{'Content-Type':'application/json'})
with urllib.request.urlopen(req,timeout=25) as response:
    results = json.load(response)['results']
for name, result in zip(packages,results,strict=True):
    print(name,result)
sys.exit(int(any(results)))
