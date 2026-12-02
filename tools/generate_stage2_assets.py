#!/usr/bin/env python3
# =============================================================================
#  THE LAST REMNANT - Generator Stage 2: PERPUSTAKAAN ARSIP (aset sementara)
#  Bagian   : World (peta perpustakaan + 6 ruangan), musuh Penghapus, kotak teka-teki
#  Minggu   : W4
#
#  Cara pakai (dari root repo):
#      python3 tools/generate_stage2_assets.py
#  Butuh: Python 3 + Pillow. Berdiri sendiri (tidak meng-import generator lain).
#
#  Hasil:
#    assets/maps/perpus_tiles.png            tileset perpustakaan horor (16x16)
#    assets/maps/perpustakaan_arsip.tmx      peta Stage 2 (buka & edit di Tiled)
#    assets/sprites/penghapus.png            musuh kertas tanpa wajah (16x24, 4 arah x 4 frame)
#    assets/sprites/puzzle_box.png           kotak panah di meja (tertutup)
#    assets/sprites/puzzle_box_open.png      kotak panah (terbuka)
#    assets/ui/puzzle_panel.png              tutup kotak (layar teka-teki)
#    assets/ui/puzzle_dial_sel.png           cincin sorot lambang yang dipilih
#    assets/ui/puzzle_emblem_kenang|sesal|rindu.png  3 lambang amulet (daun, akar, bunga) yang berputar
#    assets/sfx/dial.wav, unlock.wav, rustle.wav
#    docs/preview_perpustakaan_arsip.png     pratinjau seluruh peta
#    docs/perpustakaan/*.png                 pratinjau aula + tiap ruangan (diperbesar 2x)
#
#  Tata letak peta (136 x 34 tile):
#    x 0-43   : AULA (lorong tengah / hub) dengan 6 pintu
#    x 56-71  : Ruang I  Lobi & Katalog     (y 0-11)   | Ruang IV Arsip Bawah   (y 22-33)
#    x 88-103 : Ruang II Ruang Koran        (y 0-11)   | Ruang V  Ruang Kerja   (y 22-33)
#    x 120-135: Ruang III Ruang Rekaman     (y 0-11)   | Ruang VI Lift Akar     (y 22-33)
#  Jarak antar-ruang sengaja lebar supaya kamera tidak memperlihatkan ruang lain.
#
#  Peta boleh diedit langsung di Tiled. Jalankan ulang script ini HANYA jika ingin
#  mengulang dari awal (hasil edit Tiled akan tertimpa).
# =============================================================================
import math
import os
import random
import struct
import sys
import wave
from xml.sax.saxutils import escape as xml_escape

from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
ASSETS = os.path.join(ROOT, "assets")
DOCS = os.path.join(ROOT, "docs")

T = 16
COLS = 8
MARGIN, SPACING = 1, 2


def out(*parts):
    path = os.path.join(ASSETS, *parts)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    return path


# =============================================================================
# 0. ALAT GAMBAR
# =============================================================================
OUTLINE = (20, 16, 26, 255)


def rgba(c, a=255):
    return c if len(c) == 4 else (c[0], c[1], c[2], a)


def px(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), rgba(c))


def blend(img, x, y, c, a):
    """Campur warna c dengan alpha a (0..1) di atas piksel yang ada."""
    if not (0 <= x < img.width and 0 <= y < img.height):
        return
    r, g, b, al = img.getpixel((x, y))
    if al == 0:
        img.putpixel((x, y), (c[0], c[1], c[2], int(255 * a)))
        return
    img.putpixel((x, y), (int(r + (c[0] - r) * a), int(g + (c[1] - g) * a), int(b + (c[2] - b) * a), al))


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(img, x, y, c)


def noise(img, x0, y0, x1, y1, colors, weights=None):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(img, x, y, random.choices(colors, weights=weights)[0])


def hline(img, x0, x1, y, c):
    for x in range(x0, x1 + 1):
        px(img, x, y, c)


def vline(img, x, y0, y1, c):
    for y in range(y0, y1 + 1):
        px(img, x, y, c)


def outline(img, color=OUTLINE):
    src = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if src.getpixel((x, y))[3] != 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < img.width and 0 <= ny < img.height and src.getpixel((nx, ny))[3] > 120:
                    img.putpixel((x, y), color)
                    break


def shade(img, k, warm=0.0, cool=0.0):
    """Gelap/terangkan tile. warm = cahaya lilin, cool = bayangan biru."""
    res = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = img.getpixel((x, y))
            if a == 0:
                continue
            r = r * k + warm * 26
            g = g * k + warm * 12
            b = b * k + cool * 10 - warm * 4
            res.putpixel((x, y), (max(0, min(255, int(r))), max(0, min(255, int(g))), max(0, min(255, int(b))), a))
    return res


def walk(img, x, y, steps, color, hi=None, thick=1, drift=(0, 1)):
    """Garis acak (akar, retakan). drift = arah dominan."""
    for _ in range(steps):
        for t in range(thick):
            px(img, x + t, y, color)
        if hi:
            px(img, x, y - 1, hi)
        x += random.choice((-1, 0, 0, 1)) + drift[0]
        y += random.choice((0, 0, 1)) * drift[1] + (random.choice((-1, 0, 0, 1)) if drift[1] == 0 else 0)
    return x, y


# =============================================================================
# 1. PALET: perpustakaan tua yang gelap, lembap, dan dililit akar Kalpataru
# =============================================================================
VOID = (8, 6, 12)
WOOD = [(70, 46, 38), (60, 39, 33), (80, 54, 44)]
WOOD_SEAM = (34, 22, 22)
STONE = [(66, 66, 76), (58, 58, 68), (74, 72, 82)]
GROUT = (34, 32, 42)
CHECK_A = [(58, 54, 70), (54, 50, 66)]
CHECK_B = [(30, 28, 40), (28, 26, 36)]
CARPET = [(80, 22, 32), (72, 18, 28), (88, 26, 36)]
CARPET_MOTIF = (122, 90, 50)
RUG = [(40, 62, 62), (34, 54, 56), (46, 70, 70)]
GRATE = [(58, 62, 70), (50, 54, 62)]
WALLTOP = [(30, 26, 38), (26, 22, 34), (34, 30, 42)]
PANEL = [(66, 42, 36), (58, 36, 32), (74, 48, 40)]
PAPERWALL = [(62, 42, 60), (56, 38, 54)]
STONEWALL = [(58, 58, 66), (50, 50, 58), (66, 64, 72)]
BOOKS = [(120, 40, 44), (52, 74, 104), (132, 108, 62), (64, 92, 64), (92, 64, 108), (150, 138, 116), (88, 56, 40)]
PAPER = [(176, 168, 148), (160, 152, 134), (190, 184, 166)]
INK = (26, 22, 34)
BRASS = [(158, 124, 62), (196, 162, 88), (110, 84, 44)]
IRON = [(52, 54, 64), (78, 80, 92), (36, 38, 46)]
ROOT = [(92, 54, 88), (122, 74, 114), (66, 40, 70)]
GLOW = (120, 236, 224)
FLAME = [(255, 196, 92), (255, 238, 168), (232, 120, 48)]
WAX = (226, 214, 186)
BLOOD = (84, 18, 26)


# =============================================================================
# 2. TILE
#    Lantai dibuat 3 tingkat cahaya (_0 gelap, _1 remang, _2 terkena lilin) supaya
#    peta terasa gelap dengan "kolam" cahaya di sekitar lilin, tanpa shader.
# =============================================================================
painters = []        # (nama, fungsi)  urutan = urutan di tileset


def tile(name):
    def deco(fn):
        painters.append((name, fn))
        return fn
    return deco


def new():
    return Image.new("RGBA", (T, T), (0, 0, 0, 0))


# ---------------------------------------------------------------- lantai dasar
def f_wood(t, worn=False):
    for row in range(4):
        y0 = row * 4
        c = random.choice(WOOD)
        rect(t, 0, y0, 15, y0 + 3, c)
        for _ in range(4):
            px(t, random.randrange(16), y0 + random.randrange(3), random.choice(WOOD))
        hline(t, 0, 15, y0 + 3, WOOD_SEAM)
        j = (row * 7 + 3) % 16
        vline(t, j, y0, y0 + 2, WOOD_SEAM)
    if worn:
        x, y = random.randrange(2, 8), random.randrange(2, 6)
        for _ in range(9):
            px(t, x, y, (24, 16, 18))
            x += random.choice((1, 1, 0)); y += random.choice((0, 1))
        px(t, 3, 1, (120, 110, 100)); px(t, 12, 9, (120, 110, 100))


def f_stone(t, wet=False):
    noise(t, 0, 0, 15, 15, STONE, [5, 3, 2])
    for y in (7, 15):
        hline(t, 0, 15, y, GROUT)
    for x in (5, 13):
        vline(t, x, 0, 6, GROUT)
    for x in (1, 9):
        vline(t, x, 8, 14, GROUT)
    px(t, random.randrange(16), random.randrange(16), (88, 86, 96))
    if wet:
        d = ImageDraw.Draw(t)
        d.ellipse([4, 7, 11, 11], fill=(44, 48, 64, 255))
        hline(t, 6, 8, 8, (76, 86, 112))


def f_check(t, cracked=False):
    for y in range(16):
        for x in range(16):
            a = ((x // 8) + (y // 8)) % 2 == 0
            px(t, x, y, random.choice(CHECK_A if a else CHECK_B))
    hline(t, 0, 15, 0, (28, 24, 36)); vline(t, 0, 0, 15, (28, 24, 36))
    if cracked:
        x, y = 2, 4
        for _ in range(12):
            px(t, x, y, (18, 14, 24)); x += 1; y += random.choice((-1, 0, 1))
            y = max(1, min(14, y))


def f_carpet(t, worn=False):
    noise(t, 0, 0, 15, 15, CARPET, [5, 3, 2])
    for (cx, cy) in ((4, 4), (12, 12)):
        px(t, cx, cy - 1, CARPET_MOTIF); px(t, cx - 1, cy, CARPET_MOTIF)
        px(t, cx + 1, cy, CARPET_MOTIF); px(t, cx, cy + 1, CARPET_MOTIF)
        px(t, cx, cy, (70, 16, 24))
    for (cx, cy) in ((12, 4), (4, 12)):
        px(t, cx, cy, (128, 92, 52))
    if worn:
        d = ImageDraw.Draw(t)
        d.ellipse([5, 7, 10, 11], fill=WOOD[1] + (255,))
        for x in range(5, 11):
            px(t, x, 6, (78, 20, 28))
        px(t, 7, 9, WOOD_SEAM)


def f_rug(t):
    noise(t, 0, 0, 15, 15, RUG, [5, 3, 2])
    for i in range(0, 16, 4):
        px(t, i, i, (120, 100, 60)); px(t, 15 - i, i, (120, 100, 60))
    px(t, 7, 7, (150, 40, 44)); px(t, 8, 8, (150, 40, 44))


def f_felt(t):
    """Karpet peredam suara ruang rekaman: ungu-kelabu bergaris."""
    noise(t, 0, 0, 15, 15, [(46, 40, 58), (42, 36, 52), (50, 44, 62)], [5, 3, 2])
    for x in range(1, 16, 3):
        vline(t, x, 0, 15, (36, 30, 46))
    px(t, random.randrange(16), random.randrange(16), (70, 30, 40))


def f_grate(t):
    rect(t, 0, 0, 15, 15, GRATE[0])
    for y in range(1, 16, 3):
        for x in range(1, 16, 3):
            rect(t, x, y, x + 1, y + 1, (16, 16, 22))
    hline(t, 0, 15, 0, (84, 88, 98)); vline(t, 0, 0, 15, (84, 88, 98))
    for _ in range(4):
        px(t, random.randrange(16), random.randrange(16), (110, 60, 40))


FLOOR_TYPES = {
    "wood": lambda t: f_wood(t),
    "woodb": lambda t: f_wood(t, True),
    "stone": lambda t: f_stone(t),
    "stonew": lambda t: f_stone(t, True),
    "check": lambda t: f_check(t),
    "checkc": lambda t: f_check(t, True),
    "carpet": lambda t: f_carpet(t),
    "carpetw": lambda t: f_carpet(t, True),
    "rug": f_rug,
    "felt": lambda t: f_felt(t),
    "grate": f_grate,
}
LEVELS = {0: (0.46, 0.0, 1.0), 1: (0.66, 0.2, 0.4), 2: (0.88, 0.6, 0.0)}
_floor_cache = {}


def floor_base(kind):
    if kind not in _floor_cache:
        t = new()
        FLOOR_TYPES[kind](t)
        _floor_cache[kind] = t
    return _floor_cache[kind]


for _k in FLOOR_TYPES:
    for _lv, (_m, _w, _c) in LEVELS.items():
        def _make(t, k=_k, m=_m, w=_w, c=_c):
            t.paste(shade(floor_base(k), m, w, c))
        painters.append((f"{_k}_{_lv}", _make))


@tile("void")
def t_void(t):
    rect(t, 0, 0, 15, 15, VOID)


# ---------------------------------------------------------------- dinding
@tile("wall_top")
def t_wall_top(t):
    noise(t, 0, 0, 15, 15, WALLTOP, [5, 3, 2])
    for _ in range(3):
        px(t, random.randrange(16), random.randrange(16), (44, 38, 54))


@tile("panel")
def t_panel(t):
    noise(t, 0, 0, 15, 15, PANEL, [5, 3, 2])
    rect(t, 0, 0, 15, 1, (40, 26, 26)); hline(t, 0, 15, 2, (96, 66, 50))
    rect(t, 2, 4, 13, 12, (52, 32, 28))
    hline(t, 2, 13, 4, (86, 58, 46)); vline(t, 2, 4, 12, (86, 58, 46))
    rect(t, 0, 14, 15, 15, (36, 22, 22))


@tile("paperwall")
def t_paperwall(t):
    noise(t, 0, 0, 15, 15, PAPERWALL, [6, 4])
    for y in range(1, 13, 4):
        for x in range((y // 4) % 2 * 2, 16, 4):
            px(t, x, y, (86, 62, 82)); px(t, x + 1, y + 1, (78, 56, 74))
    rect(t, 10, 3, 13, 7, (150, 140, 124)); px(t, 13, 8, (150, 140, 124)); px(t, 9, 4, (120, 110, 98))
    vline(t, 4, 6, 12, (40, 28, 40))   # tetesan lembap
    rect(t, 0, 14, 15, 15, (36, 22, 22))


@tile("paperwall_scrawl")
def t_paperwall_scrawl(t):
    t_paperwall(t)
    # coretan tulisan tangan putih (petunjuk di dinding)
    for y in (4, 7, 10):
        x = 2
        while x < 14:
            if random.random() < 0.7:
                px(t, x, y + random.choice((0, 1)), (220, 214, 196))
            x += 1


@tile("stonewall")
def t_stonewall(t):
    noise(t, 0, 0, 15, 15, STONEWALL, [5, 3, 2])
    for y in (5, 11):
        hline(t, 0, 15, y, GROUT)
    vline(t, 7, 0, 4, GROUT); vline(t, 3, 6, 10, GROUT); vline(t, 12, 6, 10, GROUT); vline(t, 9, 12, 15, GROUT)
    for x in range(0, 16, 3):
        if random.random() < 0.5:
            vline(t, x, 12, 12 + random.randrange(3), (52, 74, 56))   # lumut
    rect(t, 0, 15, 15, 15, (30, 30, 36))


@tile("pipes")
def t_pipes(t):
    t_stonewall(t)
    rect(t, 0, 3, 15, 5, IRON[0]); hline(t, 0, 15, 3, IRON[1])
    rect(t, 9, 0, 11, 15, IRON[0]); vline(t, 9, 0, 15, IRON[1])
    rect(t, 8, 3, 12, 6, IRON[2]); px(t, 10, 4, (120, 60, 40))
    vline(t, 11, 7, 12, (40, 60, 70))   # tetes air


def _shelf_books(t, y0, y1, gap=0.08):
    x = 1
    while x < 15:
        w = random.choice((1, 1, 2))
        if random.random() < gap:
            x += w
            continue
        top = y0 + random.randrange(0, 2)
        c = random.choice(BOOKS)
        rect(t, x, top, min(14, x + w - 1), y1, c)
        px(t, x, top, tuple(min(255, v + 30) for v in c))
        x += w


@tile("shelf_hi")
def t_shelf_hi(t):
    rect(t, 0, 0, 15, 15, (44, 28, 26))
    rect(t, 0, 0, 15, 2, (74, 48, 38)); hline(t, 0, 15, 0, (96, 66, 50))
    _shelf_books(t, 4, 8)
    rect(t, 0, 9, 15, 10, (74, 48, 38))
    _shelf_books(t, 12, 15)
    vline(t, 0, 0, 15, (60, 38, 32)); vline(t, 15, 0, 15, (36, 22, 22))


@tile("shelf_lo")
def t_shelf_lo(t):
    rect(t, 0, 0, 15, 15, (44, 28, 26))
    _shelf_books(t, 0, 4)
    rect(t, 0, 5, 15, 6, (74, 48, 38))
    _shelf_books(t, 8, 12)
    rect(t, 0, 13, 15, 15, (52, 34, 28)); hline(t, 0, 15, 13, (80, 54, 42))
    vline(t, 0, 0, 15, (60, 38, 32)); vline(t, 15, 0, 15, (36, 22, 22))


@tile("shelf_empty")
def t_shelf_empty(t):
    rect(t, 0, 0, 15, 15, (40, 26, 24))
    rect(t, 0, 5, 15, 6, (74, 48, 38))
    _shelf_books(t, 1, 4, gap=0.6)
    _shelf_books(t, 9, 12, gap=0.7)
    rect(t, 0, 13, 15, 15, (52, 34, 28))
    d = ImageDraw.Draw(t)   # sarang laba-laba
    d.line([(1, 7), (7, 12)], fill=(170, 170, 176, 160)); d.line([(1, 12), (6, 7)], fill=(170, 170, 176, 140))
    d.arc([0, 6, 8, 14], 0, 360, fill=(170, 170, 176, 110))


def _window(t, top):
    rect(t, 0, 0, 15, 15, (40, 26, 24))
    rect(t, 3, 0, 12, 15, (22, 30, 56))
    if top:
        rect(t, 0, 0, 15, 3, (40, 26, 24))
        d = ImageDraw.Draw(t)
        d.pieslice([3, 0, 12, 9], 180, 360, fill=(22, 30, 56, 255))
    for y in range(16):
        if random.random() < 0.3:
            px(t, random.randrange(4, 12), y, (90, 110, 160))
    vline(t, 7, 0, 15, (30, 20, 20)); vline(t, 8, 0, 15, (56, 38, 32))
    hline(t, 3, 12, 8, (30, 20, 20))
    # retakan kaca
    x, y = 5, 2 if top else 0
    for _ in range(10):
        px(t, x, y, (200, 210, 236)); x += random.choice((0, 1)); y += 1
    vline(t, 2, 0, 15, (66, 44, 36)); vline(t, 13, 0, 15, (66, 44, 36))


@tile("window_hi")
def t_window_hi(t):
    _window(t, True)


@tile("window_lo")
def t_window_lo(t):
    _window(t, False)
    rect(t, 1, 13, 14, 15, (66, 44, 36))


# kaca patri 2x2: siluet beruang Brown Teddy yang retak, mata merah
def _stained():
    s = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    rect(s, 0, 0, 31, 31, (40, 26, 24))
    d = ImageDraw.Draw(s)
    d.rectangle([3, 4, 28, 31], fill=(20, 14, 22, 255))
    d.pieslice([3, 0, 28, 18], 180, 360, fill=(20, 14, 22, 255))
    panes = [(120, 24, 36), (70, 30, 90), (150, 96, 40), (96, 20, 46), (60, 40, 96)]
    for y in range(4, 31, 5):
        for x in range(4, 28, 5):
            c = random.choice(panes)
            rect(s, x, y, x + 3, y + 3, c)
    # beruang
    d.ellipse([10, 6, 21, 16], fill=(92, 56, 34, 255))
    d.ellipse([8, 4, 12, 8], fill=(92, 56, 34, 255)); d.ellipse([19, 4, 23, 8], fill=(92, 56, 34, 255))
    d.ellipse([9, 15, 22, 30], fill=(92, 56, 34, 255))
    px(s, 13, 10, (255, 40, 40)); px(s, 18, 10, (255, 40, 40))
    px(s, 13, 11, (160, 20, 20)); px(s, 18, 11, (160, 20, 20))
    hline(s, 14, 17, 13, (40, 20, 14))
    # retakan besar
    x, y = 6, 5
    for _ in range(30):
        px(s, x, y, (210, 214, 230)); x += random.choice((0, 1, 1)); y += 1
        if y > 30:
            break
    return s


_SG = None


def stained_part(i, j):
    global _SG
    if _SG is None:
        _SG = _stained()
    return _SG.crop((i * 16, j * 16, i * 16 + 16, j * 16 + 16))


for _n, (_i, _j) in {"sg_tl": (0, 0), "sg_tr": (1, 0), "sg_bl": (0, 1), "sg_br": (1, 1)}.items():
    painters.append((_n, lambda t, i=_i, j=_j: t.paste(stained_part(i, j))))


# ---------------------------------------------------------------- pintu & plakat
GLYPHS = {
    "I": ["#", "#", "#", "#", "#"],
    "V": ["#.#", "#.#", "#.#", "#.#", ".#."],
}


def _numeral(t, text, cx, y0, color):
    w = sum(len(GLYPHS[c][0]) + 1 for c in text) - 1
    x = cx - w // 2
    for c in text:
        g = GLYPHS[c]
        for gy, row in enumerate(g):
            for gx, ch in enumerate(row):
                if ch == "#":
                    px(t, x + gx, y0 + gy, color)
        x += len(g[0]) + 1


ROMAN = {1: "I", 2: "II", 3: "III", 4: "IV", 5: "V", 6: "VI"}
for _n in range(1, 7):
    def _plaque(t, n=_n):
        t_panel(t)
        rect(t, 2, 4, 13, 12, BRASS[2]); rect(t, 3, 5, 12, 11, BRASS[0])
        hline(t, 3, 12, 5, BRASS[1])
        _numeral(t, ROMAN[n], 8, 6, (40, 26, 18))
    painters.append((f"plaque_{_n}", _plaque))


@tile("door_wood")
def t_door_wood(t):
    t_panel(t)
    rect(t, 2, 1, 13, 15, (24, 14, 14))
    rect(t, 3, 2, 12, 15, (64, 38, 30))
    for x in (5, 8, 11):
        vline(t, x, 2, 15, (46, 28, 24))
    hline(t, 3, 12, 5, IRON[2]); hline(t, 3, 12, 12, IRON[2])
    px(t, 10, 9, BRASS[1]); px(t, 10, 10, BRASS[0]); px(t, 11, 9, BRASS[2])
    hline(t, 3, 12, 15, (10, 8, 12))


@tile("door_iron")
def t_door_iron(t):
    t_stonewall(t)
    rect(t, 2, 1, 13, 15, (6, 6, 10))
    for i, y in enumerate(range(3, 16, 3)):      # anak tangga turun ke gelap
        hline(t, 4, 11, y, (24 + i * 6, 24 + i * 6, 32 + i * 6))
    for x in range(3, 13, 2):
        vline(t, x, 1, 15, IRON[1])
    hline(t, 2, 13, 1, IRON[1]); hline(t, 2, 13, 8, IRON[0])
    px(t, 11, 9, (130, 70, 40))


@tile("exit_l")
def t_exit_l(t):
    t_wall_top(t)
    rect(t, 4, 0, 15, 15, (6, 4, 8))
    vline(t, 3, 0, 15, (60, 40, 34)); hline(t, 4, 15, 0, (40, 28, 26))


@tile("exit_r")
def t_exit_r(t):
    t_wall_top(t)
    rect(t, 0, 0, 11, 15, (6, 4, 8))
    vline(t, 12, 0, 15, (60, 40, 34)); hline(t, 0, 11, 0, (40, 28, 26))


@tile("entr_l")
def t_entr_l(t):
    t_wall_top(t)
    rect(t, 2, 2, 15, 13, (50, 30, 26)); rect(t, 3, 3, 15, 12, (66, 40, 32))
    vline(t, 15, 2, 13, (24, 14, 14))
    walk(t, 2, 4, 10, ROOT[0], ROOT[1], 2, (1, 0))


@tile("entr_r")
def t_entr_r(t):
    t_wall_top(t)
    rect(t, 0, 2, 13, 13, (50, 30, 26)); rect(t, 0, 3, 12, 12, (66, 40, 32))
    walk(t, 0, 9, 12, ROOT[0], ROOT[1], 2, (1, 0))
    px(t, 2, 7, BRASS[1])


# gerbang akar 3x3 (pintu VI, Lift Akar)
def _root_gate():
    s = Image.new("RGBA", (48, 48), (0, 0, 0, 0))
    noise(s, 0, 0, 47, 47, WALLTOP, [5, 3, 2])
    d = ImageDraw.Draw(s)
    d.rectangle([6, 14, 41, 47], fill=(8, 6, 12, 255))
    d.pieslice([6, 2, 41, 30], 180, 360, fill=(8, 6, 12, 255))
    for x in range(8, 41, 4):
        vline(s, x, 8 if 14 < x < 34 else 14, 47, IRON[0]); vline(s, x + 1, 14, 47, IRON[2])
    hline(s, 6, 41, 30, IRON[1])
    random.seed(606)
    for _ in range(9):
        x, y = random.randrange(4, 44), random.randrange(0, 10)
        walk(s, x, y, 40, ROOT[0], ROOT[1], 2, (0, 1))
    for (gx, gy) in ((14, 22), (31, 18), (22, 36), (37, 40), (9, 38)):
        d.ellipse([gx - 2, gy - 2, gx + 2, gy + 2], fill=ROOT[2] + (255,))
        px(s, gx, gy, GLOW); px(s, gx - 1, gy, (80, 170, 170))
    return s


_RG = None


def gate_part(i, j):
    global _RG
    if _RG is None:
        _RG = _root_gate()
    return _RG.crop((i * 16, j * 16, i * 16 + 16, j * 16 + 16))


for _j in range(3):
    for _i in range(3):
        painters.append((f"rg_{_i}{_j}", lambda t, i=_i, j=_j: t.paste(gate_part(i, j))))


# patung Brown Teddy 3x3 di tengah aula: retak, dijahit benang merah, dililit akar
def _statue():
    s = Image.new("RGBA", (48, 48), (0, 0, 0, 0))
    d = ImageDraw.Draw(s)
    d.rectangle([4, 34, 43, 46], fill=(70, 68, 78, 255))           # alas batu
    d.rectangle([4, 34, 43, 35], fill=(96, 94, 104, 255))
    d.rectangle([4, 45, 43, 46], fill=(40, 38, 48, 255))
    fur = (104, 66, 40); fur_d = (78, 48, 30); fur_l = (128, 84, 52)
    d.ellipse([10, 16, 37, 40], fill=fur + (255,))                 # badan
    d.ellipse([13, 2, 34, 22], fill=fur + (255,))                  # kepala
    d.ellipse([10, 0, 18, 8], fill=fur + (255,)); d.ellipse([29, 0, 37, 8], fill=fur + (255,))
    d.ellipse([12, 2, 16, 6], fill=fur_d + (255,)); d.ellipse([31, 2, 35, 6], fill=fur_d + (255,))
    d.ellipse([19, 12, 28, 19], fill=(170, 130, 96, 255))         # moncong
    px(s, 23, 13, INK); px(s, 24, 13, INK)
    rect(s, 17, 9, 18, 10, (20, 16, 22))                           # mata kancing
    rect(s, 29, 9, 30, 10, (40, 10, 10))                           # mata yang copot: lubang merah
    d.ellipse([6, 22, 14, 32], fill=fur_d + (255,)); d.ellipse([33, 22, 41, 32], fill=fur_d + (255,))
    d.ellipse([14, 34, 22, 40], fill=fur_d + (255,)); d.ellipse([25, 34, 33, 40], fill=fur_d + (255,))
    d.ellipse([17, 22, 30, 34], fill=fur_l + (255,))              # perut
    # retakan + jahitan benang merah
    x, y = 22, 18
    for i in range(18):
        px(s, x, y, (30, 18, 16))
        if i % 2 == 0:
            px(s, x - 1, y, (196, 40, 44)); px(s, x + 1, y, (196, 40, 44))
        x += random.choice((-1, 0, 1)); y += 1
    random.seed(77)
    for _ in range(4):
        walk(s, random.randrange(6, 42), 46, 30, ROOT[0], ROOT[1], 2, (0, -1))
    outline(s)
    return s


_ST = None


def statue_part(i, j):
    global _ST
    if _ST is None:
        _ST = _statue()
    return _ST.crop((i * 16, j * 16, i * 16 + 16, j * 16 + 16))


for _j in range(3):
    for _i in range(3):
        painters.append((f"st_{_i}{_j}", lambda t, i=_i, j=_j: t.paste(statue_part(i, j))))


# ---------------------------------------------------------------- perabot (latar transparan)
def _wide(w, h, fn):
    """Gambar objek lebar lalu potong per tile."""
    s = Image.new("RGBA", (w * 16, h * 16), (0, 0, 0, 0))
    fn(s)
    return s


def _table(s, papers=False):
    rect(s, 1, 3, 30, 12, (86, 56, 40)); hline(s, 1, 30, 3, (112, 76, 54)); rect(s, 1, 12, 30, 13, (52, 32, 26))
    rect(s, 2, 14, 3, 15, (40, 24, 20)); rect(s, 28, 14, 29, 15, (40, 24, 20))
    if papers:
        for (x, y) in ((4, 5), (12, 6), (20, 4)):
            rect(s, x, y, x + 7, y + 5, PAPER[1]); hline(s, x + 1, x + 6, y + 1, INK); hline(s, x + 1, x + 4, y + 3, (90, 86, 80))
    else:
        rect(s, 5, 5, 12, 10, PAPER[2]); vline(s, 8, 5, 10, (150, 140, 120))   # buku terbuka
        for y in (6, 8):
            hline(s, 6, 7, y, (120, 110, 100)); hline(s, 9, 11, y, (120, 110, 100))
        rect(s, 22, 6, 23, 9, WAX); px(s, 22, 5, FLAME[0]); px(s, 22, 4, FLAME[1])
    outline(s)


_TABLE = None
_TABLEP = None


def table_part(i, papers):
    global _TABLE, _TABLEP
    if papers:
        if _TABLEP is None:
            _TABLEP = _wide(2, 1, lambda s: _table(s, True))
        src = _TABLEP
    else:
        if _TABLE is None:
            _TABLE = _wide(2, 1, _table)
        src = _TABLE
    return src.crop((i * 16, 0, i * 16 + 16, 16))


painters += [("table_l", lambda t: t.paste(table_part(0, False))),
             ("table_r", lambda t: t.paste(table_part(1, False))),
             ("tablep_l", lambda t: t.paste(table_part(0, True))),
             ("tablep_r", lambda t: t.paste(table_part(1, True)))]


@tile("chair")
def t_chair(t):
    rect(t, 4, 3, 11, 5, (70, 44, 34)); rect(t, 4, 6, 11, 11, (90, 58, 42))
    rect(t, 4, 12, 5, 14, (50, 30, 26)); rect(t, 10, 12, 11, 14, (50, 30, 26))
    outline(t)


@tile("chair_fallen")
def t_chair_fallen(t):
    rect(t, 2, 8, 12, 11, (90, 58, 42)); rect(t, 10, 4, 12, 8, (70, 44, 34))
    rect(t, 2, 12, 3, 13, (50, 30, 26))
    outline(t)


def _desk(s):
    rect(s, 1, 2, 30, 12, (74, 36, 30)); hline(s, 1, 30, 2, (106, 56, 44)); rect(s, 1, 12, 30, 14, (46, 22, 20))
    rect(s, 4, 4, 10, 9, PAPER[0]); hline(s, 5, 9, 5, INK); hline(s, 5, 8, 7, INK)
    rect(s, 13, 5, 15, 7, (20, 20, 30)); px(s, 14, 4, (60, 60, 80))                # tinta
    rect(s, 23, 6, 25, 10, (40, 70, 50)); rect(s, 21, 3, 27, 5, (60, 110, 70))      # lampu hijau
    px(s, 24, 4, (200, 240, 160))
    rect(s, 17, 8, 20, 10, (220, 214, 196)); px(s, 18, 9, INK)                     # kartu nama
    outline(s)


_DESK = None


def desk_part(i):
    global _DESK
    if _DESK is None:
        _DESK = _wide(2, 1, _desk)
    return _DESK.crop((i * 16, 0, i * 16 + 16, 16))


painters += [("desk_l", lambda t: t.paste(desk_part(0))), ("desk_r", lambda t: t.paste(desk_part(1)))]


def _counter(s):
    rect(s, 0, 2, 47, 13, (62, 40, 34)); hline(s, 0, 47, 2, (96, 66, 50)); rect(s, 0, 11, 47, 13, (40, 26, 24))
    rect(s, 6, 4, 13, 9, PAPER[1]); hline(s, 7, 12, 5, INK); hline(s, 7, 10, 7, INK)       # catatan pustakawan
    rect(s, 20, 5, 24, 8, BRASS[0]); px(s, 22, 4, BRASS[1])                                  # bel
    for x in range(30, 44, 3):
        rect(s, x, 4 + random.randrange(2), x + 1, 9, random.choice(BOOKS))
    outline(s)


_CTR = None


def counter_part(i):
    global _CTR
    if _CTR is None:
        _CTR = _wide(3, 1, _counter)
    return _CTR.crop((i * 16, 0, i * 16 + 16, 16))


for _i in range(3):
    painters.append((f"counter_{_i}", lambda t, i=_i: t.paste(counter_part(i))))


def _catalog(top):
    def fn(t):
        rect(t, 0, 0, 15, 15, (78, 52, 36))
        vline(t, 0, 0, 15, (100, 70, 50)); vline(t, 15, 0, 15, (44, 28, 22))
        if top:
            rect(t, 0, 0, 15, 2, (56, 36, 28)); hline(t, 0, 15, 0, (110, 78, 56))
        for y in range(3 if top else 0, 16, 5):
            for x in (2, 9):
                rect(t, x, y, x + 4, y + 3, (98, 66, 46)); hline(t, x, x + 4, y + 3, (52, 34, 26))
                px(t, x + 2, y + 2, BRASS[1]); px(t, x + 1, y + 1, PAPER[0])
    return fn


painters += [("catalog_hi", _catalog(True)), ("catalog_lo", _catalog(False))]


def _fallen_shelf(s):
    rect(s, 1, 4, 30, 11, (60, 38, 32)); hline(s, 1, 30, 4, (90, 60, 46)); rect(s, 1, 11, 30, 12, (36, 22, 20))
    for x in range(3, 29, 6):
        vline(s, x, 5, 10, (40, 26, 22))
    for _ in range(14):
        x, y = random.randrange(0, 31), random.choice((2, 3, 12, 13, 14))
        rect(s, x, y, x + 1, y + 1, random.choice(BOOKS))
    outline(s)


_FS = None


def fs_part(i):
    global _FS
    if _FS is None:
        _FS = _wide(2, 1, _fallen_shelf)
    return _FS.crop((i * 16, 0, i * 16 + 16, 16))


painters += [("fshelf_l", lambda t: t.paste(fs_part(0))), ("fshelf_r", lambda t: t.paste(fs_part(1)))]


@tile("books")
def t_books(t):
    for (x, y) in ((3, 9), (8, 11), (5, 5)):
        c = random.choice(BOOKS)
        rect(t, x, y, x + 4, y + 2, c); hline(t, x, x + 4, y, tuple(min(255, v + 30) for v in c))
    outline(t)


@tile("book_mountain")
def t_book_mountain(t):
    """Tumpukan buku setinggi dada: buku-buku mendatar ditumpuk miring."""
    dark = [tuple(int(v * 0.75) for v in c) for c in BOOKS]
    d = ImageDraw.Draw(t)
    d.ellipse([0, 11, 15, 15], fill=(14, 12, 18, 150))
    y = 13
    while y > 2:
        w = random.randrange(9, 14)
        x = random.randrange(1, 16 - w)
        c = random.choice(dark)
        rect(t, x, y - 1, x + w - 1, y, c)
        hline(t, x, x + w - 1, y - 1, tuple(min(255, v + 28) for v in c))
        px(t, x + w - 1, y, PAPER[1])
        y -= 2
    outline(t)


@tile("paper_a")
def t_paper_a(t):
    for (x, y, w, h) in ((2, 3, 5, 4), (9, 9, 5, 4)):
        rect(t, x, y, x + w, y + h, random.choice(PAPER))
        hline(t, x + 1, x + w - 1, y + 1, (110, 104, 96))
        hline(t, x + 1, x + w - 2, y + 3, (110, 104, 96))


@tile("paper_b")
def t_paper_b(t):
    rect(t, 6, 5, 11, 10, PAPER[0]); hline(t, 7, 10, 6, INK)
    rect(t, 3, 11, 6, 13, PAPER[1])
    px(t, 13, 3, PAPER[2]); px(t, 12, 3, PAPER[2])


@tile("ink")
def t_ink(t):
    d = ImageDraw.Draw(t)
    d.ellipse([3, 5, 11, 11], fill=(16, 14, 24, 220))
    for (x, y) in ((12, 4), (2, 12), (13, 12), (9, 2)):
        px(t, x, y, (16, 14, 24))


@tile("crack")
def t_crack(t):
    x, y = 1, 6
    for _ in range(16):
        px(t, x, y, (10, 8, 14)); px(t, x, y + 1, (40, 36, 46))
        x += 1; y = max(1, min(14, y + random.choice((-1, 0, 1))))


@tile("candle")
def t_candle(t):
    for r in (7, 5, 3):                                # pendar cahaya
        d = ImageDraw.Draw(t)
        d.ellipse([8 - r, 6 - r, 8 + r, 6 + r], fill=(255, 170, 70, 26 + (7 - r) * 10))
    rect(t, 7, 9, 8, 14, (60, 50, 44)); rect(t, 4, 14, 11, 15, (50, 40, 36))
    hline(t, 4, 11, 9, (70, 60, 52))
    for x in (4, 8, 11):
        rect(t, x, 6, x, 8, WAX); px(t, x, 5, FLAME[0]); px(t, x, 4, FLAME[1])


@tile("candle_floor")
def t_candle_floor(t):
    d = ImageDraw.Draw(t)
    d.ellipse([1, 2, 15, 15], fill=(255, 170, 70, 30))
    for (x, h) in ((5, 4), (8, 6), (11, 3)):
        rect(t, x, 13 - h, x + 1, 13, WAX); px(t, x, 12 - h, FLAME[0]); px(t, x, 11 - h, FLAME[1])
    hline(t, 3, 13, 14, (200, 190, 160))


@tile("root_a")
def t_root_a(t):
    walk(t, 0, 5, 18, ROOT[0], ROOT[1], 2, (1, 0))
    walk(t, 6, 6, 8, ROOT[2], None, 1, (0, 1))


@tile("root_b")
def t_root_b(t):
    walk(t, 4, 0, 18, ROOT[0], ROOT[1], 2, (0, 1))
    walk(t, 5, 8, 9, ROOT[2], None, 1, (1, 0))


@tile("root_node")
def t_root_node(t):
    walk(t, 0, 8, 7, ROOT[0], ROOT[1], 2, (1, 0))
    walk(t, 15, 9, 7, ROOT[0], ROOT[1], 2, (-1, 0))
    d = ImageDraw.Draw(t)
    d.ellipse([3, 3, 13, 13], fill=(120, 236, 224, 40))
    d.ellipse([5, 5, 11, 11], fill=ROOT[2] + (255,))
    px(t, 8, 8, GLOW); px(t, 7, 8, (90, 190, 186)); px(t, 8, 7, (90, 190, 186))


@tile("news_board")
def t_news_board(t):
    t_paperwall(t)
    rect(t, 1, 2, 14, 12, (110, 84, 56))
    for (x, y) in ((2, 3), (8, 4), (3, 8)):
        rect(t, x, y, x + 5, y + 3, PAPER[random.randrange(3)])
        hline(t, x + 1, x + 4, y + 1, INK)
        px(t, x + 2, y, (200, 40, 40))
    px(t, 11, 9, (200, 40, 40)); rect(t, 10, 9, 13, 11, PAPER[1])


@tile("news_rack")
def t_news_rack(t):
    rect(t, 1, 3, 14, 13, (66, 44, 34)); hline(t, 1, 14, 3, (94, 64, 48))
    for y in (5, 9):
        hline(t, 2, 13, y, (40, 26, 22))
        for x in range(2, 13, 3):
            rect(t, x, y + 1, x + 2, y + 3, PAPER[random.randrange(3)])
    rect(t, 2, 14, 3, 15, (40, 24, 20)); rect(t, 12, 14, 13, 15, (40, 24, 20))
    outline(t)


@tile("tape_shelf")
def t_tape_shelf(t):
    rect(t, 0, 0, 15, 15, (40, 30, 30))
    for y0 in (1, 6, 11):
        hline(t, 0, 15, y0 + 4, (70, 50, 40))
        for x in range(1, 15, 3):
            c = random.choice([(60, 110, 70), (150, 40, 40), (50, 80, 140), (200, 170, 60), (30, 30, 34)])
            rect(t, x, y0, x + 1, y0 + 3, (24, 24, 28)); px(t, x, y0 + 1, c); px(t, x + 1, y0 + 1, c)
    vline(t, 0, 0, 15, (60, 44, 38)); vline(t, 15, 0, 15, (24, 18, 18))


def _deck(s):
    rect(s, 1, 4, 30, 13, (60, 50, 46)); hline(s, 1, 30, 4, (90, 80, 72)); rect(s, 1, 13, 30, 14, (34, 28, 28))
    d = ImageDraw.Draw(s)
    for cx in (9, 22):
        d.ellipse([cx - 4, 5, cx + 4, 12], fill=(30, 30, 34, 255))
        d.ellipse([cx - 1, 7, cx + 1, 10], fill=(150, 150, 160, 255))
    hline(s, 9, 22, 6, (90, 60, 40))   # pita
    for x in range(12, 20, 2):
        px(s, x, 11, (200, 60, 60) if x == 12 else (180, 180, 160))
    outline(s)


_DECK = None


def deck_part(i):
    global _DECK
    if _DECK is None:
        _DECK = _wide(2, 1, _deck)
    return _DECK.crop((i * 16, 0, i * 16 + 16, 16))


painters += [("deck_l", lambda t: t.paste(deck_part(0))), ("deck_r", lambda t: t.paste(deck_part(1)))]


@tile("speaker")
def t_speaker(t):
    rect(t, 3, 1, 12, 14, (58, 40, 32)); hline(t, 3, 12, 1, (86, 62, 48))
    d = ImageDraw.Draw(t)
    d.ellipse([5, 3, 10, 7], fill=(24, 22, 26, 255)); d.ellipse([4, 8, 11, 13], fill=(24, 22, 26, 255))
    px(t, 7, 10, (70, 70, 76))
    outline(t)


def _generator(s):
    rect(s, 1, 2, 30, 13, (64, 78, 66)); hline(s, 1, 30, 2, (96, 112, 96)); rect(s, 1, 12, 30, 14, (36, 44, 38))
    d = ImageDraw.Draw(s)
    d.ellipse([4, 4, 11, 11], fill=(200, 196, 170, 255)); d.line([(7, 8), (10, 5)], fill=(160, 30, 30, 255))
    for x in range(15, 28, 3):
        vline(s, x, 4, 10, (40, 50, 42))
    rect(s, 26, 0, 28, 4, IRON[0])
    outline(s)


_GEN = None


def gen_part(i):
    global _GEN
    if _GEN is None:
        _GEN = _wide(2, 1, _generator)
    return _GEN.crop((i * 16, 0, i * 16 + 16, 16))


painters += [("gen_l", lambda t: t.paste(gen_part(0))), ("gen_r", lambda t: t.paste(gen_part(1)))]


@tile("fusebox")
def t_fusebox(t):
    t_stonewall(t)
    rect(t, 2, 1, 13, 14, (80, 86, 92)); rect(t, 3, 2, 12, 13, (46, 50, 56))
    for i, c in enumerate([(200, 50, 50), (220, 190, 60), (60, 100, 200)]):
        x = 4 + i * 3
        rect(t, x, 5, x + 1, 10, (20, 20, 24)); px(t, x, 4, c); px(t, x + 1, 4, c)
    px(t, 11, 12, (255, 60, 60))


@tile("chalk_l")
def t_chalk_l(t):
    t_panel(t)
    rect(t, 1, 2, 15, 12, (36, 52, 44)); hline(t, 1, 15, 2, (80, 60, 44)); hline(t, 1, 15, 12, (80, 60, 44))
    for y in (4, 6, 9):
        for x in range(3, 15):
            if random.random() < 0.6:
                px(t, x, y, (200, 210, 200))
    d = ImageDraw.Draw(t)
    d.ellipse([3, 7, 7, 11], outline=(200, 210, 200, 255))


@tile("chalk_r")
def t_chalk_r(t):
    t_panel(t)
    rect(t, 0, 2, 14, 12, (36, 52, 44)); hline(t, 0, 14, 2, (80, 60, 44)); hline(t, 0, 14, 12, (80, 60, 44))
    for x in range(1, 13):                       # "EXIT" dicoret
        px(t, x, 6, (200, 210, 200))
    d = ImageDraw.Draw(t)
    d.line([(1, 4), (12, 9)], fill=(220, 90, 90, 255))
    for y in (9, 10):
        for x in range(2, 10):
            if random.random() < 0.5:
                px(t, x, y, (190, 200, 190))


@tile("coat")
def t_coat(t):
    t_panel(t)
    px(t, 8, 1, BRASS[1])
    d = ImageDraw.Draw(t)
    d.polygon([(4, 3), (12, 3), (13, 14), (3, 14)], fill=(214, 214, 206, 255))
    vline(t, 8, 4, 14, (170, 170, 164)); px(t, 6, 8, (60, 60, 70)); px(t, 10, 8, (60, 60, 70))
    hline(t, 3, 13, 14, (150, 150, 144))


@tile("photos")
def t_photos(t):
    t_panel(t)
    for (x, y, w, h) in ((2, 3, 5, 5), (9, 2, 5, 7)):
        rect(t, x, y, x + w, y + h, BRASS[2]); rect(t, x + 1, y + 1, x + w - 1, y + h - 1, (130, 120, 104))
    px(t, 4, 5, INK); px(t, 11, 4, INK); px(t, 12, 4, INK)
    ImageDraw.Draw(t).line([(9, 2), (14, 9)], fill=(160, 20, 20, 255))   # wajah dicoret


@tile("locker")
def t_locker(t):
    rect(t, 0, 0, 15, 15, (60, 72, 66))
    vline(t, 7, 0, 15, (30, 36, 34)); vline(t, 8, 0, 15, (84, 98, 90))
    for y in (2, 4, 6):
        hline(t, 2, 5, y, (34, 40, 38)); hline(t, 10, 13, y, (34, 40, 38))
    px(t, 6, 9, BRASS[1]); px(t, 9, 9, BRASS[1])
    rect(t, 0, 14, 15, 15, (36, 42, 40))


@tile("root_wall")
def t_root_wall(t):
    noise(t, 0, 0, 15, 15, [(40, 26, 44), (34, 22, 38)], [6, 4])
    for _ in range(3):
        walk(t, random.randrange(16), 0, 18, ROOT[0], ROOT[1], 2, (0, 1))
    walk(t, 0, 8, 16, IRON[0], None, 1, (1, 0))      # kabel
    if random.random() < 0.7:
        x, y = random.randrange(3, 13), random.randrange(3, 13)
        px(t, x, y, GLOW); px(t, x + 1, y, (80, 170, 170))


@tile("lift_rail")
def t_lift_rail(t):
    rect(t, 0, 10, 15, 13, IRON[0]); hline(t, 0, 15, 10, IRON[1]); hline(t, 0, 15, 13, IRON[2])
    for x in range(1, 16, 3):
        vline(t, x, 0, 9, IRON[1])
    walk(t, 0, 2, 16, ROOT[0], ROOT[1], 1, (1, 0))


@tile("lift_bar")
def t_lift_bar(t):
    rect(t, 6, 0, 9, 15, IRON[0]); vline(t, 6, 0, 15, IRON[1]); vline(t, 9, 0, 15, IRON[2])
    for y in range(1, 16, 4):
        hline(t, 5, 10, y, IRON[1])


@tile("lift_panel")
def t_lift_panel(t):
    rect(t, 3, 1, 12, 14, IRON[0]); rect(t, 4, 2, 11, 13, (30, 32, 38))
    px(t, 6, 4, (255, 60, 60)); px(t, 9, 4, (60, 220, 90))
    for y in (7, 9, 11):
        rect(t, 6, y, 9, y, (150, 150, 160))
    rect(t, 5, 12, 10, 12, (220, 200, 90))   # celah kartu
    outline(t)


def _heart(s):
    d = ImageDraw.Draw(s)
    d.ellipse([1, 1, 30, 30], fill=(120, 236, 224, 30))
    d.ellipse([5, 6, 27, 28], fill=ROOT[2] + (255,))
    d.ellipse([8, 8, 24, 24], fill=ROOT[0] + (255,))
    random.seed(9)
    for _ in range(6):
        walk(s, 16, 16, 14, ROOT[1], None, 2, (random.choice((-1, 1)), random.choice((-1, 1))))
    d.ellipse([13, 13, 19, 19], fill=(80, 200, 190, 255)); px(s, 16, 15, (220, 255, 250))
    outline(s)


_HEART = None


def heart_part(i, j):
    global _HEART
    if _HEART is None:
        _HEART = _wide(2, 2, _heart)
    return _HEART.crop((i * 16, j * 16, i * 16 + 16, j * 16 + 16))


for _n, (_i, _j) in {"heart_tl": (0, 0), "heart_tr": (1, 0), "heart_bl": (0, 1), "heart_br": (1, 1)}.items():
    painters.append((_n, lambda t, i=_i, j=_j: t.paste(heart_part(i, j))))


@tile("small_table")
def t_small_table(t):
    rect(t, 2, 6, 13, 12, (86, 56, 40)); hline(t, 2, 13, 6, (112, 76, 54)); rect(t, 2, 12, 13, 13, (52, 32, 26))
    rect(t, 3, 14, 4, 15, (40, 24, 20)); rect(t, 11, 14, 12, 15, (40, 24, 20))
    outline(t)


@tile("research")
def t_research(t):
    d = ImageDraw.Draw(t)
    d.ellipse([0, 0, 15, 15], fill=(255, 200, 120, 26))
    rect(t, 2, 6, 13, 13, (60, 40, 30)); hline(t, 2, 13, 6, (90, 62, 46))
    rect(t, 3, 4, 9, 10, PAPER[2]); rect(t, 6, 3, 12, 9, PAPER[0])
    for y in (5, 7):
        hline(t, 7, 11, y, INK)
    ImageDraw.Draw(t).line([(4, 8), (6, 6)], fill=(40, 30, 50, 255))     # sketsa panah
    px(t, 6, 5, (40, 30, 50))
    outline(t)


# ---------------------------------------------------------------- layer atas (overhead)
@tile("cobweb_l")
def t_cobweb_l(t):
    d = ImageDraw.Draw(t)
    c = (176, 176, 186, 150)
    for a in range(0, 90, 18):
        r = math.radians(a)
        d.line([(0, 0), (int(15 * math.cos(r)), int(15 * math.sin(r)))], fill=c)
    for rr in (5, 9, 13):
        d.arc([-rr, -rr, rr, rr], 0, 90, fill=c)


@tile("cobweb_r")
def t_cobweb_r(t):
    t_cobweb_l(t)
    t.paste(t.transpose(Image.FLIP_LEFT_RIGHT))


@tile("chandelier")
def t_chandelier(t):
    d = ImageDraw.Draw(t)
    d.ellipse([0, 0, 15, 15], fill=(255, 170, 70, 34))
    d.ellipse([3, 4, 12, 11], outline=BRASS[2] + (255,))
    vline(t, 8, 0, 7, IRON[1])
    for (x, y) in ((3, 7), (12, 7), (8, 3), (8, 11)):
        px(t, x, y, WAX); px(t, x, y - 1, FLAME[1])


@tile("hang_root")
def t_hang_root(t):
    for x in (3, 9, 13):
        walk(t, x, 0, 9 + random.randrange(5), ROOT[0], None, 1, (0, 1))
    px(t, 9, 10, GLOW)


@tile("hang_paper")
def t_hang_paper(t):
    hline(t, 0, 15, 1, (150, 140, 120))
    for x in (2, 9):
        rect(t, x, 2, x + 4, 8, PAPER[random.randrange(3)]); hline(t, x + 1, x + 3, 4, INK)


NAMES = [n for n, _ in painters]
TID = {n: i for i, n in enumerate(NAMES)}
SOLID = {
    "void", "wall_top", "panel", "paperwall", "paperwall_scrawl", "stonewall", "pipes", "shelf_hi", "shelf_lo",
    "shelf_empty", "window_hi", "window_lo", "sg_tl", "sg_tr", "sg_bl", "sg_br", "door_wood", "door_iron",
    "exit_l", "exit_r", "entr_l", "entr_r", "table_l", "table_r", "tablep_l", "tablep_r", "desk_l", "desk_r",
    "counter_0", "counter_1", "counter_2", "catalog_hi", "catalog_lo", "fshelf_l", "fshelf_r", "book_mountain",
    "news_board", "news_rack", "tape_shelf", "deck_l", "deck_r", "speaker", "gen_l", "gen_r", "fusebox",
    "chalk_l", "chalk_r", "coat", "photos", "locker", "root_wall", "lift_rail", "lift_bar", "lift_panel",
    "heart_tl", "heart_tr", "heart_bl", "heart_br", "small_table", "candle",
} | {f"plaque_{n}" for n in range(1, 7)} | {f"rg_{i}{j}" for i in range(3) for j in range(3)} \
  | {f"st_{i}{j}" for i in range(3) for j in range(3)}


def build_tileset():
    random.seed(4040)
    tiles = []
    for name, fn in painters:
        t = new()
        fn(t)
        tiles.append(t)
    rows = math.ceil(len(tiles) / COLS)
    w = MARGIN * 2 + COLS * T + (COLS - 1) * SPACING
    h = MARGIN * 2 + rows * T + (rows - 1) * SPACING
    sheet = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for i, t in enumerate(tiles):
        x = MARGIN + (i % COLS) * (T + SPACING)
        y = MARGIN + (i // COLS) * (T + SPACING)
        sheet.paste(t, (x, y))
        for k in range(T):  # extrude 1px (anti garis antar tile)
            sheet.putpixel((x - 1, y + k), t.getpixel((0, k)))
            sheet.putpixel((x + T, y + k), t.getpixel((T - 1, k)))
            sheet.putpixel((x + k, y - 1), t.getpixel((k, 0)))
            sheet.putpixel((x + k, y + T), t.getpixel((k, T - 1)))
    sheet.save(out("maps", "perpus_tiles.png"))
    return sheet, tiles, w, h


# =============================================================================
# 3. SPRITE: Penghapus, kotak panah
# =============================================================================
def build_penghapus():
    """Sosok kertas tanpa wajah. 4 kolom frame x 4 baris arah (bawah, kiri, kanan, atas)."""
    sheet = Image.new("RGBA", (64, 96), (0, 0, 0, 0))
    paper, fold, dark = (222, 216, 198), (186, 178, 160), (150, 142, 126)
    for row in range(4):
        for f in range(4):
            s = Image.new("RGBA", (16, 24), (0, 0, 0, 0))
            d = ImageDraw.Draw(s)
            bob = (0, -1, 0, -1)[f]
            sway = (0, 1, 0, -1)[f]
            # badan: lembaran kertas bertumpuk, ujung bawah sobek & berkibar
            d.polygon([(4, 9 + bob), (11, 9 + bob), (12 + sway, 21), (3 + sway, 21)], fill=paper + (255,))
            for x in range(3 + sway, 13 + sway):
                if (x + f) % 2 == 0:
                    px(s, x, 22, paper)
            hline(s, 4, 11, 13 + bob, fold); hline(s, 4, 11, 17 + bob, fold)
            # tulisan yang tersisa (garis tinta pudar)
            for y in (11, 15, 19):
                for x in range(5, 11):
                    if random.random() < 0.45:
                        px(s, x, y + bob, (110, 104, 96))
            # lengan kertas panjang dengan ujung bernoda tinta
            arm = (1, 0, 1, 2)[f]
            if row in (0, 3):
                d.line([(4, 11 + bob), (2, 16 + arm)], fill=fold + (255,), width=2)
                d.line([(11, 11 + bob), (13, 16 + (2 - arm))], fill=fold + (255,), width=2)
                px(s, 2, 17 + arm, INK); px(s, 13, 17 + (2 - arm), INK)
            else:
                hx = 3 if row == 1 else 12
                d.line([(8, 11 + bob), (hx, 15 + arm)], fill=fold + (255,), width=2)
                px(s, hx, 16 + arm, INK)
            # kepala: oval kertas kusut TANPA wajah
            d.ellipse([4, 1 + bob, 11, 9 + bob], fill=paper + (255,))
            if row == 0:
                # wajah yang "terhapus": bekas gosokan abu-abu + tetes tinta
                hline(s, 5, 10, 4 + bob, (170, 164, 150)); hline(s, 6, 9, 5 + bob, (156, 150, 138))
                hline(s, 5, 10, 6 + bob, (176, 170, 156))
                px(s, 8, 7 + bob, INK); px(s, 8, 8 + bob, (60, 54, 66))
            elif row == 3:
                for y in (3, 5, 7):
                    hline(s, 5, 10, y + bob, dark)            # punggung: tulisan tangan
            else:
                px(s, 4 if row == 1 else 11, 5 + bob, fold)
            outline(s, (40, 34, 44, 255))
            sheet.paste(s, (f * 16, row * 24), s)
    sheet.save(out("sprites", "penghapus.png"))


def build_box_sprites():
    def box(opened):
        s = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        wood, wood_d, wood_l = (92, 58, 40), (62, 38, 28), (124, 84, 58)
        if opened:
            rect(s, 2, 1, 13, 5, wood_d); hline(s, 2, 13, 1, wood)        # tutup terbuka ke belakang
            rect(s, 3, 2, 12, 4, (40, 24, 20))
        rect(s, 2, 6, 13, 14, wood); hline(s, 2, 13, 6, wood_l); hline(s, 2, 13, 14, wood_d)
        rect(s, 1, 5 if not opened else 6, 14, 6 if not opened else 6, BRASS[0])
        if opened:
            rect(s, 4, 7, 11, 9, (70, 20, 30))                              # bantalan beludru
            px(s, 7, 8, (200, 200, 210)); px(s, 8, 8, (220, 220, 230))       # sisa kilau perak
        else:
            for x in (4, 8, 12):                                         # tiga medali mini
                ImageDraw.Draw(s).ellipse([x - 2, 8, x + 1, 11], fill=BRASS[1] + (255,), outline=(60, 40, 20, 255))
                px(s, x - 1, 8, (214, 56, 48))
        outline(s)
        return s

    box(False).save(out("sprites", "puzzle_box.png"))
    box(True).save(out("sprites", "puzzle_box_open.png"))


def build_puzzle_ui():
    # tutup kotak besar (144x72): kayu tua, bingkai kuningan, ukiran akar & beruang kecil
    w, h = 144, 72
    p = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(p)
    d.rounded_rectangle([0, 0, w - 1, h - 1], 6, fill=(58, 36, 28, 255))
    d.rounded_rectangle([3, 3, w - 4, h - 4], 5, fill=(84, 54, 38, 255))
    for y in range(6, h - 6, 3):
        for x in range(6, w - 6):
            if random.random() < 0.18:
                px(p, x, y, (96, 64, 46))
    d.rounded_rectangle([3, 3, w - 4, h - 4], 5, outline=BRASS[0] + (255,), width=2)
    for (cx, cy) in ((8, 8), (w - 9, 8), (8, h - 9), (w - 9, h - 9)):
        d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=BRASS[1] + (255,))
    # cekungan lubang tempat lambang: sedikit lebih besar dari medali supaya terlihat "terpasang"
    # tiga lubang lambang
    for cx in (36, 72, 108):
        d.ellipse([cx - 15, 20, cx + 15, 50], fill=(30, 18, 16, 255))
    # plat kuningan kecil berlogo beruang (Brown Teddy)
    rect(p, 64, 56, 80, 66, BRASS[2]); rect(p, 65, 57, 79, 65, BRASS[0])
    d.ellipse([68, 59, 76, 65], fill=INK + (255,))
    d.ellipse([67, 57, 70, 60], fill=INK + (255,)); d.ellipse([74, 57, 77, 60], fill=INK + (255,))
    p.save(out("ui", "puzzle_panel.png"))

    # cincin sorot untuk lambang yang sedang dipilih (tidak ikut berputar)
    sel = Image.new("RGBA", (36, 36), (0, 0, 0, 0))
    ds = ImageDraw.Draw(sel)
    ds.ellipse([0, 0, 35, 35], outline=(255, 214, 110, 120), width=1)
    ds.ellipse([1, 1, 34, 34], outline=(255, 236, 160, 255), width=2)
    sel.save(out("ui", "puzzle_dial_sel.png"))

    # tiga lambang amulet yang mengisi lubang tutup kotak. Tanda panah merah-emas di tepi = arah lambang.
    for name, symbol in (("kenang", _leaf), ("sesal", _root), ("rindu", _flower)):
        emblem(symbol).save(out("ui", f"puzzle_emblem_{name}.png"))


GOLD = (238, 202, 112)
GOLD_D = (70, 44, 26)


def emblem(symbol):
    """Medali kuningan 32x32 (diputar oleh PuzzleUI di sekitar titik tengahnya)."""
    s = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(s)
    d.ellipse([0, 0, 31, 31], fill=(60, 40, 20, 255))
    d.ellipse([1, 1, 30, 30], fill=(176, 138, 66, 255))
    d.arc([1, 1, 30, 30], 190, 260, fill=(236, 204, 120, 255), width=2)     # kilau kiri-atas
    d.arc([1, 1, 30, 30], 10, 80, fill=(120, 88, 40, 255), width=2)         # bayangan kanan-bawah
    d.ellipse([5, 5, 26, 26], fill=(46, 28, 20, 255))
    d.ellipse([6, 6, 25, 25], fill=(92, 60, 40, 255))
    for a in range(0, 360, 30):                                             # gerigi halus di cincin
        r = math.radians(a)
        px(s, int(15.5 + 13 * math.cos(r)), int(15.5 + 13 * math.sin(r)), (132, 100, 48))
    symbol(s, d)
    # tanda panah di tepi atas (penunjuk arah)
    d.polygon([(15, 0), (16, 0), (21, 7), (10, 7)], fill=(255, 228, 140, 255), outline=(60, 30, 16, 255))
    d.polygon([(15, 3), (16, 3), (18, 6), (13, 6)], fill=(214, 56, 48, 255))
    return s


def _leaf(s, d):
    d.polygon([(16, 8), (21, 13), (21, 18), (16, 25), (11, 18), (11, 13)], fill=GOLD + (255,), outline=GOLD_D + (255,))
    vline(s, 16, 9, 24, GOLD_D)
    for y, w in ((13, 3), (16, 4), (19, 3)):
        px(s, 16 - w + 1, y - 1, GOLD_D); px(s, 16 + w - 1, y - 1, GOLD_D)
        px(s, 16 - w + 2, y, GOLD_D); px(s, 16 + w - 2, y, GOLD_D)


def _root(s, d):
    d.ellipse([13, 8, 18, 13], fill=GOLD + (255,), outline=GOLD_D + (255,))
    for (a, b) in (((16, 12), (16, 18)), ((16, 17), (11, 23)), ((16, 17), (21, 23)), ((16, 18), (16, 25)),
                   ((11, 23), (9, 25)), ((21, 23), (23, 25)), ((13, 20), (12, 24))):
        d.line([a, b], fill=GOLD + (255,), width=2)
    px(s, 15, 14, GOLD_D); px(s, 16, 20, GOLD_D)


def _flower(s, d):
    cx, cy = 15.5, 16.5
    for i, a in enumerate((-90, -18, 54, 126, 198)):
        r = math.radians(a)
        x, y = cx + 4.6 * math.cos(r), cy + 4.6 * math.sin(r)
        rr = 3.4 if i == 0 else 3.0
        d.ellipse([x - rr, y - rr, x + rr, y + rr], fill=GOLD + (255,), outline=GOLD_D + (255,))
    d.ellipse([cx - 2.2, cy - 2.2, cx + 2.2, cy + 2.2], fill=(200, 70, 64, 255), outline=GOLD_D + (255,))


# =============================================================================
# 4. SFX
# =============================================================================
RATE = 22050


def write_wav(name, samples):
    with wave.open(out("sfx", f"{name}.wav"), "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 30000)) for s in samples))


def tone(freq, dur, vol=0.4, shape="square", decay=8.0):
    n = int(RATE * dur)
    res, phase = [], 0.0
    for i in range(n):
        phase += freq / RATE
        if shape == "square":
            v = 1 if (phase % 1) < 0.5 else -1
        elif shape == "tri":
            v = 4 * abs((phase % 1) - 0.5) - 1
        else:
            v = math.sin(2 * math.pi * phase)
        res.append(v * vol * math.exp(-decay * i / RATE))
    return res


def build_sfx():
    random.seed(5)
    click = [random.uniform(-0.5, 0.5) * math.exp(-i / 120) for i in range(700)]
    write_wav("dial", [a + b for a, b in zip(click, tone(1400, 0.03, 0.2, "square", 60) + [0] * 700)])
    write_wav("unlock", tone(300, 0.05, 0.3, "square", 30) + [0.0] * 1200 + tone(500, 0.06, 0.3, "tri", 20)
              + tone(760, 0.25, 0.3, "tri", 6))
    rustle = []
    for i in range(int(RATE * 0.7)):
        env = math.sin(math.pi * i / (RATE * 0.7)) * (0.6 + 0.4 * math.sin(i / 300))
        rustle.append(random.uniform(-0.3, 0.3) * env)
    write_wav("rustle", rustle)


# =============================================================================
# 5. PETA STAGE 2: PERPUSTAKAAN ARSIP (136 x 34 tile)
# =============================================================================
MW, MH = 136, 34
HUB_W, HUB_H = 44, 34
ROOM_W, ROOM_H = 16, 12
ROOM_ORIGIN = {1: (56, 0), 2: (88, 0), 3: (120, 0), 4: (56, 22), 5: (88, 22), 6: (120, 22)}
ROOM_NAME = {1: "Lobi & Katalog", 2: "Ruang Koran", 3: "Ruang Rekaman", 4: "Arsip Bawah",
             5: "Ruang Kerja Dr. Zentra Arsana", 6: "Lift Akar"}


class MapBuilder:
    def __init__(self):
        self.G = [[TID["void"]] * MW for _ in range(MH)]
        self.D = [[-1] * MW for _ in range(MH)]
        self.O = [[-1] * MW for _ in range(MH)]
        self.floor = [[None] * MW for _ in range(MH)]     # jenis lantai sebelum diberi tingkat cahaya
        self.lights = []                                   # (x, y, radius)
        self.objects = []
        self.extra_solid = []                              # kotak solid tambahan (piksel)

    # ---- tile
    def g(self, x, y, n):
        self.G[y][x] = TID[n]; self.floor[y][x] = None

    def d(self, x, y, n):
        self.D[y][x] = TID[n]

    def o(self, x, y, n):
        self.O[y][x] = TID[n]

    def fl(self, x, y, kind):
        self.floor[y][x] = kind

    def light(self, x, y, r=3.8):
        self.lights.append((x + 0.5, y + 0.5, r))

    # ---- objek Tiled
    def obj(self, name, x, y, w=T, h=T, props=None):
        self.objects.append((name, x, y, w, h, props or {}))

    def bake_floor(self):
        for y in range(MH):
            for x in range(MW):
                k = self.floor[y][x]
                if k is None:
                    continue
                best = 0.0
                for (lx, ly, r) in self.lights:
                    dd = math.hypot(x + 0.5 - lx, y + 0.5 - ly)
                    best = max(best, 1.0 - dd / r)
                v = best + random.uniform(-0.14, 0.14)
                lv = 2 if v > 0.5 else 1 if v > 0.12 else 0
                self.G[y][x] = TID[f"{k}_{lv}"]


def at(tx, ty, dy=0):
    return tx * T, ty * T + dy


def build_hub(m):
    W, H = HUB_W, HUB_H
    # lantai kayu tua
    for y in range(3, H - 2):
        for x in range(1, W - 1):
            m.fl(x, y, "woodb" if random.random() < 0.18 else "wood")
    # dinding tepi
    for x in range(W):
        m.g(x, 0, "wall_top"); m.g(x, H - 2, "wall_top"); m.g(x, H - 1, "wall_top")
    for y in range(H):
        m.g(0, y, "wall_top"); m.g(W - 1, y, "wall_top")
    # fasad atas: rak buku tinggi, jendela, kaca patri, pintu
    for x in range(1, W - 1):
        empty = random.random() < 0.15
        m.g(x, 1, "shelf_hi"); m.g(x, 2, "shelf_empty" if empty else "shelf_lo")
    for x in (4, 39):
        m.g(x, 1, "window_hi"); m.g(x, 2, "window_lo")
    for x0 in (13, 28):
        m.g(x0, 1, "sg_tl"); m.g(x0 + 1, 1, "sg_tr"); m.g(x0, 2, "sg_bl"); m.g(x0 + 1, 2, "sg_br")
        m.light(x0 + 1, 3, 3.5)
    # pintu IV (besi, Arsip Bawah) & V (kayu, Ruang Kerja) di dinding atas
    m.g(8, 1, "plaque_4"); m.g(8, 2, "door_iron")
    m.g(35, 1, "plaque_5"); m.g(35, 2, "door_wood")
    # pintu VI: gerbang akar 3x3 di tengah dinding atas
    for j in range(3):
        for i in range(3):
            m.g(20 + i, j, f"rg_{i}{j}")
    m.g(23, 1, "plaque_6")
    m.light(21, 3, 3.2)
    # pintu masuk (terkunci akar) di dinding bawah
    m.g(21, H - 2, "entr_l"); m.g(22, H - 2, "entr_r")

    # bangunan-bangunan kecil berpintu (ruang I, II, III) seperti blok di referensi
    def block(x0, y0, w, door_x, n):
        for x in range(x0, x0 + w):
            m.g(x, y0, "wall_top")
            m.g(x, y0 + 1, "shelf_hi")
            m.g(x, y0 + 2, "shelf_lo" if random.random() < 0.8 else "shelf_empty")
        m.g(door_x, y0 + 1, f"plaque_{n}")
        m.g(door_x, y0 + 2, "door_wood")
        m.g(door_x - 1, y0 + 2, "panel"); m.g(door_x + 1, y0 + 2, "panel")
        m.o(x0, y0 + 1, "cobweb_l"); m.o(x0 + w - 1, y0 + 1, "cobweb_r")

    block(4, 23, 5, 6, 1)      # I  Lobi & Katalog  (kiri bawah, dekat pintu masuk)
    block(33, 17, 5, 35, 2)    # II Ruang Koran     (kanan tengah)
    block(5, 10, 5, 7, 3)      # III Ruang Rekaman  (kiri tengah)

    # patung Brown Teddy di tengah aula
    for j in range(3):
        for i in range(3):
            m.d(20 + i, 14 + j, f"st_{i}{j}")

    # jalur karpet berkelok (seperti jalan setapak di referensi)
    def carpet(points, width=2):
        for (ax, ay), (bx, by) in zip(points, points[1:]):
            n = max(abs(bx - ax), abs(by - ay))
            for s in range(n + 1):
                x = round(ax + (bx - ax) * s / max(1, n))
                y = round(ay + (by - ay) * s / max(1, n))
                for dx in range(width):
                    for dy in range(width):
                        xx, yy = x + dx, y + dy
                        if 1 <= xx < W - 1 and 3 <= yy < H - 2 and m.floor[yy][xx] is not None:
                            m.fl(xx, yy, "carpetw" if random.random() < 0.12 else "carpet")

    carpet([(21, 31), (21, 27), (19, 25), (19, 20)])                      # dari pintu masuk ke tengah
    carpet([(17, 19), (17, 13), (19, 12), (24, 12), (25, 13), (25, 19), (19, 19)])   # lingkar patung
    carpet([(19, 26), (13, 27), (8, 27), (6, 26)])                         # ke pintu I
    carpet([(25, 18), (29, 20), (34, 20)])                                 # ke pintu II
    carpet([(17, 14), (13, 14), (8, 13)])                                  # ke pintu III
    carpet([(8, 13), (10, 9), (9, 6), (8, 3)])                             # ke pintu IV
    carpet([(21, 11), (22, 8), (21, 5), (21, 3)])                          # ke Lift Akar
    carpet([(25, 12), (28, 8), (33, 7), (35, 5), (35, 3)])                 # ke pintu V

    # perabot & kekacauan
    for (x, y, p) in ((12, 20, False), (28, 26, True), (13, 30, False), (30, 10, False), (37, 28, True)):
        m.d(x, y, "tablep_l" if p else "table_l"); m.d(x + 1, y, "tablep_r" if p else "table_r")
        if random.random() < 0.6:
            m.d(x, y + 1, "chair")
    for (x, y) in ((27, 15), (14, 7), (38, 12), (3, 18)):
        m.d(x, y, "fshelf_l"); m.d(x + 1, y, "fshelf_r")
    for (x, y) in ((15, 21), (29, 27), (36, 9), (3, 5), (40, 20), (16, 29)):
        m.d(x, y, "chair_fallen")
    for (x, y) in ((17, 15), (25, 15), (17, 17), (25, 17), (5, 20), (39, 23), (3, 30), (40, 31), (11, 16),
                   (31, 16), (14, 4), (31, 4), (24, 26), (2, 8), (41, 6)):
        m.d(x, y, "candle"); m.light(x, y)
    m.light(21, 30, 5.5)                                    # sisa cahaya dari pintu masuk
    for (x, y) in ((12, 9), (31, 9), (21, 23)):
        m.o(x, y, "chandelier"); m.light(x, y, 4)
    m.o(1, 3, "cobweb_l"); m.o(W - 2, 3, "cobweb_r")
    for x in range(19, 25):
        if random.random() < 0.7:
            m.o(x, 3, "hang_root")
    # akar merambat dari gerbang lift dan dari patung
    for (x, y, n) in ((19, 4, "root_a"), (23, 4, "root_b"), (20, 6, "root_node"), (23, 7, "root_a"),
                      (18, 10, "root_b"), (22, 18, "root_a"), (18, 18, "root_node"), (24, 11, "root_b"),
                      (26, 16, "root_a"), (16, 13, "root_b")):
        m.d(x, y, n)
    m.light(20, 6, 2.5); m.light(18, 18, 2.5)
    # kertas berserakan, tinta, retakan, tumpukan buku (hanya di lantai kosong)
    deco = ["paper_a", "paper_b", "paper_a", "ink", "crack", "books"]
    for _ in range(45):
        x, y = random.randrange(2, W - 2), random.randrange(4, H - 3)
        if m.floor[y][x] is not None and m.D[y][x] < 0:
            m.d(x, y, random.choice(deco))

    # ---- objek
    m.obj("player", 21 * T + 8, 30 * T + 2, props={"kind": "player", "facing": "up"})
    m.obj("cp_aula", 21 * T + 8, 30 * T, props={"kind": "checkpoint", "id": "stage2_awal"})
    m.obj("aula", 0, 0, W * T, H * T, props={"kind": "room"})
    m.obj("patung_teddy", *at(20, 16), 48, 20,
          props={"kind": "inspect", "dialogueId": "s2_patung", "label": "Periksa patung beruang"})
    m.obj("pintu_masuk", *at(21, H - 3, 8), 32, 8,
          props={"kind": "inspect", "dialogueId": "s2_pintu_masuk", "label": "Periksa pintu masuk"})
    m.obj("buku_terbuka", *at(12, 21), 32, 8,
          props={"kind": "inspect", "dialogueId": "s2_buku_terbuka", "label": "Baca buku yang terbuka"})
    # [W5 Iqbal] linggis & P3K di aula (koordinat = tile tempat kaki berdiri)
    m.obj("linggis_aula", *at(18, 20, 8), props={"kind": "weapon", "weaponId": "crowbar"})
    m.obj("p3k_aula", *at(30, 7, 8), props={"kind": "supply", "supplyId": "medkit", "amount": "3"})
    # titik muncul gelombang Penghapus (dipakai saat Zentra keluar dari ruangan)
    for i, (x, y) in enumerate(((16, 5), (27, 5), (40, 9), (16, 23), (27, 22), (40, 26), (10, 29),
                                (33, 30), (3, 15), (41, 15), (27, 10), (12, 17))):
        m.obj(f"spawn_{i + 1}", *at(x, y, 4), props={"kind": "spawn"})


DOORS = {
    # n: (pintu di aula (tile), kunci, teks terkunci)
    1: ((6, 25), None, None),
    2: ((35, 19), "key_perunggu", "Terkunci. Lubang kuncinya berwarna perunggu."),
    3: ((7, 12), "key_perak", "Terkunci. Gemboknya perak, dingin, dan baru."),
    4: ((8, 2), "key_kuningan", "Jeruji besi ini digembok kuningan. Di baliknya ada tangga turun ke gelap."),
    5: ((35, 2), "key_besi", "Pintu ini terkunci gembok besi berat. Ada kartu nama terselip di celahnya."),
    6: ((21, 2), "key_akar", "Gerbang akar tidak bergeming. Ada panel dengan celah kartu akses."),
}


def build_room(m, n):
    ox, oy = ROOM_ORIGIN[n]
    W, H = ROOM_W, ROOM_H
    kind = {1: "check", 2: "wood", 3: "felt", 4: "stone", 5: "wood", 6: "stone"}[n]
    alt = {1: "checkc", 2: "woodb", 3: "felt", 4: "stonew", 5: "woodb", 6: "stonew"}[n]
    face_hi, face_lo = {1: ("panel", "panel"), 2: ("paperwall", "paperwall"), 3: ("panel", "panel"),
                        4: ("stonewall", "stonewall"), 5: ("panel", "panel"), 6: ("root_wall", "root_wall")}[n]
    for y in range(3, H - 1):
        for x in range(1, W - 1):
            m.fl(ox + x, oy + y, alt if random.random() < 0.16 else kind)
    for x in range(W):
        m.g(ox + x, oy, "wall_top"); m.g(ox + x, oy + H - 1, "wall_top")
        if 1 <= x <= W - 2:
            m.g(ox + x, oy + 1, face_hi); m.g(ox + x, oy + 2, face_lo)
    for y in range(H):
        m.g(ox, oy + y, "wall_top"); m.g(ox + W - 1, oy + y, "wall_top")
    m.g(ox + 7, oy + H - 1, "exit_l"); m.g(ox + 8, oy + H - 1, "exit_r")
    m.o(ox + 1, oy + 3, "cobweb_l"); m.o(ox + W - 2, oy + 3, "cobweb_r")
    m.light(ox + 7.5, oy + 10, 3)      # cahaya dari pintu

    def G(x, y, name): m.g(ox + x, oy + y, name)
    def D(x, y, name): m.d(ox + x, oy + y, name)
    def O(x, y, name): m.o(ox + x, oy + y, name)
    def L(x, y, r=4.5): m.light(ox + x, oy + y, r)
    def A(x, y, dy=0): return at(ox + x, oy + y, dy)

    def inspect(name, x, y, w, h, dialogue, label, **extra):
        props = {"kind": "inspect", "dialogueId": dialogue, "label": label}
        props.update(extra)
        m.obj(name, *A(x, y), w, h, props=props)

    # [W5 Iqbal] senjata/perlengkapan; (x, y) = tile tempat kaki berdiri
    def item(name, x, y, **props):
        m.obj(name, *A(x, y - 1, 8), props=props)

    def scatter(k, kinds):
        for _ in range(k):
            x, y = random.randrange(1, W - 1), random.randrange(4, H - 2)
            if m.floor[oy + y][ox + x] is not None and m.D[oy + y][ox + x] < 0:
                D(x, y, random.choice(kinds))

    if n == 1:      # LOBI & KATALOG
        G(1, 1, "window_hi"); G(1, 2, "window_lo"); G(14, 1, "window_hi"); G(14, 2, "window_lo")
        for x in range(2, 6):
            G(x, 1, "catalog_hi"); G(x, 2, "catalog_lo")
        for x in range(10, 14):
            G(x, 1, "shelf_hi"); G(x, 2, "shelf_lo")
        G(7, 1, "photos")
        for i in range(3):
            D(6 + i, 5, f"counter_{i}")
        D(3, 8, "chair"); D(4, 8, "chair_fallen"); D(11, 7, "fshelf_l"); D(12, 7, "fshelf_r")
        D(12, 9, "candle"); L(12, 9); D(2, 5, "candle_floor"); L(2, 5, 3.5)
        O(7, 6, "chandelier"); L(7, 6, 3)
        scatter(10, ["paper_a", "paper_b", "books", "crack"])
        inspect("laci_katalog", 2, 3, 64, 8, "s2_r1_laci", "Buka laci katalog",
                doneFlag="key_perunggu", doneText="Laci-laci katalog sudah terbuka. Isinya hanya debu dan kartu kosong.")
        inspect("catatan_pustakawan", 6, 5, 48, 16, "s2_r1_catatan", "Baca catatan di meja")
        inspect("jendela_lobi", 14, 3, 16, 8, "s2_r1_jendela", "Lihat jendela")
        m.obj("pistol_lobi", *A(10, 9, 8), props={"kind": "weapon", "weaponId": "pistol", "ammo": "6", "reserve": "0"})
        item("peluru_lobi", 3, 9, kind="supply", supplyId="ammo_pistol", amount="6")
    elif n == 2:    # RUANG KORAN
        for x in (3, 4, 5, 10, 11, 12):
            G(x, 1, "news_board")
        for x in (1, 14):
            G(x, 1, "shelf_hi"); G(x, 2, "shelf_lo")
        D(7, 4, "news_rack"); D(8, 4, "news_rack")
        tables = ((2, 5), (11, 5), (2, 8), (11, 8))
        for (x, y) in tables:
            D(x, y, "tablep_l"); D(x + 1, y, "tablep_r")
        D(7, 8, "candle"); L(7, 8); D(1, 10, "candle_floor"); L(1, 10, 3.5)
        for x in range(2, 14, 3):
            O(x, 3, "hang_paper")
        scatter(14, ["paper_a", "paper_b", "paper_a", "ink"])
        for i, (x, y) in enumerate(tables):
            inspect(f"koran_{i + 1}", x, y, 32, 16, f"s2_r2_koran{i + 1}", "Baca koran di meja")
        item("rompi_koran", 14, 9, kind="supply", supplyId="armor", amount="3")
        item("peluru_koran", 1, 10, kind="supply", supplyId="ammo_pistol", amount="6")
        inspect("rak_arsip_koran", 7, 5, 32, 8, "s2_r2_rak", "Susun koran di rak arsip",
                doneFlag="key_perak", doneText="Koran-koran sudah tersusun rapi. Kronologinya tidak bisa dibantah.")
    elif n == 3:    # RUANG REKAMAN
        for x in range(2, 7):
            G(x, 1, "tape_shelf"); G(x, 2, "tape_shelf")
        for x in range(9, 14):
            G(x, 1, "shelf_hi"); G(x, 2, "shelf_empty")
        D(1, 4, "speaker"); D(14, 4, "speaker")
        D(7, 6, "deck_l"); D(8, 6, "deck_r"); D(7, 7, "chair")
        D(3, 9, "candle"); L(3, 9); D(12, 9, "candle_floor"); L(12, 9, 3.5)
        O(8, 5, "chandelier"); L(8, 5, 3)
        scatter(8, ["paper_b", "books", "crack"])
        item("kapak_rekaman", 13, 8, kind="weapon", weaponId="axe")
        item("p3k_rekaman", 1, 6, kind="supply", supplyId="medkit", amount="3")
        inspect("label_kaset", 2, 3, 80, 8, "s2_r3_label", "Baca label kaset")
        inspect("pemutar_kaset", 7, 6, 32, 12, "s2_r3_kaset", "Putar kaset",
                doneFlag="key_kuningan", doneText="Pita kaset terakhir sudah berhenti. Suaranya masih terngiang.")
    elif n == 4:    # ARSIP BAWAH
        for x in (3, 4, 5):
            G(x, 1, "pipes")
        G(10, 2, "fusebox"); G(12, 2, "paperwall_scrawl"); G(12, 1, "paperwall")
        D(8, 4, "gen_l"); D(9, 4, "gen_r")
        for (x, y) in ((2, 5), (3, 5), (2, 6), (13, 8), (12, 9), (13, 9), (14, 5), (5, 9)):
            D(x, y, "book_mountain")
        D(4, 7, "table_l"); D(5, 7, "table_r")
        O(8, 7, "chandelier"); L(8, 7, 3.5)
        D(11, 5, "candle_floor"); L(11, 5, 3.5)
        scatter(8, ["paper_a", "books", "ink", "crack"])
        inspect("generator", 8, 5, 32, 8, "s2_r4_generator", "Pasang sekring generator",
                doneFlag="key_besi", doneText="Generator berdengung pelan. Lampu-lampu masih menyala.")
        inspect("coretan_sekring", 12, 3, 16, 8, "s2_r4_coretan", "Baca coretan di dinding")
        item("senapan_arsip", 10, 7, kind="weapon", weaponId="shotgun", ammo="2", reserve="4")
        item("peluru_senapan_arsip", 1, 9, kind="supply", supplyId="ammo_shotgun", amount="4")
        inspect("map_protokol", 4, 7, 32, 16, "s2_r4_protokol", "Baca map Protokol Darurat", requiresFlag="key_besi")
    elif n == 5:    # RUANG KERJA DR. ZENTRA ARSANA
        G(2, 1, "coat"); G(2, 2, "panel")
        G(5, 1, "chalk_l"); G(6, 1, "chalk_r")
        G(9, 1, "photos"); G(12, 1, "locker"); G(12, 2, "locker")
        for x in (13, 14):
            G(x, 1, "shelf_hi"); G(x, 2, "shelf_lo")
        for y in range(5, 9):
            for x in range(4, 11):
                m.fl(ox + x, oy + y, "rug")
        D(5, 6, "desk_l"); D(6, 6, "desk_r"); D(5, 7, "chair")
        D(10, 6, "small_table")
        D(1, 10, "research")                        # catatan riset di pojok kiri bawah
        D(9, 4, "candle"); L(9, 4); L(1.5, 9.5, 3.5); L(10, 7, 3)
        O(6, 5, "chandelier")
        scatter(6, ["paper_a", "paper_b", "books"])
        inspect("kartu_nama", 5, 6, 32, 16, "s2_r5_kartu_nama", "Periksa meja kerja")
        inspect("jas_lab", 2, 3, 16, 8, "s2_r5_jas", "Lihat jas lab")
        inspect("papan_tulis", 5, 3, 32, 8, "s2_r5_papan", "Baca papan tulis")
        inspect("foto_kerja", 9, 3, 16, 8, "s2_r5_foto", "Lihat foto")
        inspect("catatan_riset", 1, 10, 16, 16, "s2_r5_riset", "Baca catatan riset")
        m.obj("kotak_panah", *A(10, 6), 16, 16, props={
            "kind": "puzzle", "answer": "1,3,3", "solvedFlag": "kotak_r5_terbuka",
            "dialogueId": "s2_r5_brankas", "label": "Periksa kotak berlambang panah",
            "title": "KOTAK BERKUNCI", "sprite": "puzzle_box", "openSprite": "puzzle_box_open",
            "doneText": "Kotaknya sudah terbuka. Yang tersisa hanya bantalan beludru berbentuk akar."})
        m.obj("loker_peluru", *A(12, 4, 8), props={"kind": "supply", "supplyId": "ammo_pistol", "amount": "12"})
        item("peluru_senapan_kerja", 14, 9, kind="supply", supplyId="ammo_shotgun", amount="4")
    elif n == 6:    # LIFT AKAR
        for x in range(5, 11):
            D(x, 3, "lift_rail")
        for y in range(4, 8):
            D(5, y, "lift_bar"); D(10, y, "lift_bar")
        for y in range(4, 9):
            for x in range(6, 10):
                m.fl(ox + x, oy + y, "grate")
        D(9, 3, "lift_panel")
        D(2, 4, "heart_tl"); D(3, 4, "heart_tr"); D(2, 5, "heart_bl"); D(3, 5, "heart_br")
        L(2.5, 5, 4)
        for (x, y, k) in ((1, 7, "root_a"), (4, 6, "root_b"), (12, 5, "root_node"), (13, 8, "root_a"),
                          (11, 9, "root_b"), (3, 9, "root_node"), (14, 4, "root_b")):
            D(x, y, k)
        L(12, 5, 2.5); L(3, 9, 2.5); L(7.5, 6, 3)
        for x in range(1, 15, 2):
            O(x, 3, "hang_root")
        inspect("panel_lift", 9, 4, 16, 8, "s2_r6_lift", "Masukkan kartu & turunkan lift")
        # [W5 Iqbal] bekal terakhir sebelum turun ke Jantung Kalpataru
        item("rompi_lift", 12, 8, kind="supply", supplyId="armor", amount="3")
        item("p3k_lift", 13, 9, kind="supply", supplyId="medkit", amount="3")
        item("peluru_lift", 1, 9, kind="supply", supplyId="ammo_pistol", amount="12")
        inspect("jantung_akar", 2, 5, 32, 16, "s2_r6_akar", "Sentuh akar yang berdenyut")

    # ---- pintu: aula <-> ruangan
    (dx, dy), key, locked = DOORS[n]
    front = dy + 1                                    # tile tepat di depan pintu
    props = {"kind": "warp", "target": f"ruang{n}_dalam",
             "label": f"Masuk {ROMAN[n]} - {ROOM_NAME[n]}", "facing": "up"}
    if key:
        props.update({"requiresFlag": key, "lockedText": locked,
                      "lockedLabel": f"Pintu {ROMAN[n]} - {ROOM_NAME[n]} (terkunci)"})
    if n == 6:
        m.obj("pintu_6", *at(dx - 1, front), 48, 12, props=props)
        m.obj("ruang6_luar", dx * T + 8, (front + 1) * T + 4, props={"kind": "marker", "facing": "down"})
    else:
        m.obj(f"pintu_{n}", *at(dx, front), 16, 12, props=props)
        m.obj(f"ruang{n}_luar", *at(dx, front + 1, 4), props={"kind": "marker", "facing": "down"})
    # keluar ruangan -> kembali ke aula + gelombang Penghapus muncul
    m.obj(f"keluar_{n}", *at(ox + 7, oy + H - 2, 8), 32, 8,
          props={"kind": "warp", "target": f"ruang{n}_luar", "label": "Keluar ke aula", "facing": "down",
                 "trigger": "wave"})
    m.obj(f"ruang{n}_dalam", (ox + 7) * T + 8, (oy + H - 3) * T + 4, props={"kind": "marker", "facing": "up"})
    m.obj(f"ruang_{n}", ox * T, oy * T, W * T, H * T, props={"kind": "room"})


def solid_rects(m):
    blocked = [[False] * MW for _ in range(MH)]
    for y in range(MH):
        for x in range(MW):
            for layer in (m.G, m.D):
                v = layer[y][x]
                if v >= 0 and NAMES[v] in SOLID:
                    blocked[y][x] = True
    # gabungkan per baris, lalu gabungkan baris yang sama persis (sama seperti Stage 1)
    runs = []
    for y in range(MH):
        x = 0
        while x < MW:
            if blocked[y][x]:
                s = x
                while x < MW and blocked[y][x]:
                    x += 1
                runs.append((s, y, x - s, 1))
            else:
                x += 1
    merged = []
    for r in sorted(runs, key=lambda r: (r[0], r[2], r[1])):
        if merged and merged[-1][0] == r[0] and merged[-1][2] == r[2] and merged[-1][1] + merged[-1][3] == r[1]:
            m0 = merged[-1]
            merged[-1] = (m0[0], m0[1], m0[2], m0[3] + 1)
        else:
            merged.append(r)
    return merged, blocked


def write_tmx(m, merged, ts_w, ts_h):
    oid = 1
    ents = ""
    for (name, x, y, w, h, props) in m.objects:
        s = f'  <object id="{oid}" name="{name}" x="{x}" y="{y}" width="{w}" height="{h}">'
        if props:
            s += "\n   <properties>\n" + "".join(
                f'    <property name="{k}" value="{xml_escape(str(v), {chr(34): "&quot;"})}"/>\n' for k, v in props.items()) + "   </properties>\n  "
        ents += s + "</object>\n"
        oid += 1
    coll = ""
    for (x, y, w, h) in merged:
        coll += f'  <object id="{oid}" name="solid" x="{x * T}" y="{y * T}" width="{w * T}" height="{h * T}"/>\n'
        oid += 1

    def csv(layer):
        return ",\n".join(",".join(str(v + 1 if v >= 0 else 0) for v in layer[y]) for y in range(MH))

    tmx = f'''<?xml version="1.0" encoding="UTF-8"?>
<!-- Stage 2: Perpustakaan Arsip (dibangkitkan tools/generate_stage2_assets.py). Buka & edit di Tiled. -->
<map version="1.10" tiledversion="1.10.2" orientation="orthogonal" renderorder="right-down" width="{MW}" height="{MH}" tilewidth="{T}" tileheight="{T}" infinite="0" nextlayerid="6" nextobjectid="{oid}">
 <properties>
  <property name="displayName" value="Perpustakaan Arsip Kota"/>
  <property name="stage" value="2"/>
  <property name="stageTitle" value="STAGE 2"/>
  <property name="introDialogue" value="s2_masuk"/>
  <property name="objective" value="Telusuri perpustakaan. Mulai dari pintu I: Lobi &amp; Katalog."/>
  <property name="waveEnemy" value="penghapus"/>
  <property name="initialWaveSize" value="3"/>
  <property name="waveSize" value="7"/>
  <property name="checkpointOnWarp" value="true"/>
 </properties>
 <tileset firstgid="1" name="perpus" tilewidth="{T}" tileheight="{T}" spacing="{SPACING}" margin="{MARGIN}" tilecount="{len(NAMES)}" columns="{COLS}">
  <image source="perpus_tiles.png" width="{ts_w}" height="{ts_h}"/>
 </tileset>
 <layer id="1" name="ground" width="{MW}" height="{MH}">
  <data encoding="csv">
{csv(m.G)}
</data>
 </layer>
 <layer id="2" name="detail" width="{MW}" height="{MH}">
  <data encoding="csv">
{csv(m.D)}
</data>
 </layer>
 <layer id="3" name="overhead" width="{MW}" height="{MH}">
  <data encoding="csv">
{csv(m.O)}
</data>
 </layer>
 <objectgroup id="4" name="collision" visible="0">
{coll} </objectgroup>
 <objectgroup id="5" name="entities">
{ents} </objectgroup>
</map>
'''
    with open(out("maps", "perpustakaan_arsip.tmx"), "w", encoding="utf-8") as fh:
        fh.write(tmx)


def render_preview(m, tiles, extras=True):
    img = Image.new("RGBA", (MW * T, MH * T), VOID + (255,))
    for layer in (m.G, m.D):
        for y in range(MH):
            for x in range(MW):
                v = layer[y][x]
                if v >= 0:
                    img.alpha_composite(tiles[v], (x * T, y * T))
    if extras:
        box = Image.open(out("sprites", "puzzle_box.png"))
        sheet = Image.open(out("sprites", "penghapus.png"))
        pis = None
        for (name, x, y, w, h, props) in m.objects:
            k = props.get("kind")
            if k == "puzzle":
                img.alpha_composite(box, (x, y - 6))
            elif k in ("weapon", "supply"):          # [W5 Iqbal] senjata & perlengkapan di pratinjau
                key = "weapon_" + props["weaponId"] if k == "weapon" else "supply_" + props["supplyId"]
                path = out("sprites", key + ".png")
                if os.path.exists(path):
                    img.alpha_composite(Image.open(path).convert("RGBA"), (x, y))
            elif k == "spawn" and pis is not None:
                pass
        # contoh: beberapa Penghapus di aula (hanya di pratinjau)
        fr = sheet.crop((0, 0, 16, 24))
        for (tx, ty) in ((14, 6), (27, 22), (40, 26), (16, 23), (33, 30)):
            img.alpha_composite(fr, (tx * T, ty * T - 20))
    for y in range(MH):
        for x in range(MW):
            v = m.O[y][x]
            if v >= 0:
                img.alpha_composite(tiles[v], (x * T, y * T))
    return img


def build_map(tiles, ts_w, ts_h):
    m = MapBuilder()
    random.seed(2002)
    build_hub(m)
    for n in range(1, 7):
        random.seed(3000 + n)
        build_room(m, n)
    m.bake_floor()
    merged, blocked = solid_rects(m)
    write_tmx(m, merged, ts_w, ts_h)

    os.makedirs(os.path.join(DOCS, "perpustakaan"), exist_ok=True)
    full = render_preview(m, tiles)
    full.save(os.path.join(DOCS, "preview_perpustakaan_arsip.png"))
    full.crop((0, 0, HUB_W * T, HUB_H * T)).resize((HUB_W * T * 2, HUB_H * T * 2), Image.NEAREST) \
        .save(os.path.join(DOCS, "perpustakaan", "aula.png"))
    slug = {1: "ruang_1_lobi_katalog", 2: "ruang_2_koran", 3: "ruang_3_rekaman", 4: "ruang_4_arsip_bawah",
            5: "ruang_5_ruang_kerja", 6: "ruang_6_lift_akar"}
    for n, (ox, oy) in ROOM_ORIGIN.items():
        full.crop((ox * T, oy * T, (ox + ROOM_W) * T, (oy + ROOM_H) * T)) \
            .resize((ROOM_W * T * 4, ROOM_H * T * 4), Image.NEAREST) \
            .save(os.path.join(DOCS, "perpustakaan", f"{slug[n]}.png"))
    return m, merged, blocked


def main():
    print("Membuat aset Stage 2 (Perpustakaan Arsip) di", os.path.abspath(ASSETS))
    sheet, tiles, w, h = build_tileset()
    print(f"  tileset perpus : {len(NAMES)} tile")
    random.seed(11)
    build_penghapus(); print("  sprite Penghapus : ok")
    random.seed(12)
    build_box_sprites(); build_puzzle_ui(); print("  kotak panah (sprite + UI) : ok")
    build_sfx(); print("  sfx dial/unlock/rustle : ok")
    m, merged, _ = build_map(tiles, w, h)
    print(f"  peta Stage 2 : {MW}x{MH} tile, {len(merged)} kotak collision, {len(m.objects)} objek")
    print("Selesai.")


if __name__ == "__main__":
    sys.exit(main())
