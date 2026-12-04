#!/usr/bin/env python3
# =============================================================================
#  THE LAST REMNANT - Generator kostum Zentra + foto profil (pp)
#  // iwan: [COSTUM] aset kostum dibuat di sini
#
#  Cara pakai (dari root repo):
#      python3 tools/generate_costume_assets.py
#  Butuh: Python 3 + Pillow.
#
#  Kostum 1 "Kurir Kota"      = aset asli assets/sprites/zentra.png (tidak diubah)
#  Kostum 2 "Hoodie Malam"    = digambar ulang: tudung hoodie, tali, garis neon, celana kargo, sepatu putih, tanpa tas
#  Kostum 3 "Jubah Kalpataru" = digambar ulang: tudung runcing, mahkota daun bercahaya, jubah panjang, sepatu bot
#
#  Hasil:
#    assets/sprites/zentra_hoodie.png, zentra_kalpa.png     (16x24, 4 arah x 4 frame)
#    assets/portraits/zentra_hoodie.png, zentra_kalpa.png   potret dialog 32x32
#    assets/ui/pp_default.png, pp_hoodie.png, pp_kalpa.png  foto profil bulat 36x36
#    assets/ui/pp_guest.png, pp_ring_on.png, pp_ring_off.png, pp_ring_sel.png
#    docs/preview_kostum.png                                pratinjau ketiga kostum
# =============================================================================
import math
import os

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
FW, FH = 16, 24


def p(*parts):
    path = os.path.join(ROOT, *parts)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    return path


def c(r, g, b, a=255):
    return (r, g, b, a)


OUTLINE = c(20, 16, 28)
PANTS = {c(74, 64, 88): "P", c(51, 42, 64): "p", c(34, 28, 46): "q"}

# warna bersama (kulit & rambut sama dengan sprite asli)
COMMON = {
    "o": OUTLINE,
    "S": c(246, 214, 176), "s": c(232, 180, 138), "k": c(207, 142, 104),
    "h": c(46, 36, 48), "H": c(28, 22, 34),
    "w": c(236, 236, 242),
}

# ---------------------------------------------------------------- HOODIE MALAM
HOODIE_PAL = dict(COMMON, **{
    "G": c(96, 100, 122), "g": c(66, 68, 88), "n": c(44, 44, 60), "N": c(26, 24, 36),
    "c": c(92, 236, 222), "C": c(40, 150, 160),
})
HOODIE = {
    "down": [
        "....oooooooo....",
        "..ooGGGGGGggoo..",
        ".oGGGgggggggggo.",
        ".oGgNNNNNNNNgno.",
        ".oGNhhhhhhhhNno.",
        ".oGNhSSshhshNno.",
        ".ogNsSossosskNo.",
        ".ogNsSsssssskNo.",
        ".ogNssssssskNno.",
        ".ognNksssskNngo.",
        "..oGgwnNNnwgno..",
        "..oGGwggggwgno..",
        "..oGGcccccccno..",
        "..oGgggggggnno..",
        "..oGgnnnnnngno..",
        "..oSgnggggngSo..",
        "...onnnnnnnno...",
    ],
    "left": [
        "....oooooooo....",
        "...oGGGGGggno...",
        "..oGGgggggggno..",
        "..oGNNNNNgggno..",
        "..oNhhhhhNggnno.",
        "..oNSssshNggnno.",
        "..oNsosskNgggno.",
        "..osssskkNggnno.",
        "..oNsssskNggno..",
        "..oNNkkkNnggno..",
        "...oGwgggggno...",
        "...oGwggggnno...",
        "...oGcccccnno...",
        "...oGgggggnno...",
        "...oGnnnngnno...",
        "...oSggggggno...",
        "....onnnnnno....",
    ],
    "up": [
        ".....oooooo.....",
        "....oGGGGggo....",
        "...oGGggggggo...",
        "..oGggggggggno..",
        "..oGggggggggno..",
        "..oGggggggggno..",
        "..oGgggggggnno..",
        "..oGgggggggnno..",
        "...oGggggggno...",
        "...ooGgggggoo...",
        "..oGGggggggnno..",
        "..oGggcccggnno..",
        "..oGgcCCCcgnno..",
        "..oGggcccggnno..",
        "..oGggggggggno..",
        "..oSggggggggSo..",
        "...onnnnnnnno...",
    ],
}

# ---------------------------------------------------------------- JUBAH KALPATARU
KALPA_PAL = dict(COMMON, **{
    "I": c(246, 238, 216), "i": c(214, 202, 174), "j": c(160, 146, 120),
    "L": c(110, 214, 132), "l": c(54, 140, 80), "e": c(200, 255, 210),
    "Y": c(242, 204, 98), "y": c(184, 140, 60),
    "R": c(104, 160, 96), "r": c(64, 114, 72), "q": c(38, 74, 54),
})
KALPA = {
    "down": [
        ".......oo.......",
        "......oIio......",
        ".....oIIiio.....",
        "...ooIIiiiioo...",
        "..oIIiiiiiiijo..",
        "..oIlLLeLLlijo..",
        "..oihhhhhhhhjo..",
        "..oisSossoskjo..",
        "..oisSssssskjo..",
        "..oijkssssskjo..",
        "..oIjjrYYrjjIo..",
        "..oRRrrYYrrqqo..",
        "..oRlrrYYrrlqo..",
        "..oRRrrYYrrqqo..",
        "..oRrrrYYrrrqo..",
        "..oSrrrYYrrrSo..",
        "..oRrrrYYrrrqo..",
    ],
    "left": [
        ".........oo.....",
        "........oIio....",
        "......ooIiio....",
        "....ooIIiiijo...",
        "...oIIiiiiiijo..",
        "..oIlLeLLliijo..",
        "..oIhhhhhhiijo..",
        "..osossskhijjo..",
        ".ossossskhijjo..",
        "..osssssshijjo..",
        "...osskkkjjjo...",
        "...oIjrrrrrjo...",
        "...oRYYrrrrqo...",
        "...oRYYrlrrqo...",
        "...oRYYrrrrqo...",
        "...oSYYrrrrqo...",
        "...oRYYrrrrqo...",
    ],
    "up": [
        ".......oo.......",
        "......oIio......",
        ".....oIIiio.....",
        "...ooIIiiiioo...",
        "..oIIiiiiiiijo..",
        "..oIiiiiiiiijo..",
        "..oIiiiiiiiijo..",
        "..oIiiiiiiiijo..",
        "..oIiiiiiiijjo..",
        "...oIiiiiijjo...",
        "..oIIiiiiijjIo..",
        "..oRRrrrrrrqqo..",
        "..oRrrlLLlrrqo..",
        "..oRrrLeLLrrqo..",
        "..oRrrlLLlrrqo..",
        "..oSrrrrrrrrSo..",
        "..oRrrrrrrrrqo..",
    ],
}

# ---------------------------------------------------------------- menyusun sprite sheet
def check_art(name, art):
    for view, rows in art.items():
        assert len(rows) == 17, (name, view, len(rows))
        for r in rows:
            assert len(r) == FW, (name, view, r, len(r))


def first_row(img, ox, oy):
    for y in range(FH):
        if any(img.getpixel((ox + x, oy + y))[3] for x in range(FW)):
            return y
    return 0


def leg_row(img, ox, oy):
    for y in range(FH):
        if any(img.getpixel((ox + x, oy + y)) in PANTS for x in range(FW)):
            return y
    return 17


def build_sheet(base, art, pal, legs):
    out = Image.new("RGBA", base.size, (0, 0, 0, 0))
    views = ["down", "left", "right", "up"]
    for d, view in enumerate(views):
        rows = art["left"] if view == "right" else art[view]
        if view == "right":
            rows = [r[::-1] for r in rows]
        for f in range(base.width // FW):
            ox, oy = f * FW, d * FH
            top = first_row(base, ox, oy)
            ly = leg_row(base, ox, oy)
            # bagian atas (kepala + badan) dari gambar tangan
            for i, r in enumerate(rows):
                y = top + i
                if y >= ly or y >= FH:
                    break
                for x, ch in enumerate(r):
                    if ch != ".":
                        out.putpixel((ox + x, oy + y), pal[ch])
            # kaki: pakai animasi langkah dari sprite asli, warnanya diganti
            last_pants = max([y for y in range(ly, FH)
                              if any(base.getpixel((ox + x, oy + y)) in PANTS for x in range(FW))] or [ly])
            for y in range(ly, FH):
                cols = [x for x in range(FW) if base.getpixel((ox + x, oy + y)) in PANTS]
                lo, hi = (min(cols) - 1, max(cols) + 1) if cols else (0, FW - 1)
                for x in range(lo, hi + 1):
                    px = base.getpixel((ox + x, oy + y))
                    if px[3] == 0:
                        continue
                    left = base.getpixel((ox + x - 1, oy + y))[3] if x > 0 else 0
                    right = base.getpixel((ox + x + 1, oy + y))[3] if x < FW - 1 else 0
                    out.putpixel((ox + x, oy + y), legs(px, y, ly, last_pants, bool(left and right)))
    return out


def hoodie_legs(px, y, ly, last, inner):
    if px in PANTS:   # celana kargo krem
        return {"P": c(156, 140, 104), "p": c(120, 106, 80), "q": c(86, 76, 58)}[PANTS[px]]
    if y == last + 1 and inner:   # sepatu putih
        return c(232, 232, 238)
    return px


def kalpa_legs(px, y, ly, last, inner):
    if px in PANTS:   # ujung jubah panjang menutupi kaki
        if y == last:
            return c(242, 204, 98)  # sulaman emas di ujung jubah
        return {"P": c(104, 160, 96), "p": c(64, 114, 72), "q": c(38, 74, 54)}[PANTS[px]]
    if y == last + 1 and inner:   # sepatu bot cokelat
        return c(104, 70, 46)
    return px


# ---------------------------------------------------------------- potret dialog 32x32
PSKIN = {c(246, 214, 176), c(232, 180, 138), c(207, 142, 104), c(168, 103, 78),
         c(255, 253, 242), c(58, 36, 32), c(122, 74, 60)}


def face_mask(src):
    """Wajah + leher dari potret asli (dipertahankan), baris 12..26."""
    mask = set()
    for y in range(12, 27):
        xs = [x for x in range(32) if src.getpixel((x, y))[:3] + (255,) in PSKIN]
        if not xs:
            continue
        for x in range(min(xs), max(xs) + 1):
            if src.getpixel((x, y))[3]:
                mask.add((x, y))
    return mask


def body_mask(src):
    return {(x, y) for y in range(25, 32) for x in range(32) if src.getpixel((x, y))[3]}


def outline_pass(img):
    src = img.copy()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            if src.getpixel((x, y))[3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and src.getpixel((nx, ny))[3] and src.getpixel((nx, ny)) != OUTLINE:
                    img.putpixel((x, y), OUTLINE)
                    break


def draw_hood(img, face, cx, cy, rx, ry, light, mid, dark, inner, max_y, tip=False):
    for y in range(32):
        if y > max_y:
            break
        for x in range(32):
            inside = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0
            if tip and not inside:
                # ujung tudung runcing di atas kepala
                top = cy - ry
                inside = top - 4 <= y < top + 2 and abs(x - cx) <= (y - (top - 4)) * 0.8
            if not inside or (x, y) in face:
                continue
            near_face = any((x + dx, y + dy) in face for dx in (-2, -1, 0, 1, 2) for dy in (-1, 0, 1, 2))
            if near_face:
                col = inner
            elif x < cx - rx * 0.35 and y < cy + 4:
                col = light
            elif x > cx + rx * 0.45:
                col = dark
            else:
                col = mid
            img.putpixel((x, y), col)


def hoodie_portrait(src):
    pal = HOODIE_PAL
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    face = face_mask(src)
    body = body_mask(src)
    for (x, y) in body:          # badan hoodie
        col = pal["g"]
        if x < 10:
            col = pal["G"]
        elif x > 23:
            col = pal["n"]
        if y == 28:
            col = pal["c"] if 4 <= x <= 27 else col          # garis neon
        if y == 29 and 4 <= x <= 27:
            col = pal["C"]
        img.putpixel((x, y), col)
    draw_hood(img, face, 15.5, 15.0, 13.2, 12.6, pal["G"], pal["g"], pal["n"], pal["N"], 27)
    for (x, y) in face:
        img.putpixel((x, y), src.getpixel((x, y)))
    # rambut poni di bawah tudung
    for x in range(9, 23):
        if (x, 12) in face:
            img.putpixel((x, 12), c(28, 22, 34))
            if x % 3 != 0:
                img.putpixel((x, 13), c(46, 36, 48))
    outline_pass(img)
    # tali hoodie
    for y in range(25, 31):
        img.putpixel((11, y), pal["w"])
        img.putpixel((20, y), pal["w"])
    img.putpixel((11, 31), pal["c"])
    img.putpixel((20, 31), pal["c"])
    return img


def kalpa_portrait(src):
    pal = KALPA_PAL
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    face = face_mask(src)
    body = body_mask(src)
    for (x, y) in body:          # jubah hijau + sulaman emas di tengah
        col = pal["r"]
        if x < 10:
            col = pal["R"]
        elif x > 22:
            col = pal["q"]
        if 14 <= x <= 17:
            col = pal["Y"] if x in (15, 16) else pal["y"]
        img.putpixel((x, y), col)
    draw_hood(img, face, 15.5, 16.0, 13.4, 12.0, pal["I"], pal["i"], pal["j"], c(120, 106, 86), 28, tip=True)
    for (x, y) in face:
        img.putpixel((x, y), src.getpixel((x, y)))
    for x in range(9, 23):
        if (x, 12) in face:
            img.putpixel((x, 12), c(28, 22, 34))
    outline_pass(img)
    # mahkota daun di dahi + permata bercahaya
    for x in range(8, 24):
        if img.getpixel((x, 11))[3]:
            img.putpixel((x, 11), pal["L"] if x % 2 else pal["l"])
    for (x, y) in ((15, 10), (16, 10), (15, 11), (16, 11)):
        img.putpixel((x, y), pal["e"])
    img.putpixel((15, 9), pal["L"])
    img.putpixel((16, 9), pal["L"])
    return img

# ---------------------------------------------------------------- foto profil bulat
PP = 36


def circle_mask(size, radius, cx=None, cy=None):
    cx = (size - 1) / 2 if cx is None else cx
    cy = (size - 1) / 2 if cy is None else cy
    return lambda x, y: (x - cx) ** 2 + (y - cy) ** 2 <= radius ** 2


def make_pp(portrait, bg_top, bg_bottom):
    img = Image.new("RGBA", (PP, PP), (0, 0, 0, 0))
    inside = circle_mask(PP, 15.6)
    for y in range(PP):
        t = y / (PP - 1)
        col = tuple(int(bg_top[i] * (1 - t) + bg_bottom[i] * t) for i in range(3)) + (255,)
        for x in range(PP):
            if inside(x, y):
                img.putpixel((x, y), col)
    # potret 32x32 di tengah, sedikit turun supaya wajah di tengah lingkaran
    layer = Image.new("RGBA", (PP, PP), (0, 0, 0, 0))
    layer.alpha_composite(portrait, (2, 3))
    for y in range(PP):
        for x in range(PP):
            if not inside(x, y):
                layer.putpixel((x, y), (0, 0, 0, 0))
    img.alpha_composite(layer)
    return img


def make_guest():
    img = Image.new("RGBA", (PP, PP), (0, 0, 0, 0))
    inside = circle_mask(PP, 15.6)
    head = circle_mask(PP, 6.2, 17.5, 13.5)
    body = circle_mask(PP, 12.5, 17.5, 33.5)
    for y in range(PP):
        for x in range(PP):
            if not inside(x, y):
                continue
            col = c(52, 48, 66)
            if head(x, y) or body(x, y):
                col = c(132, 126, 148)
                if (head(x, y) and x < 16 and y < 12):
                    col = c(160, 154, 176)
            img.putpixel((x, y), col)
    return img


def make_ring(outer, inner, glow=None):
    img = Image.new("RGBA", (PP, PP), (0, 0, 0, 0))
    for y in range(PP):
        for x in range(PP):
            d = math.hypot(x - (PP - 1) / 2, y - (PP - 1) / 2)
            if 15.6 < d <= 16.8:
                img.putpixel((x, y), inner)
            elif 16.8 < d <= 17.9:
                img.putpixel((x, y), outer)
            elif glow is not None and 14.6 < d <= 15.6:
                img.putpixel((x, y), glow)
    return img


def preview(sheets, portraits):
    scale = 6
    cols = 4
    w = cols * FW * scale + 32 * scale + 40
    h = len(sheets) * (FH * scale + 20) + 20
    out = Image.new("RGBA", (w, h), c(40, 36, 52))
    for i, key in enumerate(sheets):
        y0 = 20 + i * (FH * scale + 20)
        for d in range(cols):
            fr = sheets[key].crop((0, d * FH, FW, (d + 1) * FH)).resize((FW * scale, FH * scale), Image.NEAREST)
            out.alpha_composite(fr, (20 + d * FW * scale, y0))
        po = portraits[key].resize((32 * 4, 32 * 4), Image.NEAREST)
        out.alpha_composite(po, (cols * FW * scale + 30, y0 + 8))
    out.save(p("docs", "preview_kostum.png"))


def main():
    check_art("hoodie", HOODIE)
    check_art("kalpa", KALPA)
    base_sheet = Image.open(p("assets", "sprites", "zentra.png")).convert("RGBA")
    base_portrait = Image.open(p("assets", "portraits", "zentra.png")).convert("RGBA")
    sheets = {
        "default": base_sheet,
        "hoodie": build_sheet(base_sheet, HOODIE, HOODIE_PAL, hoodie_legs),
        "kalpa": build_sheet(base_sheet, KALPA, KALPA_PAL, kalpa_legs),
    }
    portraits = {
        "default": base_portrait,
        "hoodie": hoodie_portrait(base_portrait),
        "kalpa": kalpa_portrait(base_portrait),
    }
    for key in ("hoodie", "kalpa"):
        sheets[key].save(p("assets", "sprites", "zentra_" + key + ".png"))
        portraits[key].save(p("assets", "portraits", "zentra_" + key + ".png"))
        print("tulis kostum", key)

    backgrounds = {
        "default": (c(40, 70, 82), c(20, 32, 44)),
        "hoodie": (c(54, 56, 92), c(18, 18, 34)),
        "kalpa": (c(56, 92, 66), c(22, 40, 34)),
    }
    for key in sheets:
        top, bottom = backgrounds[key]
        make_pp(portraits[key], top, bottom).save(p("assets", "ui", "pp_" + key + ".png"))
    make_guest().save(p("assets", "ui", "pp_guest.png"))
    make_ring(OUTLINE, c(250, 210, 110), None).save(p("assets", "ui", "pp_ring_on.png"))
    make_ring(OUTLINE, c(120, 114, 136), None).save(p("assets", "ui", "pp_ring_off.png"))
    make_ring(OUTLINE, c(92, 230, 220), (92, 230, 220, 120)).save(p("assets", "ui", "pp_ring_sel.png"))
    print("tulis foto profil")
    preview(sheets, portraits)
    print("tulis docs/preview_kostum.png")


if __name__ == "__main__":
    main()
