#!/usr/bin/env python3
"""32x32 icons for every Pestilence weapon, armour piece, tool and trinket (Glenn, 2026-12-06: "make
gear including what is already in with 32x textures"). Herbs, remedies and materials stay 16x.

Each icon is a 32x32 material map (one character per material) drawn with the shape helpers below,
then written as a .px script (textures-src/icons32/<name>.px) and built with the pixel-art skill's
px.py: one layer per material, per-pixel form shading on a hue-shifted ramp, hand detail pixels on
top, and a tinted outline around the whole silhouette. Light from the top-left.

    python3 tools/icons32.py [name ...]
"""
import math
import os
import subprocess
import sys

sys.path.insert(0, os.path.dirname(__file__))
from gen_assets import ASSETS, write_json  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'textures-src', 'icons32')
ITEMS = os.path.join(ASSETS, 'textures', 'item')
PX = os.path.expanduser('~/.claude/skills/pixelart/scripts/px.py')
N = 32

# Ramps, dark -> light (gradramp stops). Darkest stops stay above the slot's ~45 luminance where it matters.
RAMPS = {
    'steel': ['#3c444c', '#66707a', '#97a1aa', '#c6ced4', '#eef2f4'],
    'gold': ['#5a3a12', '#8a6022', '#b88c34', '#e6c060', '#fff0b0'],
    'brass': ['#4e3618', '#7c5a28', '#ac8840', '#d6b264', '#f2dc9c'],
    'silver': ['#4a4e56', '#7a808a', '#aab0b8', '#d4d8dc', '#f8f8f8'],
    'wood': ['#2e2014', '#4c3622', '#6c4c2e', '#8c6842', '#ae885c'],
    'leather': ['#2a1a10', '#44301c', '#624428', '#82603a', '#a47e54'],
    'coat': ['#1a1614', '#2a2420', '#3e3630', '#58504a', '#766c64'],
    'cloth': ['#3a3228', '#5a4e40', '#7a6c58', '#9c8e76', '#bcb098'],
    'white': ['#6e675a', '#a49c8a', '#cec6b2', '#ebe4d2', '#fffbf0'],
    'bone': ['#6a5e48', '#988a6e', '#c4b898', '#e4d8bc', '#fffaee'],
    'moss': ['#232c16', '#3c4a24', '#5c6c36', '#82984a', '#b4cc74'],
    'bark': ['#21170f', '#352719', '#4e3e2a', '#6c5a40', '#8e7a5a'],
    'fungus': ['#5c5440', '#8a8060', '#b8ac84', '#dcd2ac', '#f6f0d4'],
    'pink': ['#4a2a2a', '#7a4644', '#a86a66', '#cc9490', '#ecc0b8'],
    'ember': ['#6a1c08', '#b0400c', '#e07a1c', '#f8b840', '#fff0a0'],
    'smoke': ['#4a4844', '#6a6862', '#8c8a84', '#b0aea6', '#d4d2ca'],
    'green_gem': ['#163010', '#285a1a', '#43902a', '#76c44c', '#c4f094'],
    'toad': ['#2a2416', '#463e26', '#6a603c', '#948858', '#c4b884'],
    'garnet': ['#3a0c12', '#661a22', '#962a32', '#c85050', '#f09088'],
    'jet': ['#0e0c10', '#1c1820', '#2e2834', '#4a4252', '#746a7c'],
    'glass': ['#2a4450', '#467080', '#74a4b0', '#a8d0d8', '#e0f4f4'],
    'glow': ['#6a5a20', '#a89030', '#e0c850', '#f8ec90', '#fffde0'],
    'parch': ['#6a5a3a', '#968660', '#c2b28a', '#e2d6b0', '#fff6d8'],
    'sponge': ['#5a4a1e', '#8a742e', '#b89c44', '#dcc468', '#f6e49c'],
    'stone': ['#3a3634', '#5a5450', '#7e7872', '#a49e96', '#ccc6bc'],
}
# map character -> (ramp, shade options)
MATS = {
    'S': ('steel', ''), 's': ('steel', 'base=0.38'), 'G': ('gold', ''), 'B': ('brass', ''), 'V': ('silver', ''),
    'W': ('wood', ''), 'L': ('leather', ''), 'C': ('coat', 'base=0.55'), 'c': ('cloth', ''), 'T': ('white', ''),
    'O': ('bone', ''), 'M': ('moss', ''), 'K': ('bark', ''), 'F': ('fungus', ''), 'P': ('pink', ''),
    'E': ('ember', 'light=0,1 base=0.6'), 'Y': ('smoke', 'base=0.55 contrast=0.25'), 'N': ('green_gem', 'contrast=0.6'),
    'D': ('toad', 'contrast=0.6'), 'R': ('garnet', 'contrast=0.6'), 'J': ('jet', 'contrast=0.6 base=0.6'),
    'A': ('glass', 'contrast=0.55'), 'Q': ('glow', 'contrast=0.3 base=0.65'), 'H': ('parch', ''),
    'X': ('sponge', ''), 'Z': ('stone', ''),
}


class Icon:
    def __init__(self, outline='#1c1816', grad=None):
        self.m = [['.'] * N for _ in range(N)]
        self.detail = {}
        self.outline = outline
        self.grad = grad or {}            # material char -> 'X0,Y0,X1,Y1,W'

    # ---- shapes -------------------------------------------------------------------------------
    def px(self, x, y, ch):
        if 0 <= x < N and 0 <= y < N:
            self.m[y][x] = ch

    def rect(self, x, y, w, h, ch):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.px(xx, yy, ch)

    def disc(self, cx, cy, r, ch, ring=0.0):
        for y in range(N):
            for x in range(N):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if d <= r and d >= ring:
                    self.px(x, y, ch)

    def ellipse(self, cx, cy, rx, ry, ch, ring=0.0):
        for y in range(N):
            for x in range(N):
                d = math.hypot((x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry)
                if d <= 1 and d >= ring:
                    self.px(x, y, ch)

    def poly(self, pts, ch):
        for y in range(N):
            for x in range(N):
                if inside(pts, x + 0.5, y + 0.5):
                    self.px(x, y, ch)

    def line(self, x0, y0, x1, y1, ch, w=1.0):
        """A thick line: every pixel whose centre lies within w/2 of the segment."""
        for y in range(N):
            for x in range(N):
                if seg_dist(x + 0.5, y + 0.5, x0, y0, x1, y1) <= w / 2:
                    self.px(x, y, ch)

    def band(self, t0, t1, o0, o1, ch):
        """Along the handheld diagonal: t = x - y (bottom-left -> top-right), o = x + y - 31 (across)."""
        for y in range(N):
            for x in range(N):
                t, o = x - y, x + y - (N - 1)
                if t0 <= t <= t1 and o0 <= o <= o1:
                    self.px(x, y, ch)

    def dot(self, x, y, colour):
        self.detail[(x, y)] = colour

    def flip(self):
        self.m = [row[::-1] for row in self.m]
        self.detail = {(N - 1 - x, y): c for (x, y), c in self.detail.items()}

    # ---- output -------------------------------------------------------------------------------
    def script(self):
        out = [f'size {N} {N}']
        used = sorted({c for row in self.m for c in row if c != '.'})
        for ch in used:
            ramp = MATS[ch][0]
            out.append(f'gradramp {ramp} 10 ' + ' '.join(RAMPS[ramp]))
        out.append('color sil #ff00ff')
        out.append('layer outline')
        out.append('key # sil')
        out.append('grid 0 0')
        out += [''.join('#' if c != '.' else '.' for c in row) for row in self.m]
        out.append('end')
        out.append(f'outline {self.outline} outer')
        out.append('replace #ff00ff none')
        for ch in used:
            ramp, opts = MATS[ch]
            out.append(f'layer m_{ord(ch)}')
            out.append(f'key {ch} {RAMPS[ramp][2]}')
            out.append('grid 0 0')
            out += [''.join(c if c == ch else '.' for c in row) for row in self.m]
            out.append('end')
            g = f' grad={self.grad[ch]}' if ch in self.grad else ''
            o = opts if 'contrast' in opts else (opts + ' contrast=0.5').strip()
            out.append(f'shade {ramp} depth=3 {o}{g}')
        if self.detail:
            out.append('layer detail')
            for (x, y), c in sorted(self.detail.items()):
                out.append(f'px {x} {y} {c}')
        return '\n'.join(out) + '\n'


def inside(pts, x, y):
    c = False
    for i in range(len(pts)):
        (x0, y0), (x1, y1) = pts[i], pts[i - 1]
        if (y0 > y) != (y1 > y) and x < (x1 - x0) * (y - y0) / (y1 - y0) + x0:
            c = not c
    return c


def seg_dist(px_, py_, x0, y0, x1, y1):
    vx, vy = x1 - x0, y1 - y0
    t = max(0, min(1, ((px_ - x0) * vx + (py_ - y0) * vy) / (vx * vx + vy * vy or 1)))
    return math.hypot(px_ - (x0 + t * vx), py_ - (y0 + t * vy))


# =============================================================================================
# Shared parts
# =============================================================================================

def grip(i, t0, t1, ch='L', w=(-1, 1), wraps=True):
    i.band(t0, t1, w[0], w[1], ch)
    if wraps:
        for t in range(t0 + 1, t1, 3):
            for o in range(w[0], w[1] + 1):
                x, y = (t + o + N - 1) // 2, (o - t + N - 1) // 2
                if (t + o + N - 1) % 2 == 0:
                    i.dot(x, y, '#2a1a10')


def helmet_mask(i, ch):
    """A rounded helm seen from the front-left, 24 wide."""
    i.ellipse(16, 13, 11, 10, ch)
    i.rect(5, 13, 22, 9, ch)


# =============================================================================================
# Old gear
# =============================================================================================

def plague_mask():
    i = Icon()
    i.ellipse(16, 6.5, 14.5, 3.2, 'C')               # hat brim
    i.rect(9, 1, 14, 5, 'C')                           # crown
    i.rect(9, 4, 14, 1, 'L')                           # band
    i.ellipse(14, 14, 8.5, 7.5, 'L')                   # hood
    i.rect(6, 14, 17, 9, 'L')
    for cx in (10.5, 18.5):                            # brass-rimmed lenses
        i.disc(cx, 13, 3.2, 'B')
        i.disc(cx, 13, 2.0, 'A')
    i.poly([(11, 17), (18, 17), (28, 29), (25, 30)], 'O')   # the long ivory beak
    i.line(14, 17, 26, 29, 'O', 2.2)
    for x, y in ((9, 12), (17, 12)):
        i.dot(x, y, '#f0fcff')
    i.grad = {'O': '26,29,13,17,0.35'}
    return i


def garb_chest(i, cloth='C', trim='L'):
    i.poly([(4, 3), (11, 3), (13, 6), (19, 6), (21, 3), (28, 3), (30, 13), (25, 14), (25, 29), (7, 29), (7, 14), (2, 13)], cloth)


def doctors_coat():
    i = Icon()
    garb_chest(i)
    for y in range(3, 10):                                       # leather capelet over the shoulders
        for x in range(N):
            if i.m[y][x] == 'C':
                i.m[y][x] = 'L'
    i.rect(13, 6, 6, 4, 'C')                                     # high collar opening
    i.rect(7, 18, 18, 2, 'L')                                    # belt
    i.rect(14, 18, 4, 2, 'B')                                    # buckle
    for y in (12, 15, 22, 25):
        i.rect(15, y, 2, 1, 'B')                                 # brass buttons
    return i


def doctors_trousers():
    i = Icon()
    i.rect(7, 3, 18, 6, 'C')
    i.poly([(7, 8), (15, 8), (14, 29), (7, 29)], 'C')
    i.poly([(17, 8), (25, 8), (25, 29), (18, 29)], 'C')
    i.rect(7, 3, 18, 2, 'L')                                    # waistband
    i.rect(15, 3, 2, 2, 'B')
    return i


def doctors_boots():
    i = Icon()
    for x0 in (3, 17):
        i.rect(x0, 6, 8, 16, 'L')
        i.poly([(x0, 21), (x0 + 12, 21), (x0 + 12, 27), (x0, 27)], 'L')
        i.rect(x0 - 1, 6, 10, 3, 'L')                            # turned-down cuff
        i.rect(x0, 15, 8, 1, 'B')                                # buckle strap
    i.grad = {'L': '0,28,0,6,0.25'}
    return i


def rat_crown():
    i = Icon()
    i.rect(4, 15, 24, 9, 'G')                                   # band
    for x in (4, 10, 16, 22):                                   # pointed tines, each topped with a little rat-ear notch
        i.poly([(x, 16), (x + 6, 16), (x + 3, 5)], 'G')
    for x in (7, 19):
        i.disc(x, 19.5, 2.2, 'R')
    i.disc(13.5, 19.5, 2.2, 'N')
    i.disc(25.5, 19.5, 1.6, 'J')
    i.line(3, 25, 29, 25, 'P', 2)                               # braided rat-tail trim
    for x in range(3, 30, 3):
        i.dot(x, 25, '#7a4644')
    return i


def consecrated_cleaver():
    i = Icon()
    i.poly([(13, 4), (29, 4), (29, 18), (13, 18)], 'S')         # broad square blade (upright, cleaver-wise)
    i.poly([(13, 18), (29, 18), (27, 20), (13, 20)], 's')
    i.rect(13, 4, 16, 1, 's')                                    # spine
    i.disc(25.5, 7.5, 1.5, '.')                                 # hanging hole
    i.rect(19, 8, 2, 7, 'G'); i.rect(17, 10, 6, 2, 'G')        # gold cross
    i.line(4, 28, 14, 13, 'W', 3.2)                             # handle
    i.rect(12, 12, 3, 8, 'G')                                   # collar
    i.dot(25, 7, '#2a2622')
    i.grad = {'S': '13,20,29,4,0.3'}
    return i


def blade_on_diag(i, t0, t1, lo, hi, ch='S'):
    i.band(t0, t1, lo, hi, ch)


def bone_saw():
    i = Icon()
    i.band(-6, 24, -6, 2, 'S')                                   # broad blade
    for t in range(-6, 25, 3):                                   # teeth on the lower edge
        for o in (3, 4):
            x, y = (t + o + 31) // 2, (o - t + 31) // 2
            if (t + o + 31) % 2 == 0:
                i.px(x, y, 's')
    i.band(-10, -7, -4, 4, 'G')                                  # brass collar
    i.band(-26, -11, -2, 2, 'O')                                 # bone grip
    for t in (-14, -20):
        i.dot((t + 31) // 2, (31 - t) // 2, '#3a2e24')
    i.grad = {'S': '0,31,31,0,0.25'}
    return i


def censer_flail():
    i = Icon()
    i.band(-28, -8, -2, 1, 'W')                                  # haft
    i.band(-9, -6, -3, 2, 'B')                                   # brass cap
    for k in range(5):                                           # chain from the cap to the censer
        i.ellipse(14.5 + k * 1.6, 16.5 - k * 1.6, 1.5, 1.5, 'S', ring=0.45)
    i.disc(23.5, 8.5, 6.6, 'B')                                  # the pierced censer ball
    i.rect(17, 8, 13, 1, 'G')
    for x, y in ((21, 5), (25, 5), (23, 11), (20, 11), (26, 11)):
        i.px(x, y, 'J')
    i.grad = {'B': '18,14,28,3,0.25'}
    return i


def gravediggers_spade():
    i = Icon()
    i.band(-28, 6, -1, 1, 'W')                                   # long haft
    i.band(-28, -25, -3, 3, 'W')                                 # T-grip
    i.poly([(17, 6), (24, 0), (31, 7), (25, 14)], 'S')           # blade, rotated square-ish spade
    i.poly([(17, 6), (25, 14), (23, 15), (16, 8)], 's')
    i.grad = {'S': '25,14,24,0,0.3'}
    return i


def lancet():
    i = Icon()
    i.band(2, 22, -2, 1, 'S')
    i.band(20, 24, -1, 0, 'S')                                   # fine point
    i.band(-2, 1, -3, 3, 'V')                                    # silver bolster
    i.band(-20, -3, -2, 2, 'O')                                  # bone scales
    i.dot(10, 23, '#3a2e24'); i.dot(7, 26, '#3a2e24')
    return i


def censer():
    i = Icon()
    for y in (1, 4, 7):
        i.ellipse(15.5, y + 1, 1.6, 1.7, 'S', ring=0.4)          # chain
    i.ellipse(15.5, 11.5, 6, 2.6, 'B')                           # domed lid
    i.rect(14, 9, 3, 2, 'B')
    i.disc(15.5, 19.5, 8.2, 'B')                                 # round bowl
    i.rect(11, 26, 9, 3, 'B')                                    # foot
    i.rect(7, 18, 18, 1, 'G')                                    # rim band
    for x, y in ((11, 15), (15, 14), (20, 15), (13, 22), (18, 22)):
        i.px(x, y, 'J')
    i.grad = {'B': '15,28,15,9,0.3'}
    return i


def pyre_torch():
    i = Icon()
    i.band(-28, 2, -1, 1, 'W')
    i.band(0, 8, -3, 3, 'c')                                     # rag wrapping
    i.ellipse(23, 8, 5.5, 7.5, 'E')                              # flame
    i.ellipse(26, 4, 3, 4, 'E')
    i.dot(22, 10, '#fff8d0'); i.dot(23, 9, '#fff8d0')
    return i


def pomander():
    i = Icon()
    i.line(16, 0, 16, 10, 'L', 1.6)                              # ribbon
    i.rect(13, 0, 6, 2, 'L')
    i.disc(16, 19, 10, 'V')                                      # pierced silver ball
    i.rect(6, 18, 20, 2, 'G')                                    # gold hinge band
    for x, y in ((11, 14), (16, 13), (21, 14), (9, 23), (14, 24), (19, 24), (23, 22), (16, 28)):
        i.disc(x + 0.5, y + 0.5, 1.2, 'M')                        # herbs through the holes
    i.rect(14, 8, 4, 2, 'G')
    return i


def rat_tail_bracelet():
    i = Icon()
    i.ellipse(16, 17, 13, 11, 'P', ring=0.62)                     # braided tail loop
    for a in range(0, 360, 20):                                   # braid marks
        x = 16 + 11.0 * math.cos(math.radians(a)); y = 17 + 8.6 * math.sin(math.radians(a))
        i.dot(int(x), int(y), '#7a4644')
    i.rect(13, 25, 6, 5, 'B')                                     # brass clasp
    i.rect(15, 29, 2, 2, 'B')
    return i


def physicians_monocle():
    i = Icon()
    i.disc(13, 13, 10, 'B')
    i.disc(13, 13, 7.6, 'A')
    i.line(21, 20, 30, 30, 'G', 1.4)                              # chain
    for k in range(4):
        i.ellipse(23 + k * 2.2, 22 + k * 2.2, 1.3, 1.3, 'G', ring=0.4)
    i.dot(9, 8, '#f0fcff'); i.dot(10, 8, '#f0fcff'); i.dot(9, 9, '#f0fcff')
    return i


def amulet(i, gem='N', setting='G', chain='G'):
    i.line(5, 0, 13, 13, chain, 1.3)
    i.line(27, 0, 19, 13, chain, 1.3)
    i.disc(16, 20, 9, setting)
    i.disc(16, 20, 5.6, gem)


def plaguebane_amulet():
    i = Icon()
    amulet(i)
    i.dot(14, 17, '#e8ffc8'); i.dot(13, 18, '#e8ffc8')
    return i


# =============================================================================================
# Hallowed (steel, white tabard, gold) and Blightborn (bark, moss, fungus)
# =============================================================================================

def hallowed_sallet():
    i = Icon()
    i.ellipse(15, 13, 11, 10, 'S')                                # rounded helm
    i.poly([(15, 13), (31, 21), (31, 25), (18, 24)], 'S')         # long tail at the back (right)
    i.rect(4, 13, 16, 3, 's')                                     # visor brow
    i.rect(5, 16, 14, 1, 'J')                                     # eye slit
    i.poly([(4, 17), (12, 17), (4, 28)], 'S')                     # the beak, steel, pointing down
    i.line(15, 3, 15, 9, 'G', 1.6)                                # crest
    i.dot(6, 14, '#ffffff')
    i.grad = {'S': '24,26,6,4,0.3'}
    return i


def hallowed_brigandine():
    i = Icon()
    garb_chest(i, 'T')
    i.poly([(4, 3), (11, 3), (13, 6), (19, 6), (21, 3), (28, 3), (30, 13), (25, 14), (25, 15), (7, 15), (7, 14), (2, 13)], 'S')
    i.rect(15, 16, 2, 11, 'G'); i.rect(11, 19, 10, 2, 'G')      # gold cross on the tabard
    i.rect(7, 15, 18, 1, 'L')
    for x in range(8, 25, 4):
        i.dot(x, 9, '#fff0b0')                                    # rivets
    return i


def hallowed_cuisses():
    i = doctors_trousers()
    i.m = [[('S' if c == 'C' else c) for c in row] for row in i.m]
    i.rect(7, 16, 8, 3, 's'); i.rect(17, 16, 8, 3, 's')          # knee cops
    i.rect(10, 17, 2, 1, 'G'); i.rect(20, 17, 2, 1, 'G')
    return i


def hallowed_sabatons():
    i = Icon()
    for x0 in (3, 17):
        i.rect(x0, 8, 8, 13, 'S')
        i.poly([(x0, 20), (x0 + 12, 22), (x0 + 12, 27), (x0, 27)], 'S')
        for y in (12, 16, 20):
            i.rect(x0, y, 8 if y < 20 else 12, 1, 's')            # lames
        i.rect(x0, 8, 8, 1, 'G')
    return i


def blightborn_cowl():
    i = Icon()
    i.ellipse(16, 14, 12, 12, 'K')
    i.rect(4, 14, 24, 12, 'K')
    i.ellipse(16, 17, 7, 7, 'J')                                  # the shadow inside
    i.rect(9, 17, 14, 9, 'J')
    i.ellipse(16, 6, 11, 4, 'M')                                  # mossy brow
    for x, y in ((6, 20), (24, 12), (8, 9), (26, 22)):
        i.disc(x, y, 2.2, 'M')
    i.disc(9.5, 4.5, 2, 'F'); i.disc(22.5, 3.5, 1.6, 'F')        # fungal knobs
    i.dot(13, 18, '#c4f094'); i.dot(19, 18, '#c4f094')           # two pale-green glints
    return i


def blightborn_husk():
    i = Icon()
    garb_chest(i, 'K')
    for x, y, r in ((10, 12, 3), (21, 20, 3.5), (12, 25, 2.5), (23, 9, 2.2)):
        i.disc(x, y, r, 'M')
    i.ellipse(6, 4, 5, 2, 'F'); i.ellipse(26, 4, 5, 2, 'F')       # shelf fungus on the shoulders
    i.line(16, 7, 16, 28, 'k' if False else 'K', 1)
    return i


def blightborn_greaves():
    i = doctors_trousers()
    i.m = [[('K' if c in 'CB' else 'M' if c == 'L' else c) for c in row] for row in i.m]
    for x, y in ((10, 14), (21, 20), (9, 24), (22, 11)):
        i.disc(x, y, 2, 'M')
    return i


def blightborn_treads():
    i = doctors_boots()
    i.m = [[('K' if c in 'LB' else c) for c in row] for row in i.m]
    i.grad = {}
    for x0 in (3, 17):
        i.rect(x0 - 1, 6, 10, 3, 'M')
        for k in range(0, 12, 3):
            i.px(x0 + k, 28, 'K'); i.px(x0 + k + 1, 29, 'K')      # root-toes
    return i


def hallowed_falchion():
    i = Icon()
    for t in range(-4, 27):
        lo = -4 if t < 10 else -6                                 # broadens toward the tip
        if t >= 21:
            lo = -6 + (t - 20)
        i.band(t, t, lo, 2, 'S')
    i.band(0, 1, -1, -1, 'G')
    i.band(-8, -5, -7, 7, 'G')                                    # guard
    i.band(-20, -9, -2, 2, 'L')
    i.band(-24, -21, -3, 3, 'G')                                  # pommel
    i.grad = {'S': '4,28,28,4,0.25'}
    return i


def hallowed_morning_star():
    i = Icon()
    i.band(-28, 4, -2, 1, 'W')
    i.band(0, 2, -3, 3, 'G')
    i.disc(21.5, 9.5, 6.6, 'S')
    for a in range(0, 360, 45):                                   # spikes
        x = 21.5 + 8.6 * math.cos(math.radians(a)); y = 9.5 + 8.6 * math.sin(math.radians(a))
        i.line(21.5, 9.5, x, y, 'S', 2.0)
    i.line(15, 9, 28, 9, 'G', 1.6)                                # gold band round the head
    i.dot(19, 7, '#ffffff')
    return i


def hallowed_bill():
    i = Icon()
    i.band(-30, 6, -1, 1, 'W')
    i.poly([(18, 13), (24, 2), (30, 0), (27, 8), (31, 10), (24, 16)], 'S')    # blade with a forward spike
    i.poly([(18, 13), (14, 9), (16, 7), (21, 11)], 'S')                       # back hook
    i.band(4, 7, -3, 3, 'G')
    i.grad = {'S': '20,16,30,0,0.3'}
    return i


def hallowed_quarrel():
    i = Icon()
    i.band(-22, 16, 0, 1, 'W')
    i.band(16, 22, -3, 3, 'S'); i.band(23, 26, -1, 1, 'S')        # broad head
    i.band(13, 15, -2, 2, 'G')
    i.band(-28, -19, -5, 4, 'T')                                  # white fletching
    i.band(-28, -19, 0, 1, 'W')
    return i


def blightborn_gnawblade():
    i = Icon()
    i.band(-4, 24, -4, 2, 'K')                                    # bark blade
    i.band(-2, 20, -3, -1, 'M')                                   # moss along the flat
    for t in range(-4, 25, 2):                                    # a gnawing edge of thorns
        x, y = (t + 3 + 31) // 2, (3 - t + 31) // 2
        if (t + 3 + 31) % 2 == 0:
            i.px(x, y, 'O')
    i.band(-8, -5, -6, 6, 'K')
    i.band(-22, -9, -2, 2, 'W')
    i.disc(4.5, 26.5, 2.4, 'N')
    i.dot(18, 10, '#c4f094')
    return i


def blightborn_thresher():
    i = Icon()
    i.band(-30, 0, -2, 1, 'K')                                    # root haft
    i.ellipse(21, 10, 9.5, 7.5, 'F')                              # the spore-heavy cap
    i.ellipse(21, 13.5, 8, 3, 'K')                                # its dark gills
    for x, y in ((17, 7), (23, 6), (26, 10), (19, 10)):
        i.disc(x, y, 1.3, 'M')
    i.dot(14, 5, '#f6f0d4')
    return i


def blightborn_reaper():
    i = Icon()
    i.line(6, 31, 15, 3, 'K', 2.6)                                  # snath of twisted root
    for y in range(N):                                              # crescent blade: between two arcs, hanging right
        for x in range(N):
            d1 = math.hypot(x + 0.5 - 15, y + 0.5 - 18) 
            d2 = math.hypot(x + 0.5 - 13, y + 0.5 - 22)
            if d1 <= 16 and d2 > 15.5 and y < 14 and x > 14:
                i.px(x, y, 'M')
    for x in range(16, 31):                                         # pale thorn edge along the inner curve
        for y in range(N):
            if i.m[y][x] == 'M' and (y + 1 >= N or i.m[y + 1][x] == '.'):
                i.px(x, y, 'O')
                break
    i.disc(15, 3.5, 2.2, 'F')
    i.rect(8, 18, 5, 2, 'K')                                        # hand grip
    return i


def ring(i, cx=16, cy=19, ch='G'):
    i.ellipse(cx, cy, 11, 9, ch, ring=0.66)


def toadstone_ring():
    i = Icon(); ring(i)
    i.ellipse(16, 10, 6.5, 5.5, 'G')
    i.ellipse(16, 9.5, 5, 4.2, 'D')
    i.dot(14, 8, '#e4dcb0')
    return i


def bezoar_stone():
    i = Icon()
    i.ellipse(16, 18.5, 10, 10.5, 'D')                              # the smooth stone
    i.ellipse(16, 9.5, 7, 3, 'V')                                   # silver cap
    for x in (10, 16, 22):                                          # three short prongs gripping it
        i.line(x, 10, x + (x - 16) * 0.35, 16, 'V', 1.6)
    i.ellipse(16, 4.5, 2.4, 2.4, 'V', ring=0.45)                    # hanging loop
    i.dot(11, 17, '#e4dcb0'); i.dot(12, 16, '#e4dcb0')
    return i


def abracadabra_amulet():
    i = Icon()
    i.line(6, 0, 12, 9, 'L', 1.2); i.line(26, 0, 20, 9, 'L', 1.2)
    i.poly([(4, 9), (28, 9), (16, 30)], 'H')                       # folded charm, point down
    for k, y in enumerate(range(12, 27, 3)):                       # the dwindling lines of the charm
        half = 10 - k * 2
        if half > 0:
            for x in range(16 - half, 16 + half):
                if (x // 2 + k) % 3 != 2:
                    i.dot(x, y, '#4a3a26')
    return i


def vinegar_sponge():
    i = Icon()
    i.band(-28, -6, -1, 1, 'W')                                    # short rod
    i.ellipse(21, 11, 9, 8, 'X')
    for x, y in ((17, 8), (22, 6), (25, 11), (19, 13), (23, 15), (16, 12), (27, 8)):
        i.px(x, y, 'K')                                            # pores
    i.band(-7, -5, -3, 3, 'V')
    return i


def pilgrims_lantern():
    i = Icon()
    i.ellipse(16, 3, 4, 3, 'B', ring=0.5)                          # hoop
    i.poly([(10, 6), (22, 6), (24, 9), (8, 9)], 'B')                # cap
    i.rect(9, 9, 14, 16, 'Q')                                      # pale glow behind horn panes
    for x in (9, 15, 22):
        i.rect(x, 9, 1 if x != 15 else 2, 16, 'B')
    i.rect(8, 25, 16, 3, 'B')
    i.disc(16, 17, 2, 'E')
    return i


def mourning_brooch():
    i = Icon()
    i.ellipse(16, 15, 10, 12, 'V')
    i.ellipse(16, 15, 7.5, 9.5, 'J')
    i.dot(13, 10, '#9a90a4'); i.dot(13, 11, '#9a90a4')
    return i


def ratcatchers_bell():
    i = Icon()
    i.rect(14, 1, 4, 9, 'W')                                        # wooden handle
    i.rect(13, 9, 6, 2, 'B')
    i.poly([(12, 11), (20, 11), (26, 26), (6, 26)], 'B')            # flared bell
    i.ellipse(16, 11.5, 4, 2, 'B')
    i.ellipse(16, 26, 10.5, 2.4, 'B')
    i.disc(16, 29.5, 2, 'S')                                        # clapper
    i.grad = {'B': '16,28,10,10,0.25'}
    return i


def physicians_satchel():
    i = Icon()
    i.ellipse(16, 8, 12, 7, 'L', ring=0.8)                          # strap
    i.rect(4, 12, 24, 16, 'L')
    i.poly([(4, 12), (28, 12), (26, 21), (6, 21)], 'C')             # flap
    i.rect(14, 18, 4, 5, 'B')                                       # buckle
    i.rect(15, 19, 2, 2, 'C')
    return i


def reliquary():
    i = Icon()
    i.poly([(5, 13), (16, 3), (27, 13)], 'G')                       # little gabled roof
    i.rect(6, 13, 20, 15, 'G')
    i.rect(9, 16, 14, 9, 'J')                                       # window onto the relic
    i.disc(16, 20.5, 2.6, 'R')
    i.rect(15, 0, 2, 5, 'G'); i.rect(13, 1, 6, 2, 'G')             # cross finial
    return i


def blight_seed():
    i = Icon()
    i.ellipse(16, 17, 9, 12, 'K')
    for y in range(8, 28, 4):                                       # mossy ribs
        i.ellipse(16, y + 1, 7.5, 1.3, 'M')
    i.disc(16, 17, 2.5, 'N')                                        # a green glow at the heart
    i.line(16, 1, 16, 6, 'M', 1.4)
    i.dot(15, 16, '#e8ffc8')
    return i


def gnawing_ring():
    i = Icon(); ring(i, ch='K')
    for a in range(0, 360, 30):                                     # thorns round the inside
        x = 16 + 7.0 * math.cos(math.radians(a)); y = 19 + 5.6 * math.sin(math.radians(a))
        i.px(int(x), int(y), 'O')
    i.disc(16, 10, 3, 'N')
    return i


def mould_garland():
    i = Icon()
    i.ellipse(16, 16, 14, 13, 'M', ring=0.58)
    for a in range(0, 360, 40):
        x = 16 + 11.5 * math.cos(math.radians(a + 15)); y = 16 + 10.7 * math.sin(math.radians(a + 15))
        i.disc(x, y, 2.2, 'F')                                      # pale fungi
    return i


ICONS = {f.__name__: f for f in [
    plague_mask, doctors_coat, doctors_trousers, doctors_boots, rat_crown, consecrated_cleaver, bone_saw, censer_flail,
    gravediggers_spade, lancet, censer, pyre_torch, pomander, rat_tail_bracelet, physicians_monocle, plaguebane_amulet,
    hallowed_sallet, hallowed_brigandine, hallowed_cuisses, hallowed_sabatons, blightborn_cowl, blightborn_husk,
    blightborn_greaves, blightborn_treads, hallowed_falchion, hallowed_morning_star, hallowed_bill, hallowed_quarrel,
    blightborn_gnawblade, blightborn_thresher, blightborn_reaper, toadstone_ring, bezoar_stone, abracadabra_amulet,
    vinegar_sponge, pilgrims_lantern, mourning_brooch, ratcatchers_bell, physicians_satchel, reliquary, blight_seed,
    gnawing_ring, mould_garland]}
HANDHELD = {'consecrated_cleaver', 'bone_saw', 'censer_flail', 'gravediggers_spade', 'lancet', 'pyre_torch', 'hallowed_falchion',
            'hallowed_morning_star', 'hallowed_bill', 'blightborn_gnawblade', 'blightborn_thresher', 'blightborn_reaper'}


def build(name):
    os.makedirs(SRC, exist_ok=True)
    src = os.path.join(SRC, f'{name}.px')
    open(src, 'w').write(ICONS[name]().script())
    subprocess.run([sys.executable, PX, 'build', src, os.path.join(ITEMS, f'{name}.png')], check=True, capture_output=True)
    model = os.path.join(ASSETS, 'models', 'item', f'{name}.json')
    if name == 'plague_mask' or not os.path.exists(model) or 'generated' in open(model).read() or 'handheld' in open(model).read():
        if name != 'plague_mask' or not os.path.exists(model):
            write_json(model, {'parent': 'bromaxpestilence:item/plague_weapon' if name in HANDHELD else 'minecraft:item/generated',
                               'textures': {'layer0': f'bromaxpestilence:item/{name}'}})
    return f'textures/item/{name}.png'


if __name__ == '__main__':
    names = sys.argv[1:] or list(ICONS)
    made = [build(n) for n in names]
    handmade = os.path.join(os.path.dirname(__file__), 'handmade.txt')
    have = open(handmade).read().splitlines()
    with open(handmade, 'a') as f:
        for m in made:
            if m not in have:
                f.write(m + '\n')
    print('built', len(made))
