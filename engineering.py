"""Generate Java declarations from Model.puml and recover members via javap."""
from pathlib import Path
import re
import subprocess
import sys

model = Path('Model.puml').read_text(encoding='utf-8')
classes = re.findall(r'^(abstract )?class (\w+) {\n(.*?)^}', model, re.M | re.S)
parents = {child: parent for parent, child in re.findall(r'(\w+) <\|-- (\w+)', model)}
relations = model[model.index('University "1"'):]
header = """import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;

"""


def forward():
    code = header
    for abstract, name, fields in classes:
        base = ' extends ' + parents[name] if name in parents else ''
        visibility = 'public ' if name == 'University' else abstract
        code += f'{visibility}class {name}{base} {{\n'
        for line in fields.splitlines():
            field = line.strip().replace('{static}', 'static').replace('~', '')
            for kind, init in [('Map<', 'LinkedHashMap'), ('Set<', 'LinkedHashSet')]:
                if kind in field:
                    field += f' = new {init}<>()'
            code += '    ' + field + ';\n'
        code += f'    // methods {name}\n}}\n\n'
    Path('Skeleton.java.txt').write_text(code, encoding='utf-8')


def reverse(directory):
    diagram = model[:model.index('class University')]
    for abstract, name, _ in classes:
        raw = subprocess.check_output(['javap', '-p', '-classpath', directory, name], text=True)
        diagram += f'{abstract}class {name} {{\n'
        for row in raw.splitlines():
            if not row.endswith(';') or 'lambda$' in row:
                continue
            row = re.sub(r'(java\.(lang|util|time|awt)|javax.swing)\.', '', row.strip()[:-1])
            flag = '{static} ' if 'static ' in row else ''
            row = row.replace('static ', '')
            for access, symbol in [('public ', '+'), ('private ', '-'), ('protected ', '#'), ('', '~')]:
                if row.startswith(access):
                    diagram += '  ' + flag + symbol + row[len(access):] + '\n'
                    break
        diagram += '}\n'
    Path('Classes.puml').write_text(diagram + relations, encoding='utf-8')


if __name__ == '__main__':
    if sys.argv[1:] == ['forward']:
        forward()
    elif len(sys.argv) == 3 and sys.argv[1] == 'reverse':
        reverse(sys.argv[2])
    else:
        sys.exit('python3 engineering.py forward | reverse <classes directory>')
