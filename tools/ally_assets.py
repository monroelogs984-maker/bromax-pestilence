#!/usr/bin/env python3
"""Models, textures and animations for the allies: Watchman, Searcher, Herbwife, Mendicant Friar,
Lazaretto Nurse, Hallowed Knight (on the herald body, with open human faces instead of hoods) and
the Ratter terrier.

    python3 tools/ally_assets.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import gen_assets as g  # noqa: E402
from gen_assets import cube, swing, build, ASSETS  # noqa: E402
from scourge_assets import out, anim, kf  # noqa: E402
from roster_assets import visor, cross  # noqa: E402

SKIN = '#c89a78'


def face(hair, skin=SKIN, eye='#2a2018', brow=None, beard=None, cap_rows=2):
    """An open, friendly face: hair (or a coif) across the top, two eyes, a mouth."""
    def d(put, w, h):
        for y in range(h):
            for x in range(w):
                put(x, y, hair if y < cap_rows else skin)
        put(1, 4, '#e8e0d4'); put(2, 4, eye)
        put(w - 2, 4, '#e8e0d4'); put(w - 3, 4, eye)
        if brow:
            put(1, 3, brow); put(2, 3, brow); put(w - 2, 3, brow); put(w - 3, 3, brow)
        put(w // 2 - 1, 5, '#a87a5a')                                    # nose shadow
        for x in range(w // 2 - 1, w // 2 + 1):
            put(x, 6, '#8a5a48')
        if beard:
            for y in range(6, h):
                for x in range(1, w - 1):
                    if y > 6 or x in (1, w - 2):
                        put(x, y, beard)
        put(0, cap_rows, hair); put(w - 1, cap_rows, hair)              # hair at the temples
    return d


def mats(*colours, kind='cloth'):
    g.HERALD_MATS.update({c: kind for c in colours})


def humans():
    mats('#4a4036', '#2e2a26', '#3a3a3a', '#d8d0c0', '#4a5a3a', '#6a5a3a', '#5a4632', '#e8e0d4', '#7a3a30', '#6a7a5a', '#e8e0c8')
    mats('#9aa4aa', '#7a848a', '#c09a48', '#e8c86a', kind='metal')
    g.HERALD_MATS.update({'#a888c8': 'cloth', '#3a2a1a': 'leather', '#8a6a3a': 'wood'})
    # Watchman: buff coat, kettle hat, halberd and lantern.
    g.herald('watchman', '#4a4036', '#4a4036', [
        cube('skull', [-5.5, 31, -5.5], [11, 1, 11], '#7a848a'), cube('skull', [-4.5, 32, -4.5], [9, 2, 9], '#9aa4aa'),
        cube('torso', [-4.5, 13, -2.6], [9, 10, 1], '#7a3a30'),                                   # the town's colours
        cube('right_arm', [-6.5, -4, -0.5], [1, 40, 1], 'cane', rim=False),                       # halberd shaft
        cube('right_arm', [-7, 30, -3], [2, 5, 2], '#9aa4aa'), cube('right_arm', [-6.5, 31, -5], [1, 3, 2], '#9aa4aa'),
        cube('right_arm', [-6.5, 35, -0.5], [1, 3, 1], '#9aa4aa'),
        cube('left_arm', [5, 5, -1], [2, 1, 2], '#3a3a3a'), cube('left_arm', [4.5, 2, -1.5], [3, 3, 3], '#e8c86a'),   # lantern
        cube('left_arm', [5.5, 6, -0.5], [1, 4, 1], '#3a3a3a', rim=False),
    ], face=face('#5a4632', brow='#3a2a1a', beard='#5a4632'), skirt=False, legs='#2e2a26', seed=701)
    # Searcher of the dead: dark dress, white coif, the white wand searchers carried.
    g.herald('searcher', '#3a3a3a', '#2e2a26', [
        cube('skull', [-4.5, 30, -4.5], [9, 3, 9], '#2e2a26'),
        cube('torso', [-4.5, 21, -3.5], [9, 3, 7], '#2e2a26'),                                     # dark hooded cape
        cube('torso', [-0.5, 12, -2.6], [1, 10, 1], '#7a3a30', rim=False),                         # a red cord: the parish's mark
        cube('right_arm', [-6.5, 0, -0.5], [1, 22, 1], '#e8e0d4', rim=False),                      # the white wand
    ], face=face('#2e2a26', cap_rows=2), seed=702)
    # Herbwife: green shawl, a basket of herbs on her back.
    g.herald('herbwife', '#4a5a3a', '#6a7a5a', [
        cube('torso', [-3.5, 13, 2], [7, 7, 4], '#8a6a3a', noise=8),
        cube('torso', [-3, 20, 3], [2, 2, 2], '#4a6a3a'), cube('torso', [0, 20, 2.5], [2, 3, 2], '#a888c8'), cube('torso', [2, 20, 3.5], [1, 2, 1], '#4a6a3a'),
        cube('left_arm', [5.5, 6, -0.5], [1, 4, 1], '#4a6a3a', rim=False), cube('left_arm', [5, 9, -1], [2, 2, 2], '#a888c8'),
    ], face=face('#6a5a48', brow='#4a3a2a'), seed=703)
    # Mendicant Friar: brown habit, rope belt, tonsure, a wooden cross on a cord.
    g.herald('mendicant_friar', '#5a4632', '#5a4632', [
        cube('torso', [-0.5, 14, -2.7], [1, 4, 1], '#8a6a3a', rim=False), cube('torso', [-1.5, 16, -2.7], [3, 1, 1], '#8a6a3a', rim=False),
        cube('torso', [-5, 20, 2], [10, 4, 3], '#5a4632'),                                         # hood thrown back
        cube('left_arm', [5.5, 0, -0.5], [1, 22, 1], 'cane', rim=False),                           # walking staff
    ], face=face('#6a4a30', brow='#4a3020', cap_rows=1), belt='#c8b080', seed=704)
    # Lazaretto Nurse: dark dress, white apron and wimple, a satchel.
    g.herald('lazaretto_nurse', '#3a3442', '#e8e0d4', [
        cube('skull', [-4.5, 29, -4.5], [9, 4, 9], '#e8e0d4'),
        cube('torso', [-4, 4, -2.6], [8, 18, 1], '#e8e0d4'),
        cube('torso', [3.5, 9, -1.5], [2, 4, 3], '#5a3d22'),
    ], face=face('#e8e0d4', cap_rows=2), seed=705)
    # Hallowed Knight: Hallowed plate, a white tabard with a gold cross, a longsword.
    g.herald('hallowed_knight', '#9aa4aa', '#9aa4aa', [
        cube('skull', [-4.5, 23.5, -4.5], [9, 9, 9], '#9aa4aa', decor={'north': visor}),
        cube('skull', [-0.5, 32.5, -3], [1, 2, 6], '#c09a48'),
        cube('torso', [-4.5, 5, -2.7], [9, 18, 1], '#e8e0c8', decor={'north': cross}),
        cube('torso', [-5.5, 20, -3.5], [11, 4, 7], '#7a848a'),                                    # pauldrons
        cube('right_arm', [-6.5, -1, -0.5], [1, 9, 1], '#e0e4e8', rim=False),                    # blade, point down
        cube('right_arm', [-8, 8, -1], [4, 1, 2], '#c09a48'), cube('right_arm', [-6.5, 9, -0.5], [1, 3, 1], '#3a2a1a', rim=False),
    ], face=visor, skirt=False, sleeves='#9aa4aa', legs='#7a848a', belt='#c09a48', seed=706)
    human = json.load(open(os.path.join(ASSETS, 'animations', 'entity', 'ratcatcher.animation.json')))['animations']
    for n in ('watchman', 'searcher', 'herbwife', 'mendicant_friar', 'lazaretto_nurse', 'hallowed_knight'):
        anim(n, human)


def ratter():
    tan, tan2, brown, dark, nose, eye = '#c8b490', '#a8946e', '#6a4a30', '#3a2a1e', '#1e1814', '#1a1410'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 7, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 8, -5]},
             {'name': 'tail', 'parent': 'body', 'pivot': [0, 9, 5]}] + [
            {'name': n, 'parent': 'root', 'pivot': [x, 5, z]} for n, x, z in
            (('left_front_leg', 1.5, -3.5), ('right_front_leg', -1.5, -3.5), ('left_hind_leg', 1.5, 3.5), ('right_hind_leg', -1.5, 3.5))]

    def patch(put, w, h):
        for y in range(h):
            for x in range(w // 2, w):
                if (x * 3 + y) % 7 < 4:
                    put(x, y, brown)

    def dog_face(put, w, h):
        put(1, 1, eye); put(w - 2, 1, eye)
    cubes = [
        cube('body', [-2.5, 5, -5], [5, 4, 10], tan, decor={'east': patch, 'up': patch}, mat='fur'),
        cube('head', [-2, 6.5, -9], [4, 4, 4], tan, decor={'north': dog_face}, mat='fur'),
        cube('head', [-1.5, 6.5, -11], [3, 2, 2], tan2, mat='fur'), cube('head', [-0.5, 7.5, -11.2], [1, 1, 1], nose, rim=False),
        cube('head', [-1.5, 5.5, -10], [3, 1, 2], tan2, mat='fur'),                                   # wiry beard
        cube('head', [-2, 10.5, -7], [1, 2, 1], brown, mat='fur'), cube('head', [1, 10.5, -7], [1, 2, 1], brown, mat='fur'),
        cube('tail', [-0.5, 9, 4.5], [1, 4, 1], tan, mat='fur'),
    ]
    for n, x, z in (('left_front_leg', 0.5, -4.5), ('right_front_leg', -2.5, -4.5), ('left_hind_leg', 0.5, 2.5), ('right_hind_leg', -2.5, 2.5)):
        cubes.append(cube(n, [x, 0, z], [2, 5, 2], tan2, mat='fur'))
    geo, tex, ident = out('ratter')
    build('ratter', bones, cubes, 711, geo, tex, ident, bounds=(1, 1, 1), mats={eye: 'glow' if False else 'fur'})
    walk = {'left_front_leg': {'rotation': [swing(35, 900), 0, 0]}, 'right_front_leg': {'rotation': [swing(35, 900, 180), 0, 0]},
            'left_hind_leg': {'rotation': [swing(35, 900, 180), 0, 0]}, 'right_hind_leg': {'rotation': [swing(35, 900), 0, 0]},
            'tail': {'rotation': [0, 0, swing(25, 900)]}, 'head': {'rotation': [swing(4, 900), 0, 0]}}
    idle = {'tail': {'rotation': [0, 0, swing(20, 400)]}, 'head': {'rotation': [swing(4, 60), swing(10, 35), 0]}}
    anim('ratter', {'misc.idle': {'loop': True, 'animation_length': 6.0, 'bones': idle},
                    'move.walk': {'loop': True, 'animation_length': 0.4, 'bones': walk},
                    'attack.bite': {'loop': False, 'animation_length': 0.4, 'bones': {
                        'head': {'rotation': kf((0, [0, 0, 0]), (0.15, [-25, 0, 0]), (0.25, [15, 0, 0]), (0.4, [0, 0, 0]))}}}})


if __name__ == '__main__':
    humans()
    ratter()
    print('allies written')
