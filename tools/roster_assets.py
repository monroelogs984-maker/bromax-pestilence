#!/usr/bin/env python3
"""Models, textures and animations for the 0.11 additions: the new Afflicted beasts (fox, goat,
llama, on vanilla geometry), four Heralds (Captain, Penitent, Alchemist, Body Snatcher), the
Bloated Carp and Carrion Kite, the Death-Knell, and the Hallowed and Blightborn armour.

    python3 tools/roster_assets.py

Tone rule (Glenn): plague as rats, rags, soot, fog and mould; no exposed flesh, wounds or extra
eyes. The new beasts are therefore mangy and mould-spotted, with no ribs or sores.
"""
import json
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(__file__))
import gen_assets as g  # noqa: E402
from gen_assets import cube, build, ASSETS, write_json, hooded_face, swing  # noqa: E402
import vanilla_afflicted as va  # noqa: E402

HALF_PI = math.pi / 2
MOULD = (104, 118, 66, 255)
SOOT = (46, 40, 36, 255)


def anim(name, anims, folder='entity'):
    write_json(os.path.join(ASSETS, 'animations', folder, f'{name}.animation.json'),
               {'format_version': '1.8.0', 'geckolib_format_version': 2, 'animations': anims})


def out(name, folder='entity'):
    return (os.path.join(ASSETS, 'geo', folder, f'{name}.geo.json'),
            os.path.join(ASSETS, 'textures', folder, f'{name}.png'), f'geometry.{name.split("/")[-1]}')


def mangy(img, rects, rng, mould=4, soot=4, holes=0):
    """Mould spots and soot smears instead of wounds; optional bald patches (transparent fur layers only)."""
    for r in rects:
        va.patches(img, r, rng, mould, color=MOULD, size=1)
        va.patches(img, r, rng, soot, color=SOOT, size=2)
        if holes:
            va.patches(img, r, rng, holes, alpha_hole=True, size=2)


# ------------------------------------------------------------------------------------------------
# Afflicted beasts (vanilla geometry from FoxModel, GoatModel, LlamaModel, 1.21.1)
# ------------------------------------------------------------------------------------------------

def fox():
    rng = random.Random(21)
    base = 32
    leg_a = [(13, 24, 2, 0.5, -1, 2, 6, 2, 0.001)]
    leg_b = [(4, 24, 2, 0.5, -1, 2, 6, 2, 0.001)]
    parts = va.with_skull([
        va.part('head', (-1, 16.5, -3), [(1, 5, -3, -2, -5, 8, 6, 6)]),
        va.part('right_ear', (0, 0, 0), [(8, 1, -3, -4, -4, 2, 2, 1)], parent='head'),
        va.part('left_ear', (0, 0, 0), [(15, 1, 3, -4, -4, 2, 2, 1)], parent='head'),
        va.part('nose', (0, 0, 0), [(6, 18, -1, 2.01, -8, 4, 2, 3)], parent='head'),
        va.part('body', (0, 16, -6), [(24, 15, -3, 3.999, -3.5, 6, 11, 6)], rot=(HALF_PI, 0, 0)),
        va.part('right_hind_leg', (-5, 17.5, 7), leg_a),
        va.part('left_hind_leg', (-1, 17.5, 7), leg_b),
        va.part('right_front_leg', (-5, 17.5, 0), leg_a),
        va.part('left_front_leg', (-1, 17.5, 0), leg_b),
        # vanilla's tail hangs off the rotated body; placed here in model space
        va.part('tail', (-4, 17, 9), [(30, 0, 2, 0, -1, 4, 9, 5)], rot=(HALF_PI - 0.0524, 0, 0)),
    ])
    bones = va.convert(parts, {})
    bones.append(dict(va.sores_bone('body', [0, 8, -6], 90), cubes=[
        {'origin': [2.6, 6, -2], 'size': [1, 1, 1], 'uv': [0, base]}]))
    img = va.sicken(va.jar_png('entity/fox/fox'), rng, 0.8)
    body = va.faces(24, 15, 6, 11, 6)
    tail = va.faces(30, 0, 4, 9, 5)
    mangy(img, [body['east'], body['west'], body['up'], tail['east'], tail['west']], rng, mould=3, soot=3)
    va.glow_eyes(img, va.faces(1, 5, 8, 6, 6)['north'], upper=0.6)
    va.write('afflicted_fox', bones, va.extend(img, rng))


def goat():
    rng = random.Random(22)
    base = 64
    parts = va.with_skull([
        va.part('head', (1, 14, 0), [(2, 61, -6, -11, -10, 3, 2, 1), (2, 61, 2, -11, -10, 3, 2, 1, 0, True)]),
        va.part('left_horn', (0, 0, 0), [(12, 55, -0.01, -13, -10, 2, 4, 2)], parent='head'),       # snapped short
        va.part('right_horn', (0, 0, 0), [(12, 55, -2.99, -16, -10, 2, 7, 2)], parent='head'),
        va.part('nose', (0, -8, -8), [(34, 46, -3, -4, -8, 5, 7, 10)], rot=(0.9599, 0, 0), parent='head'),
        va.part('body', (0, 24, 0), [(1, 1, -4, -17, -7, 9, 11, 16), (0, 28, -5, -18, -8, 11, 14, 11)]),
        va.part('left_hind_leg', (1, 14, 4), [(36, 29, 0, 4, 0, 3, 6, 3)]),
        va.part('right_hind_leg', (-3, 14, 4), [(49, 29, 0, 4, 0, 3, 6, 3)]),
        va.part('left_front_leg', (1, 14, -6), [(49, 2, 0, 0, 0, 3, 10, 3)]),
        va.part('right_front_leg', (-3, 14, -6), [(35, 2, 0, 0, 0, 3, 10, 3)]),
    ])
    bones = va.convert(parts, {})
    bones.append(dict(va.sores_bone('body', [0, 0, 0], 0), cubes=[
        {'origin': [5.5, 12, -3], 'size': [1, 2, 2], 'uv': [0, base]}]))
    img = va.sicken(va.jar_png('entity/goat/goat'), rng, 0.8)
    fleece = va.faces(0, 28, 11, 14, 11)
    mangy(img, [fleece['east'], fleece['west'], fleece['north'], va.faces(1, 1, 9, 11, 16)['up']], rng, mould=5, soot=5)
    nose = va.faces(34, 46, 5, 7, 10)
    va.glow_eyes(img, nose['east'], upper=0.5, per_half=False)
    va.glow_eyes(img, nose['west'], upper=0.5, per_half=False)
    va.write('afflicted_goat', bones, va.extend(img, rng))


def llama():
    rng = random.Random(23)
    base = 64
    leg = [(29, 29, -2, 0, -2, 4, 14, 4)]
    parts = va.with_skull([
        va.part('head', (0, 7, -6), [(0, 0, -2, -14, -10, 4, 4, 9), (0, 14, -4, -16, -6, 8, 18, 6),
                                     (17, 0, -4, -19, -4, 3, 3, 2), (17, 0, 1, -19, -4, 3, 3, 2)]),
        va.part('body', (0, 5, 2), [(29, 0, -6, -10, -7, 12, 18, 10)], rot=(HALF_PI, 0, 0)),
        va.part('right_hind_leg', (-3.5, 10, 6), leg),
        va.part('left_hind_leg', (3.5, 10, 6), leg),
        va.part('right_front_leg', (-3.5, 10, -5), leg),
        va.part('left_front_leg', (3.5, 10, -5), leg),
    ])
    bones = va.convert(parts, {})
    bones.append(dict(va.sores_bone('body', [0, 19, 2], 90), cubes=[
        {'origin': [6, 14, -2], 'size': [1, 2, 2], 'uv': [0, base]},
        {'origin': [-7, 15, 4], 'size': [1, 2, 2], 'uv': [0, base]}]))
    img = va.sicken(va.jar_png('entity/llama/brown'), rng, 0.8)
    body = va.faces(29, 0, 12, 18, 10)
    neck = va.faces(0, 14, 8, 18, 6)
    mangy(img, [body['east'], body['west'], body['up'], neck['east'], neck['west']], rng, mould=6, soot=6)
    head = va.faces(0, 0, 4, 4, 9)
    va.glow_eyes(img, head['east'], upper=0.6, per_half=False)
    va.glow_eyes(img, head['west'], upper=0.6, per_half=False)
    va.write('afflicted_llama', bones, va.extend(img, rng))


def beast_animations():
    fox_a = va.quad(38, 0.6, extra_walk={'tail': {'rotation': [swing(6, 600), swing(10, 600), 0]}},
                    extra_idle={'tail': {'rotation': [0, swing(8, 90), 0]}})
    anim('afflicted_fox', fox_a)
    goat_a = va.quad(26, 1.0, head_drop=6)
    goat_a['misc.special'] = {'loop': False, 'animation_length': 1.0, 'bones': {
        'skull': {'rotation': {'0.0': [0, 0, 0], '0.2': [28, 0, 0], '0.8': [28, 0, 0], '1.0': [0, 0, 0]}},
        'right_front_leg': {'rotation': {'0.0': [0, 0, 0], '0.3': [-25, 0, 0], '0.45': [10, 0, 0], '0.6': [-25, 0, 0], '0.75': [10, 0, 0], '1.0': [0, 0, 0]}}}}
    anim('afflicted_goat', goat_a)
    llama_a = va.quad(22, 1.3)
    llama_a['misc.special'] = {'loop': False, 'animation_length': 0.8, 'bones': {
        'skull': {'rotation': {'0.0': [0, 0, 0], '0.5': [-22, 0, 0], '0.65': [14, 0, 0], '0.8': [0, 0, 0]}}}}
    anim('afflicted_llama', llama_a)


# ------------------------------------------------------------------------------------------------
# Heralds
# ------------------------------------------------------------------------------------------------

def planks(put, w, h):
    for y in range(h):
        for x in range(w):
            if x % 4 == 3:
                put(x, y, '#4a3420')
    for x in range(1, w, 4):
        put(x, 1, '#6e6e6e'); put(x, h - 2, '#6e6e6e')            # nail heads


def stitched(put, w, h):
    for x in range(0, w, 2):
        put(x, h // 2, '#3a2e22')


def heralds():
    g.HERALD_MATS.update({'#151214': 'cloth', '#4a1e1a': 'cloth', '#6a5a48': 'cloth', '#8aa050': 'glow', '#5a4a3a': 'cloth',
                          '#2e3024': 'cloth', '#3a3a2a': 'cloth', '#1e1c1e': 'cloth', '#7a5432': 'wood'})
    g.herald('herald_captain', '#3a2e28', '#3a2e28', [
        cube('torso', [-4.5, 6, -3], [9, 17, 1], '#4a1e1a'),                                       # tabard
        cube('skull', [-5.5, 31, -5.5], [11, 1, 11], '#5a5a62'),                                   # kettle hat brim
        cube('skull', [-4.5, 32, -4.5], [9, 3, 9], '#5a5a62'),
        cube('left_arm', [5.5, -2, -0.5], [1, 38, 1], 'cane', rim=False),                          # the standard's pole
        cube('left_arm', [6.5, 23, -0.5], [7, 10, 1], '#151214', noise=8),                          # black banner, ragged
        cube('left_arm', [6.5, 21, -0.5], [3, 2, 1], '#151214', noise=8),
        cube('left_arm', [5, 36, -1], [2, 1, 2], 'brass'),
    ], sleeves='#6e6e6e', seed=601)
    g.herald('penitent', '#7a6a4a', '#5a4a3a', [
        cube('skull', [-3, 32, -3], [6, 3, 6], '#5a4a3a'),                                          # pointed hood
        cube('skull', [-1.5, 35, -1.5], [3, 2, 3], '#5a4a3a'),
        cube('torso', [-6, 4, -6], [12, 19, 2], '#7a5432', decor={'north': planks}),               # the board of penance
        cube('torso', [-1, 23, -5.5], [2, 2, 1], '#6e6e6e', rim=False),
    ], seed=602)
    g.herald('plague_alchemist', '#3a3a2a', '#2e3024', [
        cube('torso', [-4, 5, -2.6], [8, 17, 1], '#5a3d22'),                                        # apron
        cube('torso', [-5, 10, -3], [2, 3, 2], '#8aa050'), cube('torso', [-5, 13, -2.5], [1, 1, 1], '#5a3d22', rim=False),
        cube('torso', [3, 10, -3], [2, 3, 2], '#8aa050'), cube('torso', [3.5, 13, -2.5], [1, 1, 1], '#5a3d22', rim=False),
        cube('right_arm', [-7.5, 6, -1], [2, 4, 2], '#8aa050'),                                     # flask in hand
        cube('right_arm', [-7, 10, -0.5], [1, 1, 1], '#5a3d22', rim=False),
    ], face=hooded_face('#2e3024', eye='#8aa050'), seed=603)
    g.herald('body_snatcher', '#1e1c1e', '#1e1c1e', [
        cube('torso', [-4, 9, 2], [8, 12, 5], '#6a5a48', noise=9, decor={'all': stitched}),         # the sack
        cube('right_arm', [-6.5, 2, -0.5], [1, 26, 1], 'cane', rim=False),                          # hooked pole, held upright
        cube('right_arm', [-6.5, 28, -2.5], [1, 1, 3], '#6e6e6e', rim=False),
        cube('right_arm', [-6.5, 26, -3.5], [1, 2, 1], '#6e6e6e', rim=False),
    ], face=hooded_face('#1e1c1e', eye='#8a7a6a'), legs='#1e1c1e', belt='#2a2522', seed=604)

    human = json.load(open(os.path.join(ASSETS, 'animations', 'entity', 'ratcatcher.animation.json')))['animations']
    for n in ('herald_captain', 'penitent', 'body_snatcher'):
        anim(n, human)
    alch = json.loads(json.dumps(human))
    alch['misc.special'] = {'loop': False, 'animation_length': 1.0, 'bones': {
        'right_arm': {'rotation': {'0.0': [0, 0, 0], '0.2': [-160, 0, 10], '0.85': [-160, 0, 10], '0.95': [-40, 0, 0], '1.0': [0, 0, 0]}}}}
    anim('plague_alchemist', alch)


# ------------------------------------------------------------------------------------------------
# Vermin
# ------------------------------------------------------------------------------------------------

def vermin():
    def kite_face(put, w, h):
        for y in range(h):
            for x in range(w):
                put(x, y, '#3a2e28')
        put(0, 1, '#d4d94a'); put(w - 1, 1, '#d4d94a')
    mats = {'#3a2e28': 'fur', '#2a221e': 'fur', '#b8a888': 'fur', '#c9bfa5': 'bone', '#4a3e34': 'leather'}
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 6, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 9, -5]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 9, -5]},
             {'name': 'wing_left', 'parent': 'body', 'pivot': [3, 10, -1]},
             {'name': 'wing_left_tip', 'parent': 'wing_left', 'pivot': [10, 10, -1]},
             {'name': 'wing_right', 'parent': 'body', 'pivot': [-3, 10, -1]},
             {'name': 'wing_right_tip', 'parent': 'wing_right', 'pivot': [-10, 10, -1]},
             {'name': 'tail', 'parent': 'body', 'pivot': [0, 8, 5]},
             {'name': 'leg_left', 'parent': 'root', 'pivot': [1.5, 5, 0]},
             {'name': 'leg_right', 'parent': 'root', 'pivot': [-1.5, 5, 0]}]
    cubes = [cube('body', [-3, 5, -5], [6, 5, 10], '#3a2e28'),
             cube('body', [-3.5, 8, -6], [7, 3, 3], '#b8a888', noise=8),                               # pale ruff
             cube('skull', [-2, 8, -9], [4, 4, 4], '#3a2e28', decor={'north': kite_face}),
             cube('skull', [-1, 8, -11], [2, 2, 2], '#c9bfa5'),                                         # hooked beak
             cube('skull', [-0.5, 7, -12], [1, 2, 1], '#c9bfa5', rim=False),
             cube('wing_left', [3, 9, -4], [7, 1, 7], '#2a221e'),
             cube('wing_left_tip', [10, 9, -3], [7, 1, 6], '#2a221e', noise=9),
             cube('wing_right', [-10, 9, -4], [7, 1, 7], '#2a221e'),
             cube('wing_right_tip', [-17, 9, -3], [7, 1, 6], '#2a221e', noise=9),
             cube('tail', [-2.5, 7, 5], [5, 1, 5], '#2a221e'),
             cube('leg_left', [1, 0, -0.5], [1, 5, 1], '#4a3e34', rim=False),
             cube('leg_right', [-2, 0, -0.5], [1, 5, 1], '#4a3e34', rim=False)]
    geo, tex, ident = out('carrion_kite')
    build('carrion_kite', bones, cubes, 81, geo, tex, ident, bounds=(3, 1.5, 0.5), mats=mats)
    anim('carrion_kite', {
        'move.fly': {'loop': True, 'animation_length': 1.0, 'bones': {
            'wing_left': {'rotation': [0, 0, f'-8 + {swing(22, 360)}']},
            'wing_left_tip': {'rotation': [0, 0, swing(12, 360, -40)]},
            'wing_right': {'rotation': [0, 0, f'8 - {swing(22, 360)}']},
            'wing_right_tip': {'rotation': [0, 0, f'-1 * {swing(12, 360, -40)}']},
            'leg_left': {'rotation': [70, 0, 0]}, 'leg_right': {'rotation': [70, 0, 0]},
            'body': {'position': [0, swing(0.6, 360), 0]}}},
        'misc.special': {'loop': False, 'animation_length': 1.0, 'bones': {
            'skull': {'rotation': {'0.0': [0, 0, 0], '0.2': [-35, 0, 0], '0.8': [-35, 0, 0], '1.0': [0, 0, 0]}},
            'wing_left': {'rotation': {'0.0': [0, 0, 0], '0.2': [0, 0, 30], '0.8': [0, 0, 30], '1.0': [0, 0, 0]}},
            'wing_right': {'rotation': {'0.0': [0, 0, 0], '0.2': [0, 0, -30], '0.8': [0, 0, -30], '1.0': [0, 0, 0]}}}}})

    def carp_face(put, w, h):
        put(0, 1, '#d4d94a'); put(w - 1, 1, '#d4d94a')
    mats = {'#6a6a4a': 'leather', '#9a9a6a': 'leather', '#4a4a32': 'fur'}
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 3, 0]},
             {'name': 'tail', 'parent': 'body', 'pivot': [0, 3, 5]},
             {'name': 'fin_left', 'parent': 'body', 'pivot': [2.5, 2, -1]},
             {'name': 'fin_right', 'parent': 'body', 'pivot': [-2.5, 2, -1]}]
    cubes = [cube('body', [-2.5, 0.5, -5], [5, 6, 10], '#6a6a4a', decor={'north': carp_face, 'all': g.patches('#7a8a48', 81, 5)}),
             cube('body', [-2, 0, -4], [4, 1, 8], '#9a9a6a'),                                          # swollen pale belly
             cube('body', [-1.5, 1, -6.5], [3, 3, 2], '#6a6a4a'),                                      # blunt head
             cube('body', [-0.5, 6.5, -2], [1, 2, 5], '#4a4a32', rim=False),                           # dorsal fin
             cube('tail', [-0.5, 1, 5], [1, 4, 4], '#4a4a32', rim=False),
             cube('fin_left', [2.5, 1, -2], [2, 1, 2], '#4a4a32', rim=False),
             cube('fin_right', [-4.5, 1, -2], [2, 1, 2], '#4a4a32', rim=False)]
    geo, tex, ident = out('bloated_carp')
    build('bloated_carp', bones, cubes, 82, geo, tex, ident, bounds=(1.5, 1, 0.25), mats=mats)
    anim('bloated_carp', {
        'move.swim': {'loop': True, 'animation_length': 1.0, 'bones': {
            'body': {'rotation': [0, swing(6, 360), 0]},
            'tail': {'rotation': [0, swing(25, 360, 60), 0]},
            'fin_left': {'rotation': [0, 0, swing(20, 720)]},
            'fin_right': {'rotation': [0, 0, f'-1 * {swing(20, 720)}']}}}})


# ------------------------------------------------------------------------------------------------
# The Death-Knell: a ragged bell-post
# ------------------------------------------------------------------------------------------------

def death_knell():
    mats = {'cane': 'wood', '#3e2c1e': 'wood', '#5a4a2a': 'metal', '#3a3028': 'cloth', '#2a2420': 'cloth', '#4a4238': 'stone', '#6e6e6e': 'metal'}
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'post', 'parent': 'root', 'pivot': [0, 0, 0]},
             {'name': 'bell', 'parent': 'post', 'pivot': [4, 30, 0]},
             {'name': 'clapper', 'parent': 'bell', 'pivot': [4, 29, 0]},
             {'name': 'rag_left', 'parent': 'post', 'pivot': [-5, 31, 0]},
             {'name': 'rag_right', 'parent': 'post', 'pivot': [1, 25, 1]}]
    cubes = [cube('post', [-4, 0, -4], [8, 2, 8], '#4a4238'),                                     # a cairn of stones
             cube('post', [-3, 2, -3], [6, 1, 6], '#4a4238'),
             cube('post', [-1.5, 0, -1.5], [3, 33, 3], '#3e2c1e'),                                  # the post
             cube('post', [-6, 31, -1], [13, 2, 2], '#3e2c1e'),                                     # crossbeam
             cube('post', [-1, 26, -1], [5, 1, 1], '#3e2c1e', rim=False),                          # brace
             cube('post', [3.5, 29, -0.5], [1, 2, 1], '#6e6e6e', rim=False),                       # chain link
             cube('bell', [1.5, 23, -2.5], [5, 6, 5], '#5a4a2a'),                                   # the bell, tarnished
             cube('bell', [1, 22, -3], [6, 1, 6], '#5a4a2a'),
             cube('clapper', [3.5, 21, -0.5], [1, 3, 1], '#2a2420', rim=False),
             cube('rag_left', [-6, 22, -0.5], [3, 9, 1], '#3a3028', noise=10),                       # rags tied to the beam
             cube('rag_right', [-1.5, 17, 1.5], [3, 8, 1], '#2a2420', noise=10)]
    geo, tex, ident = out('death_knell')
    build('death_knell', bones, cubes, 91, geo, tex, ident, bounds=(2, 3, 1.25), mats=mats)
    anim('death_knell', {
        'animation.death_knell.idle': {'loop': True, 'animation_length': 4.0, 'bones': {
            'bell': {'rotation': [0, 0, swing(3, 90)]},
            'rag_left': {'rotation': [swing(5, 120), 0, swing(4, 90)]},
            'rag_right': {'rotation': [swing(6, 90, 60), 0, swing(3, 120)]}}},
        'animation.death_knell.toll': {'loop': False, 'animation_length': 1.6, 'bones': {
            'bell': {'rotation': {'0.0': [0, 0, 0], '0.25': [0, 0, 32], '0.6': [0, 0, -26], '0.95': [0, 0, 16], '1.3': [0, 0, -7], '1.6': [0, 0, 0]}},
            'clapper': {'rotation': {'0.0': [0, 0, 0], '0.3': [0, 0, -20], '0.65': [0, 0, 18], '1.0': [0, 0, 0]}}}},
    })


# ------------------------------------------------------------------------------------------------
# Armour: Hallowed plate (a beaked plague-knight harness) and Blightborn (grown mould and bark)
# ------------------------------------------------------------------------------------------------

ARMOR_BONES = ['armorHead', 'armorBody', 'armorRightArm', 'armorLeftArm', 'armorRightLeg', 'armorLeftLeg', 'armorRightBoot', 'armorLeftBoot']
ARMOR_PIVOTS = {'armorHead': [0, 24, 0], 'armorBody': [0, 24, 0], 'armorRightArm': [-5, 22, 0], 'armorLeftArm': [5, 22, 0],
                'armorRightLeg': [-1.9, 12, 0], 'armorLeftLeg': [1.9, 12, 0], 'armorRightBoot': [-1.9, 12, 0], 'armorLeftBoot': [1.9, 12, 0]}


def visor(put, w, h):
    for x in range(1, w - 1):
        put(x, h // 2, '#1a1816')                                   # eye slit
    put(w // 2, h - 1, '#c09a48')


def cross(put, w, h):
    cx, cy = w // 2, h // 3
    for y in range(max(0, cy - 2), min(h, cy + 4)):
        put(cx, y, '#c09a48')
    for x in range(max(0, cx - 2), min(w, cx + 3)):
        put(x, cy, '#c09a48')


def rivets(put, w, h):
    for x in range(0, w, 3):
        put(x, 0, '#d8c070')


def hallowed():
    mats = {'#9aa4aa': 'metal', '#7a848a': 'metal', '#c09a48': 'metal', '#e8e0c8': 'cloth', '#5a3d22': 'leather'}
    S, D, G, W, L = '#9aa4aa', '#7a848a', '#c09a48', '#e8e0c8', '#5a3d22'
    bones = [{'name': n, 'pivot': ARMOR_PIVOTS[n]} for n in ARMOR_BONES]
    cubes = [
        # Sallet: a rounded helm with a long tail, a visor slit and a steel beak
        cube('armorHead', [-4, 24, -4], [8, 8, 8], S, inflate=0.75, decor={'north': visor}),
        cube('armorHead', [-4.5, 25, 3.5], [9, 2, 2], D, inflate=0.6),
        cube('armorHead', [-1.5, 25.5, -8.5], [3, 3, 4], S),
        cube('armorHead', [-1, 25, -11], [2, 2, 3], D),
        cube('armorHead', [-0.5, 24.5, -12.5], [1, 1, 2], G, rim=False),
        cube('armorHead', [-0.5, 32.6, -3], [1, 1, 6], G, rim=False),                               # crest
        # Brigandine: steel over a white tabard with a gold cross
        cube('armorBody', [-4, 12, -2], [8, 12, 4], W, inflate=0.55, decor={'north': cross}),
        cube('armorBody', [-4, 17, -2], [8, 7, 4], S, inflate=0.85, decor={'north': rivets}),
        cube('armorBody', [-4, 11, -2], [8, 2, 4], L, inflate=0.75),
        cube('armorRightArm', [-8, 18, -2], [4, 6, 4], S, inflate=1.0),                              # pauldrons
        cube('armorLeftArm', [4, 18, -2], [4, 6, 4], S, inflate=1.0),
        cube('armorRightArm', [-8, 12, -2], [4, 6, 4], D, inflate=0.55),
        cube('armorLeftArm', [4, 12, -2], [4, 6, 4], D, inflate=0.55),
        # Cuisses and sabatons
        cube('armorRightLeg', [-3.9, 3, -2], [4, 9, 4], S, inflate=0.5),
        cube('armorLeftLeg', [-0.1, 3, -2], [4, 9, 4], S, inflate=0.5),
        cube('armorRightLeg', [-3.9, 6, -2], [4, 2, 4], D, inflate=0.75),                           # poleyns
        cube('armorLeftLeg', [-0.1, 6, -2], [4, 2, 4], D, inflate=0.75),
        cube('armorRightBoot', [-3.9, 0, -2], [4, 4, 4], D, inflate=0.75),
        cube('armorLeftBoot', [-0.1, 0, -2], [4, 4, 4], D, inflate=0.75),
    ]
    geo, tex, ident = out('armor/hallowed', 'item')
    build('hallowed', bones, cubes, 711, geo, tex, ident, bounds=(2, 2.5, 1), mats=mats)


def blightborn():
    mats = {'#4a3c2a': 'wood', '#3a2e22': 'wood', '#6a7a3e': 'fur', '#8aa050': 'glow', '#2a3020': 'fur'}
    B, B2, M, GL, DM = '#4a3c2a', '#3a2e22', '#6a7a3e', '#8aa050', '#2a3020'
    moss = g.patches('#5a6638', 711, 3)
    bones = [{'name': n, 'pivot': ARMOR_PIVOTS[n]} for n in ARMOR_BONES]
    cubes = [
        # Cowl: a hood of bark and moss with two pale-green glints in its shadow
        cube('armorHead', [-4, 24, -4], [8, 8, 8], B, inflate=0.75, decor={'north': hooded_face(B, eye=GL), 'all': moss}),
        cube('armorHead', [-4.5, 30, -5.5], [9, 3, 2], M, inflate=0.2),                             # mossy brow
        cube('armorHead', [-3, 32.5, -2], [2, 2, 2], DM, rim=False),                                 # fungal knobs
        cube('armorHead', [1.5, 32.5, 0], [2, 1, 2], DM, rim=False),
        # Husk: bark plates over moss, shelf fungus on the shoulders
        cube('armorBody', [-4, 12, -2], [8, 12, 4], M, inflate=0.55, decor={'all': moss}),
        cube('armorBody', [-4, 15, -2], [8, 8, 4], B, inflate=0.85, decor={'all': moss}),
        cube('armorBody', [-4, 11, -2], [8, 2, 4], B2, inflate=0.7),
        cube('armorRightArm', [-9, 21, -2.5], [5, 1, 5], DM, inflate=0.3),                          # shelf fungus
        cube('armorLeftArm', [4, 21, -2.5], [5, 1, 5], DM, inflate=0.3),
        cube('armorRightArm', [-8, 12, -2], [4, 10, 4], B, inflate=0.55, decor={'all': moss}),
        cube('armorLeftArm', [4, 12, -2], [4, 10, 4], B, inflate=0.55, decor={'all': moss}),
        cube('armorRightLeg', [-3.9, 3, -2], [4, 9, 4], B2, inflate=0.5, decor={'all': moss}),
        cube('armorLeftLeg', [-0.1, 3, -2], [4, 9, 4], B2, inflate=0.5, decor={'all': moss}),
        cube('armorRightBoot', [-3.9, 0, -2], [4, 4, 4], B, inflate=0.75),
        cube('armorLeftBoot', [-0.1, 0, -2], [4, 4, 4], B, inflate=0.75),
        cube('armorRightBoot', [-3.9, 0, -3.5], [4, 1, 2], M, inflate=0.3, rim=False),              # root-toes
        cube('armorLeftBoot', [-0.1, 0, -3.5], [4, 1, 2], M, inflate=0.3, rim=False),
    ]
    geo, tex, ident = out('armor/blightborn', 'item')
    build('blightborn', bones, cubes, 712, geo, tex, ident, bounds=(2, 2.5, 1), mats=mats)


def build_all():
    fox()
    goat()
    llama()
    beast_animations()
    heralds()
    vermin()
    death_knell()
    hallowed()
    blightborn()


if __name__ == '__main__':
    build_all()
