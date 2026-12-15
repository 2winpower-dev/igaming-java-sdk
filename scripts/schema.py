"""Fail closed on changes outside the reviewed OpenAPI 1.2.0 subset."""
import json
from pathlib import Path

BASE = Path('scripts/contract.json')
ANNOTATIONS = {'title','description','examples','example'}
RULES = {'string':{'minLength','maxLength','pattern','format','enum','const','default'},
         'number':{'minimum'},'integer':{'minimum'},'array':{'items','maxItems'},
         'object':{'properties','required','additionalProperties'},'boolean':set(),'null':set()}

def fail(path, key):
    raise ValueError(f'{path}/{key}: unsupported or changed {key}')

def schema(t, path, models):
    if not isinstance(t, dict):
        fail(path,'schema')
    result = {}
    kind = t.get('type')
    if kind is not None and (not isinstance(kind,str) or kind not in RULES):
        fail(path,'type')
    for k,v in t.items():
        if k in ANNOTATIONS or k.startswith('x-'):
            continue
        ptr = path+'/'+k
        if kind is None:
            if k == '$ref' and v in models:
                pass
            elif k == 'anyOf' and isinstance(v,list) and len(v)==2:
                v = [schema(x,ptr+'/'+str(i),models) for i,x in enumerate(v)]
                v.sort(key=lambda x: (x.get('type')=='null',x.get('type')=='integer'))
                if v[1] != {'type':'null'} and v != [{'type':'string'},{'type':'integer'}]:
                    fail(path,k)
            else:
                fail(path,k)
        elif k!='type' and k not in RULES[kind]:
            fail(path,k)
        elif k=='properties':
            v={name:schema(sub,ptr+'/'+name,models) for name,sub in v.items()}
        elif k=='items':
            v=schema(v,ptr,models)
        elif k=='format' and v!='date':
            fail(path,k)
        elif k=='additionalProperties' and not isinstance(v,bool):
            v=schema(v,ptr,models)
            if v != {'type':'string'}:
                fail(path,k)
        result[k]=v
    return result

def compare(a,b,path=''):
    if type(a)!=type(b):
        raise ValueError(path+' changed type')
    if isinstance(a,dict):
        for key in a.keys() ^ b.keys():
            fail(path,key.replace('~','~0').replace('/','~1'))
        for key in a:
            compare(a[key],b[key],path+'/'+key.replace('~','~0').replace('/','~1'))
    elif isinstance(a,list) and len(a)==len(b):
        for i,(x,y) in enumerate(zip(a,b)):
            compare(x,y,path+'/'+str(i))
    elif a!=b:
        raise ValueError(path+' semantic drift')

def normalized(api):
    names={'#/components/schemas/'+n for n in api['components']['schemas']}
    schemas={n:schema(t,'/components/schemas/'+n,names) for n,t in api['components']['schemas'].items()}
    def operations(x,path):
        if isinstance(x,list):
            return [operations(v,path+'/'+str(i)) for i,v in enumerate(x)]
        if not isinstance(x,dict):
            return x
        return {k:(schema(v,path+'/schema',names) if k=='schema' else operations(v,path+'/'+k.replace('/','~1')))
                for k,v in x.items() if k not in ANNOTATIONS and not k.startswith('x-')}
    components={'schemas':schemas}
    if 'securitySchemes' in api['components']:
        components['securitySchemes']=api['components']['securitySchemes']
    root={'components':components,'paths':operations(api['paths'],'/paths')}
    for key in ('openapi','jsonSchemaDialect','security','servers'):
        if key in api:
            root[key]=operations(api[key],'/'+key) if key=='servers' else api[key]
    return root

def validate(api):
    value=normalized(api)
    compare(value,json.loads(BASE.read_text()))
    return value['components']['schemas']
