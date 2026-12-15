"""Add the project license once and independently inspect each distribution."""
import hashlib
import io
from pathlib import Path
import sys
from zipfile import ZipFile, ZipInfo

LICENSE = Path('LICENSE').read_bytes()
ENTRY = 'META-INF/LICENSE'

def verify(source):
    with ZipFile(source) as z:
        names = z.namelist()
        if len(names) != len(set(names)) or z.testzip():
            raise ValueError('Duplicate or damaged entry')
        if ENTRY not in names or z.read(ENTRY) != LICENSE:
            raise ValueError('Invalid MIT license')
        for name in names:
            data = z.read(name)
            if name.endswith('.class') and data[6:8] != b'\x00=':
                raise ValueError(name)
            if name.endswith(('.tmp','.pem','.p12','.yaml','Test.class','.kt')) or (
                    name.endswith('.json') and not name.endswith('/schemas.json')):
                raise ValueError(name)
            if any(marker in data.lower() for marker in (b'd:\\java',b'c:\\users',b'private key-----',b'api_key=')):
                raise ValueError(name)

def control(path, replacement):
    buf = io.BytesIO()
    with ZipFile(path) as src, ZipFile(buf,'w') as copy:
        for name in src.namelist():
            if name != ENTRY:
                copy.writestr(name,src.read(name))
        if replacement:
            copy.writestr(ENTRY,replacement)
    try:
        verify(buf)
    except ValueError as error:
        if str(error) == 'Invalid MIT license':
            return
        raise
    raise ValueError('Negative license control failed')

for suffix in ('','-sources','-javadoc'):
    path = Path(sys.argv[2]+suffix+'.jar')
    if sys.argv[1] == 'package':
        with ZipFile(path,'a') as z:
            if ENTRY not in z.namelist():
                z.writestr(ZipInfo(ENTRY,(2026,1,1,0,0,0)), LICENSE)
    else:
        verify(path)
        control(path,None)
        control(path,LICENSE+b'!')
        print(path.name,hashlib.sha256(path.read_bytes()).hexdigest())
