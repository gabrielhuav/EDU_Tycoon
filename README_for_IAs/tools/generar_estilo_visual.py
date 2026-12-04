"""Genera los PNG de decoración del mapa y los íconos del HUD.

Todo se dibuja por código (sin arte de terceros) a 4x y se reduce con
filtro LANCZOS para tener bordes suaves. Uso, desde la raíz del repo:

    python README_for_IAs/tools/generar_estilo_visual.py

Salida:
    assets/Mapa/Ambientacion/*.png   árboles, arbustos, faroles, bancas, lote
    assets/ui/*.png                íconos del HUD (blancos, se tiñen en código)
"""
from pathlib import Path
import math
import random

from PIL import Image, ImageDraw, ImageFilter

RAIZ = Path(__file__).resolve().parents[2]
DECO = RAIZ / "assets" / "Mapa" / "Ambientacion"
UI = RAIZ / "assets" / "ui"
SS = 4  # supersampling

CONTORNO = (38, 52, 34, 255)


def lienzo(w, h):
    return Image.new("RGBA", (w * SS, h * SS), (0, 0, 0, 0))


def guardar(img, ruta, w, h):
    ruta.parent.mkdir(parents=True, exist_ok=True)
    img.resize((w, h), Image.LANCZOS).save(ruta, optimize=True)
    print("ok", ruta.relative_to(RAIZ))


def elipse(d, cx, cy, rx, ry, color):
    d.ellipse([(cx - rx) * SS, (cy - ry) * SS, (cx + rx) * SS, (cy + ry) * SS], fill=color)


def sombra_suelo(img, cx, cy, rx, ry, alfa=70):
    capa = Image.new("RGBA", img.size, (0, 0, 0, 0))
    elipse(ImageDraw.Draw(capa), cx, cy, rx, ry, (20, 40, 15, alfa))
    capa = capa.filter(ImageFilter.GaussianBlur(3 * SS))
    img.alpha_composite(capa)


# ── Árboles ───────────────────────────────────────────────────────────
def arbol(nombre, oscuro, medio, claro, semilla):
    w, h = 160, 200
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    rnd = random.Random(semilla)
    cx, base = w / 2, h - 18
    sombra_suelo(img, cx + 6, base + 2, 46, 14)

    # Tronco con cara iluminada y cara en sombra
    tw, th = 14, 62
    d.rectangle([(cx - tw / 2 - 2) * SS, (base - th) * SS, (cx + tw / 2 + 2) * SS, (base + 2) * SS], fill=CONTORNO)
    d.rectangle([(cx - tw / 2) * SS, (base - th) * SS, cx * SS, base * SS], fill=(132, 88, 52, 255))
    d.rectangle([cx * SS, (base - th) * SS, (cx + tw / 2) * SS, base * SS], fill=(98, 62, 36, 255))

    # Copa: racimo de círculos (contorno, sombra, medio, luz)
    copa_cy = base - th - 34
    bolas = [(0, 0, 50)] + [
        (rnd.uniform(-38, 38), rnd.uniform(-34, 22), rnd.uniform(24, 34)) for _ in range(7)
    ]
    for dx, dy, r in bolas:
        elipse(d, cx + dx, copa_cy + dy, r + 3, r + 3, CONTORNO)
    for dx, dy, r in bolas:
        elipse(d, cx + dx, copa_cy + dy, r, r, oscuro)
    for dx, dy, r in bolas:
        elipse(d, cx + dx - r * 0.15, copa_cy + dy - r * 0.18, r * 0.82, r * 0.80, medio)
    for dx, dy, r in bolas:
        if dy < 6:
            elipse(d, cx + dx - r * 0.32, copa_cy + dy - r * 0.38, r * 0.42, r * 0.38, claro)
    guardar(img, DECO / f"{nombre}.png", w, h)


def arbusto(nombre, oscuro, medio, claro, semilla):
    w, h = 120, 80
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    rnd = random.Random(semilla)
    cx, cy = w / 2, h - 30
    sombra_suelo(img, cx + 4, h - 14, 48, 11)
    bolas = [(rnd.uniform(-30, 30), rnd.uniform(-8, 6), rnd.uniform(16, 22)) for _ in range(6)]
    for dx, dy, r in bolas:
        elipse(d, cx + dx, cy + dy, r + 3, r + 3, CONTORNO)
    for dx, dy, r in bolas:
        elipse(d, cx + dx, cy + dy, r, r, oscuro)
    for dx, dy, r in bolas:
        elipse(d, cx + dx - r * 0.2, cy + dy - r * 0.2, r * 0.75, r * 0.72, medio)
        elipse(d, cx + dx - r * 0.35, cy + dy - r * 0.4, r * 0.35, r * 0.3, claro)
    guardar(img, DECO / f"{nombre}.png", w, h)


def pino(nombre, oscuro, medio, claro):
    """Conífera en capas: triángulos apilados con lado iluminado y lado en sombra."""
    w, h = 150, 240
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    cx, base = w / 2, h - 14
    sombra_suelo(img, cx + 6, base + 2, 40, 12)
    d.rectangle([(cx - 9) * SS, (base - 40) * SS, (cx + 9) * SS, (base + 2) * SS], fill=CONTORNO)
    d.rectangle([(cx - 7) * SS, (base - 40) * SS, cx * SS, base * SS], fill=(120, 80, 48, 255))
    d.rectangle([cx * SS, (base - 40) * SS, (cx + 7) * SS, base * SS], fill=(90, 58, 34, 255))
    # capas de abajo (anchas) hacia arriba (angostas)
    capas = [(base - 24, 62, 70), (base - 76, 50, 62), (base - 122, 38, 54), (base - 162, 26, 46)]
    for y_base, semi, alto in capas:
        y_top = y_base - alto
        d.polygon([((cx - semi - 4) * SS, (y_base + 3) * SS), (cx * SS, (y_top - 5) * SS),
                   ((cx + semi + 4) * SS, (y_base + 3) * SS)], fill=CONTORNO)
        d.polygon([((cx - semi) * SS, y_base * SS), (cx * SS, y_top * SS), (cx * SS, y_base * SS)], fill=medio)
        d.polygon([(cx * SS, y_top * SS), ((cx + semi) * SS, y_base * SS), (cx * SS, y_base * SS)], fill=oscuro)
        # brillo en el borde izquierdo
        d.polygon([((cx - semi * 0.55) * SS, (y_base - alto * 0.35) * SS), (cx * SS, (y_top + 4) * SS),
                   ((cx - semi * 0.15) * SS, (y_base - alto * 0.30) * SS)], fill=claro)
    guardar(img, DECO / f"{nombre}.png", w, h)


def flores(nombre, colores, semilla):
    """Macizo de flores: matorral bajo con florecitas de colores."""
    w, h = 130, 80
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    rnd = random.Random(semilla)
    cx, cy = w / 2, h - 30
    sombra_suelo(img, cx + 4, h - 14, 52, 10)
    bolas = [(-36 + i * 12 + rnd.uniform(-3, 3), rnd.uniform(-5, 5), rnd.uniform(13, 17)) for i in range(7)]
    for dx, dy, r in bolas:
        elipse(d, cx + dx, cy + dy, r + 3, r * 0.8 + 3, CONTORNO)
    for dx, dy, r in bolas:
        elipse(d, cx + dx, cy + dy, r, r * 0.8, (62, 128, 50, 255))
        elipse(d, cx + dx - r * 0.25, cy + dy - r * 0.25, r * 0.6, r * 0.45, (96, 164, 70, 255))
    for _ in range(18):
        bx, by, br = bolas[rnd.randrange(len(bolas))]  # cada flor sobre una mata
        fx, fy = cx + bx + rnd.uniform(-br, br) * 0.6, cy + by + rnd.uniform(-br, br * 0.3) * 0.6
        color = colores[rnd.randrange(len(colores))]
        for a in range(5):  # cinco pétalos
            ang = a * 2 * math.pi / 5
            elipse(d, fx + 3.4 * math.cos(ang), fy + 3.4 * math.sin(ang), 2.8, 2.8, color)
        elipse(d, fx, fy, 2, 2, (255, 226, 90, 255))
    guardar(img, DECO / f"{nombre}.png", w, h)


# ── Mobiliario ────────────────────────────────────────────────────────
def farol():
    w, h = 48, 200
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    cx, base = w / 2, h - 10
    sombra_suelo(img, cx + 4, base, 14, 5, 60)
    # base y poste
    d.rectangle([(cx - 7) * SS, (base - 12) * SS, (cx + 7) * SS, base * SS], fill=(52, 60, 70, 255))
    d.rectangle([(cx - 3) * SS, (base - 150) * SS, (cx + 3) * SS, base * SS], fill=(70, 80, 92, 255))
    d.rectangle([cx * SS, (base - 150) * SS, (cx + 3) * SS, base * SS], fill=(48, 56, 66, 255))
    # lámpara con halo
    halo = Image.new("RGBA", img.size, (0, 0, 0, 0))
    elipse(ImageDraw.Draw(halo), cx, base - 160, 20, 20, (255, 240, 170, 120))
    img.alpha_composite(halo.filter(ImageFilter.GaussianBlur(4 * SS)))
    d = ImageDraw.Draw(img)
    elipse(d, cx, base - 160, 11, 13, (52, 60, 70, 255))
    elipse(d, cx, base - 161, 8, 10, (255, 244, 196, 255))
    d.rectangle([(cx - 9) * SS, (base - 176) * SS, (cx + 9) * SS, (base - 171) * SS], fill=(52, 60, 70, 255))
    guardar(img, DECO / "farol.png", w, h)


def banca():
    w, h = 120, 80
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    sombra_suelo(img, 62, 62, 46, 9, 60)
    madera, madera_osc, metal = (186, 128, 74, 255), (140, 92, 50, 255), (60, 66, 74, 255)
    # patas
    for x in (26, 92):
        d.line([(x * SS, 46 * SS), (x * SS, 66 * SS)], fill=metal, width=4 * SS)
    # asiento isométrico (paralelogramo)
    d.polygon([(14 * SS, 46 * SS), (90 * SS, 30 * SS), (106 * SS, 38 * SS), (30 * SS, 54 * SS)], fill=madera)
    d.polygon([(30 * SS, 54 * SS), (106 * SS, 38 * SS), (106 * SS, 42 * SS), (30 * SS, 58 * SS)], fill=madera_osc)
    # respaldo
    d.polygon([(14 * SS, 46 * SS), (90 * SS, 30 * SS), (90 * SS, 14 * SS), (14 * SS, 30 * SS)], fill=madera_osc)
    for y in (18, 25):
        d.line([(14 * SS, (y + 16) * SS), (90 * SS, y * SS)], fill=madera, width=3 * SS)
    guardar(img, DECO / "banca.png", w, h)


def lote():
    """Rombo isométrico de terreno en venta (2:1), con borde de banqueta."""
    w, h = 512, 256
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)

    def rombo(m, color):
        d.polygon(
            [(w / 2 * SS, m * SS), ((w - 2 * m) * SS, h / 2 * SS), (w / 2 * SS, (h - m) * SS), (2 * m * SS, h / 2 * SS)],
            fill=color,
        )

    rombo(2, (150, 150, 145, 255))      # banqueta
    rombo(12, (196, 194, 184, 255))
    rombo(22, (170, 128, 84, 255))      # tierra
    rnd = random.Random(7)
    for _ in range(160):
        x, y = rnd.uniform(0.3, 0.7) * w, rnd.uniform(0.3, 0.7) * h
        if abs(x - w / 2) / (w / 2) + abs(y - h / 2) / (h / 2) < 0.78:
            elipse(d, x, y, rnd.uniform(2, 5), rnd.uniform(1, 3), (148, 108, 70, 255))
    guardar(img, DECO / "lote.png", w, h)


def losa(nombre, color):
    """Rombo liso 2:1 para los andadores; se encadenan a lo largo de cada calle."""
    w, h = 128, 64
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    d.polygon([(w / 2 * SS, 0), (w * SS, h / 2 * SS), (w / 2 * SS, h * SS), (0, h / 2 * SS)], fill=color)
    guardar(img, DECO / f"{nombre}.png", w, h)


def letrero_venta():
    w, h = 140, 150
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    sombra_suelo(img, 74, 136, 30, 7, 60)
    for x in (44, 96):
        d.rectangle([(x - 3) * SS, 60 * SS, (x + 3) * SS, 138 * SS], fill=(110, 74, 42, 255))
    d.rounded_rectangle([14 * SS, 12 * SS, 126 * SS, 82 * SS], radius=10 * SS, fill=CONTORNO)
    d.rounded_rectangle([18 * SS, 16 * SS, 122 * SS, 78 * SS], radius=8 * SS, fill=(244, 160, 40, 255))
    d.rounded_rectangle([26 * SS, 24 * SS, 114 * SS, 70 * SS], radius=6 * SS, fill=(255, 248, 230, 255))
    # símbolo de moneda dibujado (sin depender de fuentes)
    elipse(d, 70, 47, 17, 17, (244, 160, 40, 255))
    elipse(d, 70, 47, 12, 12, (255, 214, 90, 255))
    d.rectangle([68 * SS, 36 * SS, 72 * SS, 58 * SS], fill=(160, 96, 20, 255))
    guardar(img, DECO / "letrero_venta.png", w, h)


# ── Íconos del HUD (blancos; se tiñen desde el código) ────────────────
def icono(nombre, dibujar, n=96):
    img = lienzo(n, n)
    dibujar(ImageDraw.Draw(img), n)
    guardar(img, UI / f"{nombre}.png", n, n)


B = (255, 255, 255, 255)
T = (0, 0, 0, 0)


def ic_dinero(d, n):
    # billete con moneda al centro
    d.rounded_rectangle([6 * SS, 22 * SS, 90 * SS, 74 * SS], radius=8 * SS, fill=B)
    d.rounded_rectangle([14 * SS, 30 * SS, 82 * SS, 66 * SS], radius=4 * SS, fill=T)
    elipse(d, 48, 48, 13, 13, B)
    elipse(d, 24, 48, 4, 4, B)
    elipse(d, 72, 48, 4, 4, B)


def ic_alumnos(d, n):
    # birrete
    d.polygon([(48 * SS, 14 * SS), (90 * SS, 32 * SS), (48 * SS, 50 * SS), (6 * SS, 32 * SS)], fill=B)
    d.rectangle([26 * SS, 38 * SS, 70 * SS, 60 * SS], fill=B)
    elipse(d, 48, 60, 22, 9, B)
    d.line([(84 * SS, 34 * SS), (84 * SS, 66 * SS)], fill=B, width=4 * SS)
    elipse(d, 84, 70, 5, 6, B)


def ic_reputacion(d, n):
    pts = []
    for i in range(10):
        r = 44 if i % 2 == 0 else 19
        a = -math.pi / 2 + i * math.pi / 5
        pts.append(((48 + r * math.cos(a)) * SS, (51 + r * math.sin(a)) * SS))
    d.polygon(pts, fill=B)


def ic_reloj(d, n):
    elipse(d, 48, 48, 40, 40, B)
    elipse(d, 48, 48, 32, 32, T)
    d.line([(48 * SS, 48 * SS), (48 * SS, 24 * SS)], fill=B, width=7 * SS)
    d.line([(48 * SS, 48 * SS), (66 * SS, 58 * SS)], fill=B, width=7 * SS)


def ic_menu(d, n):
    for y in (24, 46, 68):
        d.rounded_rectangle([16 * SS, (y - 5) * SS, 80 * SS, (y + 5) * SS], radius=5 * SS, fill=B)


def ic_play(d, n):
    d.polygon([(30 * SS, 16 * SS), (80 * SS, 48 * SS), (30 * SS, 80 * SS)], fill=B)


def ic_rapido(d, n):
    d.polygon([(12 * SS, 20 * SS), (48 * SS, 48 * SS), (12 * SS, 76 * SS)], fill=B)
    d.polygon([(48 * SS, 20 * SS), (84 * SS, 48 * SS), (48 * SS, 76 * SS)], fill=B)


def ic_pausa(d, n):
    d.rounded_rectangle([22 * SS, 18 * SS, 40 * SS, 78 * SS], radius=4 * SS, fill=B)
    d.rounded_rectangle([56 * SS, 18 * SS, 74 * SS, 78 * SS], radius=4 * SS, fill=B)


def ic_centrar(d, n):
    # casita / campus
    d.polygon([(48 * SS, 10 * SS), (88 * SS, 44 * SS), (8 * SS, 44 * SS)], fill=B)
    d.rectangle([18 * SS, 42 * SS, 78 * SS, 84 * SS], fill=B)
    d.rectangle([40 * SS, 56 * SS, 56 * SS, 84 * SS], fill=T)


def ic_zoom_mas(d, n):
    d.rounded_rectangle([42 * SS, 14 * SS, 54 * SS, 82 * SS], radius=5 * SS, fill=B)
    d.rounded_rectangle([14 * SS, 42 * SS, 82 * SS, 54 * SS], radius=5 * SS, fill=B)


def ic_zoom_menos(d, n):
    d.rounded_rectangle([14 * SS, 42 * SS, 82 * SS, 54 * SS], radius=5 * SS, fill=B)


def ic_rival(d, n):
    # escudo
    d.polygon(
        [(48 * SS, 8 * SS), (84 * SS, 20 * SS), (80 * SS, 56 * SS), (48 * SS, 88 * SS), (16 * SS, 56 * SS), (12 * SS, 20 * SS)],
        fill=B,
    )
    d.polygon([(48 * SS, 20 * SS), (72 * SS, 28 * SS), (69 * SS, 54 * SS), (48 * SS, 76 * SS)], fill=T)


def ic_sol(d, n):
    elipse(d, 48, 48, 20, 20, B)
    for i in range(8):
        a = i * math.pi / 4
        d.line([((48 + 28 * math.cos(a)) * SS, (48 + 28 * math.sin(a)) * SS),
                ((48 + 42 * math.cos(a)) * SS, (48 + 42 * math.sin(a)) * SS)], fill=B, width=8 * SS)


def ic_luna(d, n):
    elipse(d, 46, 50, 38, 38, B)
    elipse(d, 66, 36, 32, 32, T)


# ── Construcción y luz nocturna ───────────────────────────────────────
def andamio():
    """Andamio isométrico (dos caras frontales de una caja) para edificios en obra."""
    w, h = 512, 420
    img = lienzo(w, h)
    d = ImageDraw.Draw(img)
    izq, abajo, der, alto, y_lado = (6, 0), (256, 0), (506, 0), 230, 285
    base = {"izq": (6, 285), "abajo": (256, 410), "der": (506, 285)}
    poste, poste_osc, tabla = (244, 190, 60, 255), (196, 140, 30, 255), (176, 124, 72, 255)

    def linea(p, q, color, ancho):
        d.line([(p[0] * SS, p[1] * SS), (q[0] * SS, q[1] * SS)], fill=CONTORNO, width=(ancho + 3) * SS)
        d.line([(p[0] * SS, p[1] * SS), (q[0] * SS, q[1] * SS)], fill=color, width=ancho * SS)

    for a, b in [(base["izq"], base["abajo"]), (base["abajo"], base["der"])]:
        # tablones horizontales (siguen la pendiente de la cara)
        for k in range(0, 4):
            dy = 30 + k * 62
            linea((a[0], a[1] - dy), (b[0], b[1] - dy), tabla, 7)
        # diagonales
        for k in range(3):
            y0, y1 = 30 + k * 62, 30 + (k + 1) * 62
            t0, t1 = (0.0, 1.0) if k % 2 == 0 else (1.0, 0.0)
            p = (a[0] + (b[0] - a[0]) * t0, a[1] + (b[1] - a[1]) * t0 - y0)
            q = (a[0] + (b[0] - a[0]) * t1, a[1] + (b[1] - a[1]) * t1 - y1)
            linea(p, q, poste_osc, 4)
        # postes verticales
        for t in (0.0, 0.33, 0.66, 1.0):
            x, y = a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t
            linea((x, y), (x, y - alto), poste, 6)
    guardar(img, DECO / "andamio.png", w, h)


def halo():
    """Resplandor radial blanco (se tiñe en amarillo y se pinta en modo aditivo)."""
    n = 128
    img = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    px = img.load()
    for y in range(n):
        for x in range(n):
            r = math.hypot(x - n / 2 + 0.5, y - n / 2 + 0.5) / (n / 2)
            a = max(0.0, 1.0 - r) ** 2
            px[x, y] = (255, 255, 255, int(255 * a))
    ruta = DECO / "halo.png"
    img.save(ruta, optimize=True)
    print("ok", ruta.relative_to(RAIZ))


if __name__ == "__main__":
    verde = ((52, 112, 46, 255), (82, 150, 62, 255), (132, 190, 86, 255))
    arbol("arbol_verde", *verde, semilla=1)
    arbol("arbol_verde2", (44, 100, 52, 255), (70, 138, 70, 255), (118, 178, 96, 255), semilla=2)
    arbol("arbol_otono", (168, 76, 34, 255), (214, 112, 46, 255), (244, 168, 82, 255), semilla=3)
    arbol("cerezo", (206, 102, 146, 255), (238, 146, 182, 255), (255, 206, 224, 255), semilla=6)
    pino("pino", (32, 92, 62, 255), (52, 124, 80, 255), (104, 170, 112, 255))
    pino("pino2", (40, 100, 56, 255), (64, 136, 72, 255), (122, 182, 100, 255))
    flores("flores_calidas", [(232, 70, 70, 255), (250, 200, 60, 255), (255, 140, 60, 255)], semilla=7)
    flores("flores_frias", [(160, 100, 220, 255), (255, 255, 255, 255), (240, 120, 170, 255)], semilla=8)
    arbusto("arbusto", *verde, semilla=4)
    arbusto("arbusto_flores", (52, 112, 46, 255), (82, 150, 62, 255), (238, 128, 150, 255), semilla=5)
    farol()
    banca()
    lote()
    letrero_venta()
    losa("andador_borde", (150, 152, 150, 255))
    losa("andador", (204, 202, 194, 255))
    andamio()
    halo()
    for nombre, fn in [
        ("ic_sol", ic_sol), ("ic_luna", ic_luna),
        ("ic_dinero", ic_dinero), ("ic_alumnos", ic_alumnos), ("ic_reputacion", ic_reputacion),
        ("ic_reloj", ic_reloj), ("ic_menu", ic_menu), ("ic_play", ic_play), ("ic_rapido", ic_rapido),
        ("ic_pausa", ic_pausa), ("ic_centrar", ic_centrar), ("ic_zoom_mas", ic_zoom_mas),
        ("ic_zoom_menos", ic_zoom_menos), ("ic_rival", ic_rival),
    ]:
        icono(nombre, fn)
