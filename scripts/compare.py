"""Record archive inventory and verify repeat builds without relying on file timestamps."""
import hashlib,json,sys,zipfile,xml.etree.ElementTree as ET
from pathlib import Path

out=Path('remediation-01')
out.mkdir(exist_ok=True)
inventory={}
for path in Path('target').glob('*.jar'):
    with zipfile.ZipFile(path) as z:
        names=z.namelist()
        ext='html' if path.name.endswith('-javadoc.jar') else 'java' if path.name.endswith('-sources.jar') else 'class'
        for src in Path('src/main/java/com/twowpower/igaming').glob('*.java'):
            if ext=='html' and src.stem=='Contract':
                continue
            if 'com/twowpower/igaming/'+src.stem+'.'+ext not in names:
                raise ValueError(src)
        if ext!='html':
            meta='META-INF/maven/com.2wpower/igaming-market-sdk/'
            if 'com/twowpower/igaming/schemas.json' not in names or z.read(meta+'pom.xml') != Path('pom.xml').read_bytes():
                raise ValueError(path)
            props=z.read(meta+'pom.properties').decode()
            for kv in ('artifactId=igaming-market-sdk','groupId=com.2wpower','version=1.0.0'):
                if kv not in props:
                    raise ValueError(kv)
        for name in names:
            if name.endswith(('.java','.class')) and not name.startswith('com/twowpower/igaming/'):
                raise ValueError(name)
            if any(x in z.read(name).lower() for x in [b'password=',b'token=',b'd:/java/',b'c:/users/',b'-----begin private']):
                raise ValueError(name)
        inventory[path.name]=dict(bytes=path.stat().st_size,sha256=hashlib.sha256(path.read_bytes()).hexdigest(),entries=names)
if len(inventory)!=3:
    raise ValueError('Missing artifact')
if sys.argv[1]=='second' and inventory!=json.loads((out/'first.json').read_text()):
    raise ValueError('Builds differ')
(out/(sys.argv[1]+'.json')).write_text(json.dumps(inventory,indent=2))
for k,v in inventory.items():
    print(k,v['bytes'],v['sha256'],len(v['entries']))
print([n.attrib for n in ET.parse('target/site/jacoco/jacoco.xml').findall('counter')])
