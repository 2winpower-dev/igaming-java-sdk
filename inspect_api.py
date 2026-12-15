"""Check generated files and run independent mutations against the reviewed contract."""
import copy
import runpy
import sys
from pathlib import Path

sys.argv.append('--check')
module = runpy.run_path('scripts/generate.py')
api = module['api']
validate = module['validate']
client = Path('src/main/java/com/twowpower/igaming/IgamingClient.java').read_text()
for path, methods in api['paths'].items():
    method, operation = next(iter(methods.items()))
    mime, content = next(iter(operation['responses']['200']['content'].items()))
    response = module['java'](content['schema'])
    if '"'+path not in client or mime not in client or response+'.class' not in client:
        raise ValueError(path)
    for parameter in operation.get('parameters',[]):
        if '?'+parameter['name']+'=' not in client:
            raise ValueError(path)

def mutation(path,key,value,expected='reject'):
    changed=copy.deepcopy(api)
    node=changed
    for part in path.split():
        node=node[int(part) if part.isdigit() and isinstance(node,list) else part]
    if key=='rename':
        node[value[1]]=node.pop(value[0])
    elif key=='reverse':
        node.reverse()
    else:
        node[key]=value
    try:
        validate(changed)
    except ValueError as error:
        if expected!='reject' or '/' not in str(error):
            raise
        print('Rejected',key,error)
    else:
        if expected=='reject':
            raise ValueError('Mutation missed '+key)
        print('Supported',path,key)

base='components schemas '
num=base+'GameSearchResponse properties total_results'
for key,value in [('maximum',4),('multipleOf',2),('unevaluatedProperties',False),
                  ('type','binary'),('minimum',1),('anyOf',[])]:
    mutation(num,key,value)
mutation(num,'x-audit',1,'accept')
mutation(base+'ReportProvenance properties data_as_of anyOf 0','format','time')
mutation(base+'Taxation properties basis','anyOf',[{'type':'string'}])
mutation(base+'Taxation properties basis anyOf','reverse',None,'accept')
mutation(base+'ValidationError properties loc items anyOf','reverse',None,'accept')
mutation(base+'CatalogResponse properties data_policy','additionalProperties',{'type':'number'})
mutation(base+'GeoResponse','required',[])
mutation(base+'Restrictions properties legal_gambling_age','minimum',-1)
mutation(base+'Jurisdiction properties country_code','pattern','.*')
mutation(base+'Licensing properties recorded_status','maxLength',121)
mutation(base+'ComplianceReport properties sources','maxItems',9)
mutation(base+'ComplianceReport properties schema_version','const','2.0')
mutation(base+'WageringRequest properties wagering_type','enum',['other'])
mutation(base+'GeoResponse properties currency','$ref','#/components/schemas/Unknown')
mutation('paths','rename',('/v1/geo','/geo'))
mutation('paths /v1/catalog','rename',('get','post'))
mutation('paths /v1/games/search get parameters 0 schema','default','x')
mutation('paths /v1/geo get responses','rename',('200','201'))
mutation('paths /v1/geo get responses 200 content','rename',('application/json','text/plain'))
mutation('paths /v1/calculate/wagering post requestBody content','rename',('application/json','text/plain'))

# Direct calls bypass the file digest. Absent security and dialect are significant.
mutation('', 'openapi', '3.0.3')
mutation('', 'jsonSchemaDialect', 'https://json-schema.org/draft/2020-12/schema')
mutation('', 'jsonSchemaDialect', 'https://example.invalid/custom')
mutation('servers 0', 'url', 'https://example.invalid')
mutation('', 'servers', api['servers'] + [{'url':'https://example.invalid'}])
mutation('', 'servers', [])
mutation('', 'security', [{'apiKey':[]}])
mutation('paths /v1/geo get', 'security', [{'bearer':[]}])
for scheme in [{'type':'apiKey','name':'X-Key','in':'header'},
               {'type':'http','scheme':'bearer'}, {'type':'http','scheme':'basic'}]:
    mutation('components','securitySchemes',{'auth':scheme})
mutation('paths /v1/geo get','servers',api['servers'])
mutation('servers 0','variables',{'version':{'default':'v1'}})
mutation('servers 0','x-audit','metadata','accept')
mutation('', 'paths', dict(reversed(list(api['paths'].items()))), 'accept')
