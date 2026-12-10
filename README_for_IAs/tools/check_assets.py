"""Revisa los assets antes de que lleguen a un build.

Lo corre el job `assets` de la compuerta de PR (.github/workflows/android-ci.yml).
Comprueba cuatro cosas:

  1. Que cada archivo que citan los .tmx y .tsx (tilesets, imagenes y plantillas)
     exista con las mismas mayusculas. Android distingue mayusculas y Windows no:
     un error asi funciona en la PC y truena en el telefono.
  2. Lo mismo para las rutas fijas del codigo, como "Mapa/calles/grasss.png".
     Las que se arman con plantillas ("ui/$nombre.png") no se pueden revisar asi.
     Las que el codigo carga solo si existen van en
     config/assets/rutas-opcionales.txt.
  3. Que ninguna textura PNG pase de 2048 px por lado, salvo las que ya existian,
     listadas en config/assets/texturas-grandes.txt.
  4. El presupuesto de tamano de la carpeta assets/.

Uso, desde la raiz del repo:
    python README_for_IAs/tools/check_assets.py

Sale con codigo 1 si algo falla. Sin dependencias externas. Escrito para Python 3.7.
"""

import os
import re
import struct
import sys
import xml.etree.ElementTree as ET

REPO = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(REPO, 'assets')
CODE_DIRS = ['core/src/main/kotlin', 'android/src/main/kotlin']
ALLOWLIST = os.path.join(REPO, 'config', 'assets', 'texturas-grandes.txt')
OPTIONAL = os.path.join(REPO, 'config', 'assets', 'rutas-opcionales.txt')

MAX_SIDE = 2048
# MB decimales, como los cuenta Play. La 1.4 tiene 79 MB de assets.
BUDGET_WARN_MB = 120
BUDGET_FAIL_MB = 160

ASSET_LITERAL = re.compile(
    r'"([A-Za-z0-9_./-]+\.(?:png|jpg|jpeg|ogg|wav|mp3|tmx|tsx|tx|ttf|otf|fnt|atlas|json|txt))"')
PNG_SIGNATURE = b'\x89PNG\r\n\x1a\n'

IN_ACTIONS = os.environ.get('GITHUB_ACTIONS') == 'true'
errors = []


def rel(path):
    return os.path.relpath(path, REPO).replace(os.sep, '/')


def report(kind, msg, path=None, line=None):
    if kind == 'error':
        errors.append(msg)
    if IN_ACTIONS:
        where = ''
        if path:
            where = ' file=%s' % rel(path)
            if line:
                where += ',line=%d' % line
        print('::%s%s::%s' % (kind, where, msg))
    else:
        where = rel(path) + (':%d' % line if line else '') + ': ' if path else ''
        print('%s %s%s' % (kind.upper(), where, msg))


_listings = {}


def exists_exact(path):
    """True si path existe con esas mismas mayusculas, tambien en Windows."""
    parts = os.path.relpath(os.path.normpath(path), REPO).split(os.sep)
    if parts[0] == '..':
        return False
    current = REPO
    for part in parts:
        if part in ('', '.'):
            continue
        if current not in _listings:
            _listings[current] = set(os.listdir(current)) if os.path.isdir(current) else set()
        if part not in _listings[current]:
            return False
        current = os.path.join(current, part)
    return True


def walk(top, extensions):
    for folder, dirs, files in os.walk(top):
        dirs.sort()
        for name in sorted(files):
            if name.lower().endswith(extensions):
                yield os.path.join(folder, name)


def check_tiled():
    count = 0
    for path in walk(ASSETS, ('.tmx', '.tsx', '.tx')):
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError as exc:
            report('error', 'XML invalido: %s' % exc, path)
            continue
        folder = os.path.dirname(path)
        for element in root.iter():
            for attr in ('source', 'template'):
                value = element.get(attr)
                if element.tag not in ('tileset', 'image', 'object') or not value:
                    continue
                count += 1
                if not exists_exact(os.path.join(folder, value)):
                    report('error', '<%s %s="%s"> no existe con esas mayusculas'
                           % (element.tag, attr, value), path)
    return count


def check_code():
    optional = read_list(OPTIONAL)
    count = 0
    for top in CODE_DIRS:
        for path in walk(os.path.join(REPO, top), ('.kt', '.java')):
            with open(path, encoding='utf-8') as f:
                for number, line in enumerate(f, 1):
                    if line.strip().startswith(('//', '*', '/*')):
                        continue
                    for match in ASSET_LITERAL.finditer(line):
                        count += 1
                        name = match.group(1)
                        if name in optional or exists_exact(os.path.join(ASSETS, name)):
                            continue
                        report('error', '"%s" no existe en assets/ con esas mayusculas. Si el'
                               ' codigo lo carga solo cuando existe, agregalo a'
                               ' config/assets/rutas-opcionales.txt' % name, path, number)
    return count


def read_list(path):
    """Lineas no vacias de una lista, sin los comentarios que empiezan con #."""
    if not os.path.isfile(path):
        return set()
    with open(path, encoding='utf-8') as f:
        return {l.strip() for l in f if l.strip() and not l.lstrip().startswith('#')}


def png_size(path):
    with open(path, 'rb') as f:
        head = f.read(24)
    if len(head) < 24 or not head.startswith(PNG_SIGNATURE) or head[12:16] != b'IHDR':
        return None
    return struct.unpack('>II', head[16:24])


def check_textures():
    allowed = read_list(ALLOWLIST)
    seen_big = set()
    count = 0
    for path in walk(ASSETS, ('.png',)):
        count += 1
        size = png_size(path)
        if size is None:
            report('warning', 'no parece un PNG valido', path)
            continue
        if max(size) <= MAX_SIDE:
            continue
        name = os.path.relpath(path, ASSETS).replace(os.sep, '/')
        seen_big.add(name)
        if name not in allowed:
            report('error', 'textura de %dx%d: pasa de %d px por lado. Reducela o dividela;'
                   ' si de verdad hace falta, agregala a config/assets/texturas-grandes.txt'
                   % (size[0], size[1], MAX_SIDE), path)
    for name in sorted(allowed - seen_big):
        report('warning', '%s ya no pasa de %d px (o ya no existe): borrala de la lista'
               % (name, MAX_SIDE), ALLOWLIST)
    return count


def check_budget():
    total = 0
    for folder, _, files in os.walk(ASSETS):
        for name in files:
            total += os.path.getsize(os.path.join(folder, name))
    mb = total / 1e6
    if mb >= BUDGET_FAIL_MB:
        report('error', 'assets/ pesa %.1f MB y el tope es %d MB. La descarga de Play topa en'
               ' 200 MB: comprime los PNG nuevos antes de subirlos.' % (mb, BUDGET_FAIL_MB))
    elif mb >= BUDGET_WARN_MB:
        report('warning', 'assets/ pesa %.1f MB; el aviso es a %d MB y el tope a %d MB.'
               % (mb, BUDGET_WARN_MB, BUDGET_FAIL_MB))
    return mb


def main():
    refs_tiled = check_tiled()
    refs_code = check_code()
    pngs = check_textures()
    mb = check_budget()
    lines = [
        '### Assets',
        '',
        '| Revision | Resultado |',
        '|---|---|',
        '| Rutas en .tmx/.tsx | %d revisadas |' % refs_tiled,
        '| Rutas fijas en el codigo | %d revisadas |' % refs_code,
        '| Texturas PNG (tope %d px por lado) | %d revisadas |' % (MAX_SIDE, pngs),
        '| Tamano de assets/ | %.1f MB (aviso %d, tope %d) |' % (mb, BUDGET_WARN_MB, BUDGET_FAIL_MB),
        '| Errores | %d |' % len(errors),
    ]
    print('\n'.join(lines))
    summary = os.environ.get('GITHUB_STEP_SUMMARY')
    if summary:
        with open(summary, 'a', encoding='utf-8') as f:
            f.write('\n'.join(lines) + '\n\n')
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main())
