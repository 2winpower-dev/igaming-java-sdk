"""Run audit transport and consumer checks in an isolated working directory."""
from pathlib import Path
import os,subprocess as sp,sys,xml.etree.ElementTree as ET
root=Path.cwd()
folder=root/'target'/'probes'
folder.mkdir(exist_ok=True)
audit=Path(sys.argv[1]).resolve()
jar=next(Path('target').glob('*1.0.0.jar')).resolve()
tree=ET.parse(next(Path('target/surefire-reports').glob('TEST-*.xml')))
libs=tree.find(".//property[@name='java.class.path']").get('value').split(os.pathsep)
cp=os.pathsep.join([str(jar)]+[x for x in libs if 'jackson-' in x])
(folder/'cp').write_text(cp)
os.chdir(folder)
def run(*cmd):
    sp.run(cmd,check=True,timeout=120)
run('javac','-encoding','UTF-8','-cp',cp,'-d','.',audit/'Wire.java',root/'scripts/Stress.java',root/'scripts/Consumer.java')
run('java','-cp','.'+os.pathsep+cp,'Consumer')
run(sys.executable,audit/'wire.py')
for kind,n,c in [('array',80000,1),('array',120000,4),('object',32000,2),('object',60000,2),('string',2000000,4)]:
    run('java','-Xmx96m','-cp','.'+os.pathsep+cp,'com.twowpower.igaming.Stress',kind,str(n),str(c))
kc=(audit/'kc').read_text().strip()
kcp=os.pathsep.join([cp]+[s for s in kc.split(os.pathsep) if 'kotlin-stdlib-' in s])
compiler=['java','-cp',kc,'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler','-no-stdlib','-no-reflect','-jvm-target','17','-classpath',kcp,'-d','.']
run(*compiler,root/'scripts/Consumer.kt')
run('java','-cp','.'+os.pathsep+kcp,'ConsumerKt')
Path('Negative.kt').write_text("""import com.twowpower.igaming.*
fun bad(p: ProfileCheck) {
    val s: String = p.final_url()
    WageringRequest(null, 1.0, 1.0, 1.0, null)
}
""")
bad=sp.run(compiler+['Negative.kt'],capture_output=True,text=True,errors='replace')
print(bad.stderr)
if bad.returncode==0 or any('Negative.kt:'+str(i)+':' not in bad.stderr for i in (3,4)):
    raise ValueError('Kotlin nullability control failed')
print('Kotlin consumer and both negative diagnostics passed')
