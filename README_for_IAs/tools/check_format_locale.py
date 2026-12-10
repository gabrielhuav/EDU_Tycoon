"""Busca format() sin Locale en el codigo Kotlin.

Lo corre el job `assets` de la compuerta de PR (.github/workflows/android-ci.yml).

"%.1f".format(x) y String.format("%d", n) usan el idioma del telefono. En arabe
o persa los digitos salen como el 3 arabigo-indio y no como 3, y con eso ya se
rompio un nombre de archivo en EDU (#19). detekt tiene la regla
ImplicitDefaultLocale, pero necesita resolucion de tipos y la CLI no la tiene;
por eso aqui se busca como texto.

Los casos que ya existian estan en config/locale/format-sin-locale.txt y no
bloquean. Cualquier caso nuevo hace fallar la compuerta. El arreglo es pasar el
Locale explicito: "%.1f".format(Locale.ROOT, x).

Uso, desde la raiz del repo:
    python README_for_IAs/tools/check_format_locale.py
    python README_for_IAs/tools/check_format_locale.py --actualizar

--actualizar reescribe el baseline con lo que hay hoy. Usalo solo para borrar
casos ya corregidos, nunca para esconder uno nuevo.

Sin dependencias externas. Escrito para Python 3.7.
"""

import collections
import os
import re
import sys

REPO = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
CODE_DIRS = ['core/src/main/kotlin', 'android/src/main/kotlin']
BASELINE = os.path.join(REPO, 'config', 'locale', 'format-sin-locale.txt')

# "...".format(   o   String.format(
CALL = re.compile(r'"\s*\.format\(|\bString\.format\(')
EXPLICIT_LOCALE = re.compile(r'\s*(?:java\.util\.)?(?:Locale\b|[A-Za-z_]*[Ll]ocale\b)')

HEADER = """\
# format() sin Locale que ya existian. El job `assets` no los marca; cualquier
# otro hace fallar la compuerta. Al corregir uno, quitalo de aqui o corre:
#   python README_for_IAs/tools/check_format_locale.py --actualizar
# Formato: <ruta><TAB><linea sin espacios a los lados>
"""

IN_ACTIONS = os.environ.get('GITHUB_ACTIONS') == 'true'


def scan():
    """Lista de (ruta, numero de linea, linea) con un format() sin Locale."""
    found = []
    for top in CODE_DIRS:
        for folder, dirs, files in os.walk(os.path.join(REPO, top)):
            dirs.sort()
            for name in sorted(files):
                if not name.endswith('.kt'):
                    continue
                path = os.path.join(folder, name)
                with open(path, encoding='utf-8') as f:
                    lines = f.read().split('\n')
                for i, line in enumerate(lines):
                    stripped = line.strip()
                    if stripped.startswith(('//', '*', '/*')):
                        continue
                    for match in CALL.finditer(line):
                        rest = line[match.end():]
                        if not rest.strip():
                            # Los argumentos siguen en la siguiente linea con texto.
                            rest = next((l for l in lines[i + 1:] if l.strip()), '')
                        if not EXPLICIT_LOCALE.match(rest):
                            rel = os.path.relpath(path, REPO).replace(os.sep, '/')
                            found.append((rel, i + 1, stripped))
                            break
    return found


def read_baseline():
    counts = collections.Counter()
    if os.path.isfile(BASELINE):
        with open(BASELINE, encoding='utf-8') as f:
            for line in f:
                line = line.rstrip('\n')
                if line and not line.startswith('#') and '\t' in line:
                    path, code = line.split('\t', 1)
                    counts[(path, code)] += 1
    return counts


def write_baseline(found):
    os.makedirs(os.path.dirname(BASELINE), exist_ok=True)
    with open(BASELINE, 'w', encoding='utf-8', newline='\n') as f:
        f.write(HEADER)
        for path, _, code in sorted(found, key=lambda t: (t[0], t[1])):
            f.write('%s\t%s\n' % (path, code))
    print('Baseline reescrito: %d casos en %s'
          % (len(found), os.path.relpath(BASELINE, REPO).replace(os.sep, '/')))


def main(argv):
    found = scan()
    if '--actualizar' in argv:
        write_baseline(found)
        return 0

    allowed = read_baseline()
    current = collections.Counter((path, code) for path, _, code in found)
    new = 0
    for path, number, code in found:
        key = (path, code)
        if current[key] <= allowed[key]:
            continue
        new += 1
        msg = ('format() sin Locale: usa el idioma del telefono. Pasa el Locale explicito,'
               ' por ejemplo "%.1f".format(Locale.ROOT, x)')
        if IN_ACTIONS:
            # En los comandos de Actions, % se escribe %25.
            print('::error file=%s,line=%d::%s' % (path, number, msg.replace('%', '%25')))
        else:
            print('ERROR %s:%d: %s\n    %s' % (path, number, msg, code))

    fixed = sum((allowed - current).values())
    print('format() sin Locale: %d en el baseline, %d en el codigo, %d nuevos.'
          % (sum(allowed.values()), len(found), new))
    if fixed:
        print('%d casos del baseline ya no aparecen: borralos con --actualizar.' % fixed)
    return 1 if new else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
