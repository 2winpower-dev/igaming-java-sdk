"""Use the Surefire test classpath, with mutations loaded in separate class loaders."""
from pathlib import Path
import subprocess as sp, sys
import xml.etree.ElementTree as ET
tree=ET.parse(next(Path('target/surefire-reports').glob('TEST-*.xml')))
cp=tree.find(".//property[@name='java.class.path']").get('value')
sp.run(['java','-cp',cp,'scripts/Controls.java',*sys.argv[1:]],check=True,timeout=180)
