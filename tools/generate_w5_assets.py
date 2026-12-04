#!/usr/bin/env python3
# =============================================================================
#  THE LAST REMNANT - Generator aset W5 (senjata & perlengkapan perpustakaan)
#
#  Cara pakai (dari root repo):
#      python3 tools/generate_w5_assets.py
#  Butuh: Python 3 + Pillow.
#
#  Hasil:
#    assets/sprites/weapon_crowbar.png    linggis (16x16)
#    assets/sprites/weapon_axe.png        kapak pemadam (16x16)
#    assets/sprites/weapon_shotgun.png    senapan (16x16)
#    assets/sprites/supply_armor.png      rompi
#    assets/sprites/supply_medkit.png     kotak P3K
#    assets/sprites/supply_ammo_pistol.png   kotak peluru pistol
#    assets/sprites/supply_ammo_shotgun.png  peluru senapan
#    assets/sfx/shotgun.wav, armor.wav, heal.wav, hurt.wav
# =============================================================================
import math
import os
import random
import struct
import wave

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
OUTLINE = (20, 16, 28, 255)


def out(*parts):
    p = os.path.join(ROOT, *parts)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def from_grid(rows, pal, size=16):
    """Gambar dari grid huruf. '.' = kosong, huruf lain = warna di pal. Outline otomatis."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != "." and ch in pal:
                img.putpixel((x, y), pal[ch])
    # outline: piksel kosong yang bersebelahan dengan piksel terisi
    src = img.copy()
    for y in range(size):
        for x in range(size):
            if src.getpixel((x, y))[3] != 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < size and 0 <= ny < size and src.getpixel((nx, ny))[3] != 0 \
                        and src.getpixel((nx, ny)) != OUTLINE:
                    img.putpixel((x, y), OUTLINE)
                    break
    return img


def pad(rows):
    rows = [r.ljust(16, ".") for r in rows]
    while len(rows) < 16:
        rows.append("." * 16)
    return rows


CROWBAR = pad([
    "................",
    "...........rr...",
    "..........rRr...",
    ".........rRr.r..",
    "........rRr..rr.",
    ".......rRr......",
    "......rRr.......",
    ".....rRr........",
    "....rRr.........",
    "...rRr..........",
    "..sSr...........",
    ".sSs............",
    ".ss.............",
    "................",
])
CROWBAR_PAL = {"r": (150, 40, 44, 255), "R": (214, 74, 66, 255),
               "s": (110, 108, 124, 255), "S": (186, 186, 200, 255)}

AXE = pad([
    "................",
    "........HHH.....",
    ".......HhhHHH...",
    "......wHhhhhH...",
    ".....wWHhhhH....",
    "....wWw.HHH.....",
    "...wWw..........",
    "...Ww...........",
    "..wWw...........",
    ".wWw............",
    ".Ww.............",
    "ww..............",
    "................",
])
AXE_PAL = {"H": (200, 46, 46, 255), "h": (236, 92, 76, 255),
           "w": (122, 82, 50, 255), "W": (176, 124, 76, 255)}

SHOTGUN = pad([
    "................",
    "................",
    "................",
    "................",
    "................",
    "bbbbbbbbbbB.....",
    "gggggggggGGwwww.",
    "....fFFFFFwwwWW.",
    "....f.....wwWWW.",
    "...........wWW..",
    "................",
])
SHOTGUN_PAL = {"b": (70, 68, 84, 255), "B": (120, 118, 136, 255),
               "g": (46, 44, 58, 255), "G": (70, 68, 84, 255),
               "f": (122, 82, 50, 255), "F": (166, 116, 70, 255),
               "w": (112, 70, 42, 255), "W": (156, 104, 62, 255)}

ARMOR = pad([
    "................",
    "....oo....oo....",
    "...oOo....oOo...",
    "...oOOo..oOOo...",
    "..oOOOOooOOOOo..",
    "..oOOyOOOOyOOo..",
    "..oOOOOOOOOOOo..",
    "..oOdddddddOOo..",
    "..oOOOOOOOOOOo..",
    "..oOdddddddOOo..",
    "..oOOOOOOOOOOo..",
    "...oOOOOOOOOo...",
    "....oooooooo....",
    "................",
])
ARMOR_PAL = {"o": (62, 72, 52, 255), "O": (98, 112, 74, 255),
             "d": (52, 60, 44, 255), "y": (220, 186, 92, 255)}

MEDKIT = pad([
    "................",
    "................",
    "......hhhh......",
    ".....h....h.....",
    "..wwwwwwwwwwww..",
    "..wWWWWrrWWWWw..",
    "..wWWWWrrWWWWw..",
    "..wWWrrRRrrWWw..",
    "..wWWrrRRrrWWw..",
    "..wWWWWrrWWWWw..",
    "..wWWWWrrWWWWw..",
    "..wwwwwwwwwwww..",
    "................",
])
MEDKIT_PAL = {"h": (110, 108, 124, 255), "w": (190, 186, 196, 255),
              "W": (240, 238, 232, 255), "r": (200, 46, 46, 255), "R": (236, 92, 76, 255)}

AMMO_PISTOL = pad([
    "................",
    "................",
    "................",
    "....y.y.y.y.....",
    "...yYyYyYyY.....",
    "...cCcCcCcC.....",
    "..kkkkkkkkkkk...",
    "..kKKKKKKKKKk...",
    "..kKgggggggKk...",
    "..kKgGGGGGgKk...",
    "..kKgggggggKk...",
    "..kKKKKKKKKKk...",
    "..kkkkkkkkkkk...",
    "................",
])
AMMO_PISTOL_PAL = {"y": (170, 130, 50, 255), "Y": (238, 196, 92, 255),
                   "c": (150, 110, 40, 255), "C": (210, 168, 70, 255),
                   "k": (60, 70, 54, 255), "K": (92, 106, 78, 255),
                   "g": (200, 172, 88, 255), "G": (236, 210, 120, 255)}

AMMO_SHOTGUN = pad([
    "................",
    "................",
    "................",
    "...rRr..........",
    "...rRr.rRr......",
    "...rRr.rRr.rRr..",
    "...rRr.rRr.rRr..",
    "...rRr.rRr.rRr..",
    "...rRr.rRr.rRr..",
    "...bBb.rRr.rRr..",
    "...bBb.bBb.rRr..",
    ".......bBb.bBb..",
    "...........bBb..",
    "................",
])
AMMO_SHOTGUN_PAL = {"r": (160, 36, 40, 255), "R": (222, 70, 60, 255),
                    "b": (176, 136, 52, 255), "B": (240, 200, 96, 255)}


# ---------------------------------------------------------------- suara
RATE = 22050


def write_wav(name, samples):
    with wave.open(out("assets", "sfx", name + ".wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        data = b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 32000)) for s in samples)
        w.writeframes(data)


def sfx_shotgun():
    rnd = random.Random(5)
    n = int(RATE * 0.42)
    out_s, lp = [], 0.0
    for i in range(n):
        t = i / RATE
        env = math.exp(-t * 11)
        lp += (rnd.uniform(-1, 1) - lp) * 0.35
        boom = math.sin(2 * math.pi * (70 - 40 * t) * t) * math.exp(-t * 7)
        out_s.append((lp * 1.3 + boom * 0.8) * env)
    return out_s


def sfx_armor():
    rnd = random.Random(7)
    n = int(RATE * 0.28)
    s = []
    for i in range(n):
        t = i / RATE
        clink = (math.sin(2 * math.pi * 1450 * t) + 0.6 * math.sin(2 * math.pi * 2210 * t)) * math.exp(-t * 26)
        cloth = rnd.uniform(-1, 1) * math.exp(-t * 18) * 0.35
        s.append((clink * 0.45 + cloth))
    return s


def sfx_heal():
    notes = [523.25, 659.25, 783.99, 1046.5]
    s = []
    for k, f in enumerate(notes):
        n = int(RATE * 0.09)
        for i in range(n):
            t = i / RATE
            env = min(1, t * 80) * math.exp(-t * 14)
            s.append((math.sin(2 * math.pi * f * t) * 0.5 + math.sin(4 * math.pi * f * t) * 0.15) * env)
    tail = int(RATE * 0.15)
    for i in range(tail):
        t = i / RATE
        s.append(math.sin(2 * math.pi * 1046.5 * t) * 0.3 * math.exp(-t * 18))
    return s


def sfx_hurt():
    rnd = random.Random(9)
    n = int(RATE * 0.25)
    s = []
    for i in range(n):
        t = i / RATE
        f = 180 - 260 * t
        thud = math.sin(2 * math.pi * f * t) * math.exp(-t * 14)
        grit = rnd.uniform(-1, 1) * math.exp(-t * 30) * 0.4
        s.append((thud * 0.9 + grit))
    return s


def main():
    icons = {
        "weapon_crowbar": (CROWBAR, CROWBAR_PAL),
        "weapon_axe": (AXE, AXE_PAL),
        "weapon_shotgun": (SHOTGUN, SHOTGUN_PAL),
        "supply_armor": (ARMOR, ARMOR_PAL),
        "supply_medkit": (MEDKIT, MEDKIT_PAL),
        "supply_ammo_pistol": (AMMO_PISTOL, AMMO_PISTOL_PAL),
        "supply_ammo_shotgun": (AMMO_SHOTGUN, AMMO_SHOTGUN_PAL),
    }
    for name, (grid, pal) in icons.items():
        from_grid(grid, pal).save(out("assets", "sprites", name + ".png"))
        print("tulis", name)
    write_wav("shotgun", sfx_shotgun())
    write_wav("armor", sfx_armor())
    write_wav("heal", sfx_heal())
    write_wav("hurt", sfx_hurt())
    print("tulis sfx shotgun/armor/heal/hurt")


if __name__ == "__main__":
    main()
