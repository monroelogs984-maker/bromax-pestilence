#!/usr/bin/env python3
"""Infested blocks (see world/Infestation): vanilla textures pulled toward ashen grey-green, with
tileable mould patches grown as random walks (dark core, mid body, pale fuzzy rim), and the Plague
Fungus plant. Writes textures, block/item models and blockstates.

    python3 tools/infested_assets.py
"""
import os
import random
import sys

sys.path.insert(0, os.path.dirname(__file__))
from gen_assets import ASSETS, write_json  # noqa: E402
from gen_assets import write_png as _write_png  # noqa: E402
from vanilla_afflicted import jar_png  # noqa: E402
from remaster import hexc, gradient_map, grid  # noqa: E402

TEX = os.path.join(ASSETS, 'textures', 'block')
MOULD = [hexc('#2f3a2c'), hexc('#4a5844'), hexc('#6d7a62'), hexc('#97a088')]   # dark core -> pale rim
SPORE = hexc('#c4c8a8')


def mix(a, b, t):
    return tuple(int(a[k] + (b[k] - a[k]) * t) for k in range(3)) + (a[3],)


def sicken(img, ramp, amount):
    """Pull vanilla's colours toward a grey-green ramp of the same values: still that block, but ill."""
    sick = gradient_map(img, ramp)
    return [[mix(img[y][x], sick[y][x], amount) if img[y][x][3] else img[y][x] for x in range(16)] for y in range(16)]


def mould(img, seed, patches, size, spores=2):
    """Tileable mould patches: each is a random walk; its cells get the core shade, their neighbours the
    body, the next ring a pale rim, blended over the block so its grain still shows."""
    rng = random.Random(seed)
    depth = {}
    for _ in range(patches):
        x, y = rng.randrange(16), rng.randrange(16)
        for _ in range(size):
            depth[(x % 16, y % 16)] = 0
            x += rng.choice((-1, 0, 1)); y += rng.choice((-1, 0, 1))
    for ring in (1, 2):
        for (x, y), d in list(depth.items()):
            if d != ring - 1:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                p = ((x + dx) % 16, (y + dy) % 16)
                if p not in depth and rng.random() < (0.9 if ring == 1 else 0.45):
                    depth[p] = ring
    out = [row[:] for row in img]
    for (x, y), d in depth.items():
        tone = MOULD[{0: 0, 1: 1, 2: 3}[d]] if d != 1 or (x + y) % 3 else MOULD[2]
        out[y][x] = mix(img[y][x], tone, (0.85, 0.75, 0.45)[d])
    cores = [p for p, d in depth.items() if d == 1]
    for _ in range(spores):                     # pale spore heads: 2-px pairs on the body, never lone specks
        if not cores:
            break
        x, y = rng.choice(cores)
        out[y][x] = SPORE
        out[y][(x + 1) % 16] = mix(SPORE, MOULD[2], 0.5)
    return out


def write_block(name, img):
    _write_png(os.path.join(TEX, f'{name}.png'), img, force=True)


SOIL = ['#262420', '#3a3830', '#4e4c40', '#6a6656', '#86806a']
STONE = ['#2e302c', '#4a4c46', '#62655c', '#7c8074', '#9a9e90']
SAND = ['#5a5848', '#767260', '#8e8a72', '#a8a288', '#c0b89a']
BARK = ['#221e18', '#363026', '#4a4234', '#5e5644', '#766c56']


def main():
    made = {}
    made['infested_dirt'] = mould(sicken(jar_png('block/dirt'), SOIL, 0.42), 11, 3, 9)
    made['infested_stone'] = mould(sicken(jar_png('block/stone'), STONE, 0.5), 22, 4, 12, spores=3)
    made['infested_cobblestone'] = mould(sicken(jar_png('block/cobblestone'), STONE, 0.5), 13, 4, 7)
    made['infested_sand'] = mould(sicken(jar_png('block/sand'), SAND, 0.55), 14, 3, 8)
    made['infested_gravel'] = mould(sicken(jar_png('block/gravel'), STONE, 0.5), 25, 4, 11, spores=3)
    made['infested_mud'] = mould(sicken(jar_png('block/mud'), SOIL, 0.45), 16, 3, 9)
    made['infested_log'] = mould(sicken(jar_png('block/oak_log'), BARK, 0.6), 17, 3, 10, spores=3)
    made['infested_log_top'] = mould(sicken(jar_png('block/oak_log_top'), BARK, 0.55), 18, 2, 6, spores=1)
    for n, img in made.items():
        write_block(n, img)
    # Plague Fungus: three pale, grey-green caps on thin stalks, lit from the top-left.
    fungus = grid([
        '................',
        '................',
        '................',
        '.....LLL........',
        '....LMMML.......',
        '...LMMMMDD..LL..',
        '...DDggDD..LMMD.',
        '.....sS...LMMMDD',
        '.....sS...DDggD.',
        '..LL.sS....sS...',
        '.LMMDsS....sS...',
        '.DDgDsS....sS...',
        '...sSsS....sS...',
        '...sSsS..LLsS...',
        '...sSsSssLMDsS..',
        '................'],
        {'L': '#a8b096', 'M': '#7e8a6e', 'D': '#4e5a48', 'g': '#c4c0a0', 's': '#b8b49c', 'S': '#8a8670', 'd': '#3a3a30'})
    write_block('plague_fungus', fungus)

    M = 'bromaxpestilence'
    for n in ('infested_dirt', 'infested_stone', 'infested_cobblestone', 'infested_sand', 'infested_gravel', 'infested_mud'):
        write_json(os.path.join(ASSETS, 'models', 'block', f'{n}.json'), {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/{n}'}})
        write_json(os.path.join(ASSETS, 'blockstates', f'{n}.json'), {'variants': {'': {'model': f'{M}:block/{n}'}}})
        write_json(os.path.join(ASSETS, 'models', 'item', f'{n}.json'), {'parent': f'{M}:block/{n}'})
    tex = {'end': f'{M}:block/infested_log_top', 'side': f'{M}:block/infested_log'}
    write_json(os.path.join(ASSETS, 'models', 'block', 'infested_log.json'), {'parent': 'minecraft:block/cube_column', 'textures': tex})
    write_json(os.path.join(ASSETS, 'models', 'block', 'infested_log_horizontal.json'), {'parent': 'minecraft:block/cube_column_horizontal', 'textures': tex})
    write_json(os.path.join(ASSETS, 'blockstates', 'infested_log.json'), {'variants': {
        'axis=y': {'model': f'{M}:block/infested_log'},
        'axis=z': {'model': f'{M}:block/infested_log_horizontal', 'x': 90},
        'axis=x': {'model': f'{M}:block/infested_log_horizontal', 'x': 90, 'y': 90}}})
    write_json(os.path.join(ASSETS, 'models', 'item', 'infested_log.json'), {'parent': f'{M}:block/infested_log'})
    write_json(os.path.join(ASSETS, 'models', 'block', 'plague_fungus.json'), {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:cutout',
                                                                              'textures': {'cross': f'{M}:block/plague_fungus'}})
    write_json(os.path.join(ASSETS, 'blockstates', 'plague_fungus.json'), {'variants': {'': {'model': f'{M}:block/plague_fungus'}}})
    write_json(os.path.join(ASSETS, 'models', 'item', 'plague_fungus.json'), {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/plague_fungus'}})
    print('wrote', len(made) + 1, 'textures')


if __name__ == '__main__':
    main()
