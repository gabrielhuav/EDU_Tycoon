"""Mide lo que descarga un telefono desde Play y lo compara con el tope.

Play topa en 200 MB la descarga comprimida de la app. La 1.4 descarga 84 MB y su
AAB pesa unos 87 MB, pero un PR con PNG sin comprimir se come ese margen pronto.
Este script arma con bundletool los APK que Play entregaria a cada dispositivo
(build-apks) y mide la descarga mas grande (get-size total). Falla desde 190 MB
y avisa desde 150 MB (MB decimales). Tambien desglosa el AAB por carpeta, para
saber que lo hizo crecer.

Lo usan el job `release-smoke` de la compuerta de PR y el job de Play del
workflow de release.

Uso, desde la raiz del repo:
    python README_for_IAs/tools/check_download_size.py <aab> --bundletool <bundletool-all.jar>

El jar se baja de https://github.com/google/bundletool/releases; los workflows
lo bajan y verifican su SHA-256. Necesita java en el PATH.

Sin dependencias externas. Escrito para Python 3.7.
"""

import argparse
import collections
import os
import shutil
import subprocess
import sys
import tempfile
import zipfile

WARN_MB = 150
FAIL_MB = 190
IN_ACTIONS = os.environ.get('GITHUB_ACTIONS') == 'true'


def annotate(kind, msg):
    if IN_ACTIONS:
        print('::%s::%s' % (kind, msg))
    else:
        print('%s: %s' % (kind.upper(), msg))


def breakdown(aab, top=12):
    """Bytes comprimidos por carpeta: base/assets/Mapa, base/lib/arm64-v8a, base/dex..."""
    sizes = collections.Counter()
    with zipfile.ZipFile(aab) as zf:
        for info in zf.infolist():
            parts = info.filename.split('/')
            key = '/'.join(parts[:3]) if len(parts) > 3 else '/'.join(parts[:-1]) or parts[0]
            sizes[key] += info.compress_size
    return sizes.most_common(top), sum(sizes.values())


def max_download_bytes(aab, bundletool, java):
    workdir = tempfile.mkdtemp(prefix='download-size-')
    try:
        apks = os.path.join(workdir, 'app.apks')
        subprocess.check_call([java, '-jar', bundletool, 'build-apks',
                               '--bundle=' + aab, '--output=' + apks, '--overwrite'])
        out = subprocess.check_output([java, '-jar', bundletool, 'get-size', 'total',
                                       '--apks=' + apks]).decode('utf-8')
    finally:
        shutil.rmtree(workdir, ignore_errors=True)
    # Salida de get-size total:
    #   MIN,MAX
    #   80123456,84123456
    rows = [l.strip() for l in out.splitlines() if l.strip()]
    header = rows[0].split(',')
    values = rows[-1].split(',')
    return int(values[header.index('MAX')])


def main(argv):
    parser = argparse.ArgumentParser(description='Descarga maxima desde Play contra el tope.')
    parser.add_argument('aab')
    parser.add_argument('--bundletool', required=True, help='ruta a bundletool-all-<version>.jar')
    parser.add_argument('--java', default='java')
    args = parser.parse_args(argv)

    folders, total = breakdown(args.aab)
    download = max_download_bytes(args.aab, args.bundletool, args.java)
    mb = download / 1e6

    lines = [
        '### Tamano del AAB',
        '',
        'Descarga maxima desde Play: **%.1f MB** (aviso %d MB, tope %d MB; Play topa en 200 MB).'
        % (mb, WARN_MB, FAIL_MB),
        '',
        'AAB: %.1f MB en disco. Peso comprimido por carpeta:' % (os.path.getsize(args.aab) / 1e6),
        '',
        '```',
    ]
    for key, size in folders:
        lines.append('%-36s %7.1f MB %5.1f%%' % (key, size / 1e6, 100.0 * size / (total or 1)))
    lines.append('```')
    print('\n'.join(lines))
    summary = os.environ.get('GITHUB_STEP_SUMMARY')
    if summary:
        with open(summary, 'a', encoding='utf-8') as f:
            f.write('\n'.join(lines) + '\n\n')

    if mb >= FAIL_MB:
        annotate('error', 'La descarga maxima es de %.1f MB y el tope es %d MB. Play rechaza'
                 ' la app desde 200 MB: revisa el desglose del resumen.' % (mb, FAIL_MB))
        return 1
    if mb >= WARN_MB:
        annotate('warning', 'La descarga maxima es de %.1f MB: ya paso el aviso de %d MB.'
                 ' Mira el desglose antes de agregar assets.' % (mb, WARN_MB))
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
