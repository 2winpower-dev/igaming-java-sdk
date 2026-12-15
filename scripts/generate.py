"""Run from the repository root with Python 3 and PyYAML."""
import json, hashlib, sys
from pathlib import Path
import yaml

raw = Path('openapi.yaml').read_bytes()
sys.path.insert(0,str(Path('scripts').resolve()))
from schema import validate
api = yaml.safe_load(raw)
schemas = validate(api)
if hashlib.sha256(raw).hexdigest() != 'fb7b5a13e04c36dbb9bad07d3fd94a737a21c284851bfdbcf3ba33292aaf3911':
    raise ValueError('Unexpected OpenAPI digest')

def emit(path, text):
    file = Path('src', path)
    if '--check' in sys.argv:
        if file.read_text(encoding='utf8') != text:
            raise ValueError(path)
    else:
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(text, encoding='utf8')

def java(t):
    if 'enum' in t:
        return 'WageringType' if 'bonus_only' in t['enum'] else 'EntryType'
    if '$ref' in t:
        return t['$ref'].split('/')[-1]
    if 'anyOf' in t:
        return java(t['anyOf'][0]) if t['anyOf'][1]['type']=='null' else 'Location'
    if 'items' in t:
        return 'List<'+java(t['items'])+'>'
    return {'string':'String','integer':'Long','number':'Double','boolean':'Boolean',
            'object':'Map<String, String>' if isinstance(t.get('additionalProperties'),dict) else 'Map<String, JsonValue>'}.get(t.get('type'),'JsonValue')

emit('main/resources/com/twowpower/igaming/schemas.json',json.dumps(schemas,indent=2)+'\n')
root='main/java/com/twowpower/igaming/'
package='package com.twowpower.igaming;\n\n'
for name, schema in schemas.items():
    fields,checks = [],[]
    doc = ['/** Immutable '+name+' from API 1.2.0.']
    for key,t in schema['properties'].items():
        typ=java(t)
        if 'enum' in t:
            members=',\n'.join('    /** Wire value '+v+'. */\n    @com.fasterxml.jackson.annotation.JsonProperty("'+v+'") '+v.upper() for v in t['enum'])
            emit(root+typ+'.java',package+'/** Allowed '+key+' values. */\npublic enum '+typ+' {\n'+members+'\n}\n')
        opt=key not in schema.get('required',[])
        nullable=opt or 'anyOf' in t
        annotation='@Nullable ' if nullable else '@NotNull '
        if opt:
            annotation='@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL) '+annotation
        fields.append(annotation+typ+' '+key)
        if typ.startswith(('List','Map')):
            checks.append(('if ('+key+' != null) ' if opt else '')+key+' = '+typ.split('<')[0]+'.copyOf('+key+');')
        elif not nullable:
            checks.append('Objects.requireNonNull('+key+', "'+key+'");')
        desc = api['components']['schemas'][name]['properties'][key].get('description',key.replace('_',' ')).replace('&','&amp;').replace('<','&lt;')
        doc.append(' * @param '+key+' '+desc+(' (optional)' if opt else ' (nullable)' if nullable else ''))
    extra=''
    if schema.get('additionalProperties') is not False:
        doc.append(' * @param extensions additional wire members, with explicit JSON null represented by JsonNull')
        fields.append('@NotNull Map<String, JsonValue> extensions')
        checks.append('extensions = Contract.freeze('+name+'.class, extensions);')
        extra="""
    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
"""
    if name=='WageringRequest':
        extra+="""
    /** Creates a request without extensions.
     * @param deposit deposit
     * @param bonus bonus
     * @param multiplier turnover factor
     * @param rtp theoretical RTP
     * @param type optional calculation mode
     */
    public WageringRequest(@NotNull Double deposit, @NotNull Double bonus, @NotNull Double multiplier,
                           @NotNull Double rtp, @Nullable WageringType type) {
        this(deposit, bonus, multiplier, rtp, type, Map.of());
    }
"""
    emit(root+name+'.java',package+'import java.util.*;\nimport org.jetbrains.annotations.*;\n\n'+'\n'.join(doc)+'\n */\npublic record '+name+'(\n        '+',\n        '.join(fields)+') {\n    /** Copies collections and checks required references.\n    '+'\n    '.join(doc[1:])+'\n     */\n    public '+name+' {\n        '+'\n        '.join(checks)+'\n    }\n'+extra+'}\n')

def sample(t):
    if '$ref' in t:
        return sample(schemas[t['$ref'].split('/')[-1]])
    if 'properties' in t:
        return {k:sample(v) for k,v in t['properties'].items()}
    return t.get('const',{'array':[], 'integer':18,'boolean':True,'string':'https://example.org' if t.get('pattern','').startswith('^https') else 'BR'}.get(t.get('type')))

for methods in api['paths'].values():
    content = next(iter(methods.values()))['responses']['200']['content']
    entry = next(iter(content.values()))
    name = java(entry['schema'])
    emit('test/resources/'+name+'.json',json.dumps(entry['example'] if 'example' in entry else sample(entry['schema']))+'\n')
