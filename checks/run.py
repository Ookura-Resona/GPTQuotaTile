"""Run the Java behavior checks against minimal doubles. Requires a JDK and Python 3."""
from pathlib import Path
import subprocess
import sys
import tempfile

here = Path(__file__).resolve().parent
with tempfile.TemporaryDirectory() as temp:
    out = Path(temp) / 'classes'
    out.mkdir()
    subprocess.run([sys.executable, str(here / 'stubs.py')], cwd=temp, check=True)
    sources = [*Path(temp).rglob('*.java'), *(here.parent / 'app/src/main/java').rglob('*.java'), here / 'Check.java']
    subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-encoding', 'UTF-8',
                    '-d', str(out), *map(str, sources)], cwd=temp, check=True)
    subprocess.run(['java', '-cp', str(out), 'com.peeks.quotatile.Check'], cwd=temp, check=True)
