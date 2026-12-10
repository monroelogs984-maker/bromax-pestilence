#!/usr/bin/env python3
"""Models, textures and animations for the Scourges: the eight huge elites Pestilent Forms ascend into.

    python3 tools/scourge_assets.py            # all
    python3 tools/scourge_assets.py stiltshade  # one or more by name

Tone rule (Glenn): plague as rats, rags, soot, fog and mould; no exposed flesh, wounds or extra eyes.
Scourges are drawn at their real size (renderer scale 1): 16 px = 1 block. Silhouette references:
SRP's long-armed brutes, stilt-legged striders and low crawlers, rebuilt from Pestilence's own parts.
Every special attack has an 'action.<name>' animation that holds its last frame; its timing matches
the action length in the entity class (20 ticks = 1 s).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import gen_assets as g  # noqa: E402
from gen_assets import cube, swing, build, ASSETS, write_json, hooded_face, censer_holes  # noqa: E402
from forms_assets import cracks, eyes, both, specks  # noqa: E402


def out(name):
    return (os.path.join(ASSETS, 'geo', 'entity', f'{name}.geo.json'),
            os.path.join(ASSETS, 'textures', 'entity', f'{name}.png'), f'geometry.{name}')


def anim(name, anims):
    write_json(os.path.join(ASSETS, 'animations', 'entity', f'{name}.animation.json'),
               {'format_version': '1.8.0', 'geckolib_format_version': 2, 'animations': anims})


def kf(*frames):
    """Keyframes from (time, [x, y, z]) pairs."""
    return {f'{t:g}': list(v) for t, v in frames}


def hold(length, bones):
    return {'loop': 'hold_on_last_frame', 'animation_length': length, 'bones': bones}


# ---------------------------------------------------------------------------------------------
# 1. Stiltshade (Choking Shade line): 5 blocks tall on stilt legs, arms to the ground
# ---------------------------------------------------------------------------------------------

def stiltshade():
    robe, rag, rag2, fog, fog2, eye, wrap = '#3a4030', '#2c3024', '#23261c', '#6b7340@150', '#8a9258@100', '#e8f080', '#4a4a3a'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'left_leg', 'parent': 'root', 'pivot': [4, 42, 0]},
             {'name': 'right_leg', 'parent': 'root', 'pivot': [-4, 42, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 42, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 66, -3]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 66, -3]},
             {'name': 'left_arm', 'parent': 'body', 'pivot': [12, 62, -1]},
             {'name': 'left_hand', 'parent': 'left_arm', 'pivot': [13, 22, -1]},
             {'name': 'right_arm', 'parent': 'body', 'pivot': [-12, 62, -1]},
             {'name': 'right_hand', 'parent': 'right_arm', 'pivot': [-13, 22, -1]},
             {'name': 'tatters', 'parent': 'body', 'pivot': [0, 42, 0]}]
    cubes = []
    for side, x in (('left', 1), ('right', -4)):
        leg = f'{side}_leg'
        cubes += [
            cube(leg, [x, 3, -1.5], [3, 40, 3], rag2, mat='cloth'),                 # the stilt itself, bound in rags
            cube(leg, [x - 0.5, 30, -2], [4, 4, 4], wrap, mat='cloth'),             # bindings
            cube(leg, [x - 0.5, 16, -2], [4, 3, 4], wrap, mat='cloth'),
            cube(leg, [x - 1, 0, -3], [5, 3, 6], rag, mat='cloth'),                 # a ragged foot
        ]
    cubes += [
        cube('body', [-6, 42, -4], [12, 20, 8], robe, mat='cloth'),
        cube('body', [-11, 58, -5], [22, 6, 10], rag, mat='cloth'),                 # broad, hunched shoulders
        cube('body', [-5, 62, -4], [10, 3, 7], rag2, mat='cloth'),
        cube('skull', [-4.5, 63, -10], [9, 10, 9], robe, decor={'north': hooded_face(robe, eye)}, mat='cloth'),
        cube('skull', [-3.5, 73, -8], [7, 3, 6], rag, mat='cloth'),                 # hood peak, stepped
        cube('skull', [-2, 76, -6], [4, 2, 3], rag2, mat='cloth'),
        # tatters hanging from the robe's hem
        cube('tatters', [-6, 34, -4.5], [2, 8, 1], rag, mat='cloth'), cube('tatters', [-2, 31, -4.5], [3, 11, 1], rag2, mat='cloth'),
        cube('tatters', [2.5, 35, -4.5], [2, 7, 1], rag, mat='cloth'), cube('tatters', [-5, 33, 3.5], [3, 9, 1], rag2, mat='cloth'),
        cube('tatters', [1, 30, 3.5], [3, 12, 1], rag, mat='cloth'),
        cube('tatters', [-6.5, 35, -3], [1, 7, 6], rag2, mat='cloth'),
        cube('tatters', [5.5, 33, -3], [1, 9, 6], rag2, mat='cloth'),
    ]
    for side, x in (('left', 11.5), ('right', -14.5)):
        arm, hand = f'{side}_arm', f'{side}_hand'
        cubes += [
            cube(arm, [x - 0.5, 50, -3.5], [4, 14, 5], rag, mat='cloth'),                # sleeve
            cube(arm, [x, 22, -2.5], [3, 28, 3], rag2, mat='cloth'),                    # long bound forearm
            cube(arm, [x - 0.5, 36, -3], [4, 3, 4], wrap, mat='cloth'),
            cube(hand, [x - 0.5, 16, -3], [4, 6, 4], wrap, mat='cloth'),
            cube(hand, [x - 0.5, 9, -3], [1, 7, 1], '#5a5444', mat='bone'),             # long, splinted fingers
            cube(hand, [x + 1, 8, -3], [1, 8, 1], '#5a5444', mat='bone'),
            cube(hand, [x + 2.5, 10, -3], [1, 6, 1], '#5a5444', mat='bone'),
        ]
    geo, tex, ident = out('stiltshade')
    build('stiltshade', bones, cubes, 801, geo, tex, ident, bounds=(3, 5.5, 2.5))
    walk = {'left_leg': {'rotation': [swing(16, 220), 0, 0]}, 'right_leg': {'rotation': [swing(16, 220, 180), 0, 0]},
            'left_arm': {'rotation': [swing(14, 220, 180), 0, -4]}, 'right_arm': {'rotation': [swing(14, 220), 0, 4]},
            'body': {'rotation': [8, 0, swing(2, 110)], 'position': [0, f'math.abs({swing(1.2, 220)})', 0]},
            'tatters': {'rotation': [swing(8, 220), 0, 0]}}
    idle = {'body': {'rotation': [6, 0, swing(2, 50)], 'position': [0, swing(0.6, 60), 0]},
            'skull': {'rotation': [swing(4, 40), swing(12, 25), 0]},
            'left_arm': {'rotation': [swing(4, 60), 0, -3]}, 'right_arm': {'rotation': [swing(4, 60, 180), 0, 3]},
            'tatters': {'rotation': [swing(5, 80), 0, swing(3, 50)]}}
    anim('stiltshade', {
        'misc.idle': {'loop': True, 'animation_length': 6.0, 'bones': idle},
        'move.walk': {'loop': True, 'animation_length': 1.63, 'bones': walk},
        'attack.bite': {'loop': False, 'animation_length': 0.6, 'bones': {
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.25, [-80, 0, 10]), (0.4, [10, 0, 0]), (0.6, [0, 0, 0]))}}},
        # 16 ticks; the blow lands at tick 11 (0.55 s)
        'action.sweep': hold(0.8, {
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.45, [-165, 0, -25]), (0.55, [-60, 40, 20]), (0.65, [10, 70, 30]), (0.8, [5, 60, 20]))},
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.45, [-165, 0, 25]), (0.55, [-60, 40, 30]), (0.65, [10, 70, 40]), (0.8, [5, 60, 30]))},
            'body': {'rotation': kf((0, [8, 0, 0]), (0.45, [-10, -15, 0]), (0.6, [20, 25, 0]), (0.8, [15, 20, 0]))}}),
    })


# ---------------------------------------------------------------------------------------------
# 2. Carrion Shroud (Choking Shade line): a vast tattered kite of rags and crows
# ---------------------------------------------------------------------------------------------

def carrion_shroud():
    rag, rag2, feather, beak, eye, talon = '#2a2420', '#1e1a17', '#14121a', '#c8b898', '#e8f080', '#3a3634'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 12, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 15, -9]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 15, -9]},
             {'name': 'left_wing', 'parent': 'body', 'pivot': [5, 16, -2]},
             {'name': 'left_tip', 'parent': 'left_wing', 'pivot': [22, 16, -2]},
             {'name': 'right_wing', 'parent': 'body', 'pivot': [-5, 16, -2]},
             {'name': 'right_tip', 'parent': 'right_wing', 'pivot': [-22, 16, -2]},
             {'name': 'tail', 'parent': 'body', 'pivot': [0, 13, 9]},
             {'name': 'talons', 'parent': 'body', 'pivot': [0, 8, 0]}]
    feathers = g.patches(feather, 31, 10)
    cubes = [
        cube('body', [-5, 8, -9], [10, 9, 18], rag, decor={'all': feathers}, mat='cloth'),
        cube('body', [-4, 17, -7], [8, 2, 13], rag2, mat='cloth'),
        cube('skull', [-3.5, 11, -16], [7, 7, 7], rag2, decor={'north': hooded_face(rag2, eye)}, mat='cloth'),
        cube('skull', [-1.5, 11, -21], [3, 3, 5], beak, mat='bone'),               # a crow's beak, long and pale
        cube('skull', [-1, 10, -23], [2, 2, 2], beak, mat='bone'),
        cube('skull', [-3, 18, -14], [6, 2, 5], rag, mat='cloth'),                  # hood peak
    ]
    for side, s in (('left', 1), ('right', -1)):
        w, t = f'{side}_wing', f'{side}_tip'
        x0 = 5 if s > 0 else -22
        cubes += [
            cube(w, [x0, 15, -8], [17, 2, 14], rag, decor={'all': feathers}, mat='cloth'),
            cube(w, [x0 + (2 if s > 0 else 0), 14, 6], [15, 1, 5], rag2, mat='cloth'),     # trailing rags
            cube(w, [x0 + (0 if s > 0 else 12), 12, 9], [3, 1, 5], rag2, mat='cloth'),
            cube(w, [x0 + (8 if s > 0 else 6), 11, 8], [2, 1, 7], rag, mat='cloth'),
            cube(w, [x0, 16.5, -8.5], [17, 1, 2], '#5a4c40', mat='cloth'),                   # the leading edge, sun-bleached
        ]
        x1 = 22 if s > 0 else -36
        cubes += [
            cube(t, [x1, 15.5, -7], [14, 1, 11], rag2, decor={'all': feathers}, mat='cloth'),
            cube(t, [x1 + (3 if s > 0 else 0), 15, 4], [11, 1, 4], feather, mat='fur'),       # crow feathers at the tip
            cube(t, [x1 + (10 if s > 0 else 0), 15, -9], [4, 1, 3], feather, mat='fur'),
            cube(t, [x1 + (6 if s > 0 else 4), 14, 7], [3, 1, 5], rag, mat='cloth'),
            cube(t, [x1, 16, -7.5], [14, 1, 2], '#5a4c40', mat='cloth'),
        ]
    cubes += [
        cube('tail', [-4, 11, 9], [8, 1, 9], rag2, mat='cloth'),
        cube('tail', [-5, 10, 15], [3, 1, 6], feather, mat='fur'), cube('tail', [2, 10, 15], [3, 1, 6], feather, mat='fur'),
        cube('talons', [-4, 4, -3], [2, 5, 2], talon, mat='stone'), cube('talons', [2, 4, -3], [2, 5, 2], talon, mat='stone'),
        cube('talons', [-5, 2, -5], [4, 2, 4], talon, mat='stone'), cube('talons', [1, 2, -5], [4, 2, 4], talon, mat='stone'),
    ]
    geo, tex, ident = out('carrion_shroud')
    build('carrion_shroud', bones, cubes, 802, geo, tex, ident, bounds=(5, 2.5, 0.6), mats={beak: 'bone'})
    flap = {'left_wing': {'rotation': [0, 0, swing(28, 300)]}, 'right_wing': {'rotation': [0, 0, swing(-28, 300)]},
            'left_tip': {'rotation': [0, 0, swing(18, 300, -40)]}, 'right_tip': {'rotation': [0, 0, swing(-18, 300, -40)]},
            'body': {'position': [0, swing(1.2, 300, 180), 0]},
            'tail': {'rotation': [swing(6, 150), 0, 0]}, 'talons': {'rotation': [20, 0, 0]}}
    glide = {'left_wing': {'rotation': [0, 0, swing(8, 90)]}, 'right_wing': {'rotation': [0, 0, swing(-8, 90)]},
             'left_tip': {'rotation': [0, 0, swing(6, 90, -30)]}, 'right_tip': {'rotation': [0, 0, swing(-6, 90, -30)]},
             'skull': {'rotation': [swing(5, 60), swing(14, 30), 0]}, 'tail': {'rotation': [swing(4, 70), 0, 0]},
             'talons': {'rotation': [25, 0, 0]}}
    anim('carrion_shroud', {
        'misc.idle': {'loop': True, 'animation_length': 4.0, 'bones': glide},
        'move.walk': {'loop': True, 'animation_length': 1.2, 'bones': flap},
        'attack.bite': {'loop': False, 'animation_length': 0.5, 'bones': {
            'talons': {'rotation': kf((0, [20, 0, 0]), (0.2, [-60, 0, 0]), (0.5, [20, 0, 0]))}}},
        # 22 ticks: wings flung up and the head thrown back, then a dive
        'action.shriek': hold(1.1, {
            'left_wing': {'rotation': kf((0, [0, 0, 0]), (0.3, [0, 0, 55]), (1.1, [0, 0, 60]))},
            'right_wing': {'rotation': kf((0, [0, 0, 0]), (0.3, [0, 0, -55]), (1.1, [0, 0, -60]))},
            'left_tip': {'rotation': kf((0, [0, 0, 0]), (0.3, [0, 0, 20]), (1.1, [0, 0, 25]))},
            'right_tip': {'rotation': kf((0, [0, 0, 0]), (0.3, [0, 0, -20]), (1.1, [0, 0, -25]))},
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.3, [-35, 0, 0]), (0.9, [-35, 0, 0]), (1.1, [15, 0, 0]))},
            'talons': {'rotation': kf((0, [25, 0, 0]), (1.1, [-40, 0, 0]))}}),
        'action.carry': {'loop': True, 'animation_length': 0.5, 'bones': {
            'left_wing': {'rotation': [0, 0, swing(35, 720)]}, 'right_wing': {'rotation': [0, 0, swing(-35, 720)]},
            'left_tip': {'rotation': [0, 0, swing(20, 720, -40)]}, 'right_tip': {'rotation': [0, 0, swing(-20, 720, -40)]},
            'talons': {'rotation': [-50, 0, 0]}}},
    })


# ---------------------------------------------------------------------------------------------
# 3. Cinderhound (Blackened line): a horse-sized hound of soot with embers in the cracks
# ---------------------------------------------------------------------------------------------

def cinderhound():
    soot, soot2, ash, ember, eye = '#1d181a', '#2a2326', '#4a4244', '#6a2612', '#d86a28'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 16, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 24, -13]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 24, -13]},
             {'name': 'jaw', 'parent': 'skull', 'pivot': [0, 20, -16]},
             {'name': 'left_front_leg', 'parent': 'root', 'pivot': [5, 17, -9]},
             {'name': 'right_front_leg', 'parent': 'root', 'pivot': [-5, 17, -9]},
             {'name': 'left_hind_leg', 'parent': 'root', 'pivot': [5, 16, 10]},
             {'name': 'right_hind_leg', 'parent': 'root', 'pivot': [-5, 16, 10]},
             {'name': 'tail', 'parent': 'body', 'pivot': [0, 22, 13]},
             {'name': 'mane', 'parent': 'body', 'pivot': [0, 26, -4]}]
    cr = lambda s: {'all': cracks(ember, s)}
    cubes = [
        cube('body', [-6, 15, -12], [12, 12, 12], soot, decor=cr(41), mat='stone'),     # deep chest
        cube('body', [-5, 16, 0], [10, 9, 13], soot2, decor=cr(42), mat='stone'),       # lean loins
        cube('mane', [-4, 27, -11], [8, 3, 9], ash, mat='fur'),                         # smouldering ruff, stepped
        cube('mane', [-3, 30, -10], [6, 2, 6], ash, mat='fur'),
        cube('mane', [-2, 25, 0], [4, 2, 8], ash, mat='fur'),
        cube('skull', [-4.5, 20, -22], [9, 8, 10], soot, decor={'north': both(cracks(ember, 43), eyes(eye, 2, 1))}, mat='stone'),
        cube('skull', [-3, 19, -27], [6, 5, 5], soot2, decor=cr(44), mat='stone'),     # muzzle
        cube('skull', [-4, 28, -18], [2, 3, 2], soot2, mat='stone'), cube('skull', [2, 28, -18], [2, 3, 2], soot2, mat='stone'),
        cube('jaw', [-2.5, 17, -26], [5, 2, 5], soot2, decor={'up': specks(ember, 45, 3)}, mat='stone'),
        cube('tail', [-1.5, 19, 13], [3, 3, 7], soot2, decor=cr(46), mat='stone'),
        cube('tail', [-1, 18, 20], [2, 2, 6], ash, mat='fur'),
    ]
    for name, x, z in (('left_front_leg', 3, -11), ('right_front_leg', -7, -11), ('left_hind_leg', 3, 8), ('right_hind_leg', -7, 8)):
        cubes += [cube(name, [x, 3, z], [4, 14, 4], soot2, decor=cr(len(name) + z), mat='stone'),
                  cube(name, [x - 0.5, 0, z - 1.5], [5, 3, 5], soot, mat='stone'),
                  cube(name, [x, 0, z - 2.5], [1, 1, 1], ash, mat='bone'), cube(name, [x + 3, 0, z - 2.5], [1, 1, 1], ash, mat='bone')]
    geo, tex, ident = out('cinderhound')
    build('cinderhound', bones, cubes, 803, geo, tex, ident, bounds=(3, 2.4, 1), mats={ember: 'glow', eye: 'glow'})
    gallop = {'left_front_leg': {'rotation': [swing(40, 600), 0, 0]}, 'right_front_leg': {'rotation': [swing(40, 600, 60), 0, 0]},
              'left_hind_leg': {'rotation': [swing(40, 600, 180), 0, 0]}, 'right_hind_leg': {'rotation': [swing(40, 600, 240), 0, 0]},
              'body': {'rotation': [swing(5, 600, 90), 0, 0], 'position': [0, f'math.abs({swing(1.2, 600)})', 0]},
              'skull': {'rotation': [swing(6, 600, 180), 0, 0]}, 'tail': {'rotation': [20 , swing(10, 300), 0]},
              'mane': {'rotation': [swing(6, 600), 0, 0]}}
    idle = {'body': {'scale': [1, f'1 + {swing(0.02, 120)}', 1]}, 'skull': {'rotation': [swing(3, 60), swing(10, 35), 0]},
            'jaw': {'rotation': [f'4 + {swing(4, 120)}', 0, 0]}, 'tail': {'rotation': [10, swing(14, 90), 0]},
            'mane': {'rotation': [swing(4, 140), 0, swing(3, 110)]}}
    anim('cinderhound', {
        'misc.idle': {'loop': True, 'animation_length': 3.0, 'bones': idle},
        'move.walk': {'loop': True, 'animation_length': 0.6, 'bones': gallop},
        'attack.bite': {'loop': False, 'animation_length': 0.4, 'bones': {
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.15, [-20, 0, 0]), (0.25, [15, 0, 0]), (0.4, [0, 0, 0]))},
            'jaw': {'rotation': kf((0, [0, 0, 0]), (0.15, [35, 0, 0]), (0.25, [0, 0, 0]))}}},
        # 14 ticks low and coiled, then the leap
        'action.crouch': hold(0.7, {
            'body': {'position': kf((0, [0, 0, 0]), (0.3, [0, -4, 2]), (0.7, [0, -4.5, 2]))},
            'left_front_leg': {'rotation': kf((0, [0, 0, 0]), (0.3, [-25, 0, 0]), (0.7, [-25, 0, 0]))},
            'right_front_leg': {'rotation': kf((0, [0, 0, 0]), (0.3, [-25, 0, 0]), (0.7, [-25, 0, 0]))},
            'left_hind_leg': {'rotation': kf((0, [0, 0, 0]), (0.3, [30, 0, 0]), (0.7, [30, 0, 0]))},
            'right_hind_leg': {'rotation': kf((0, [0, 0, 0]), (0.3, [30, 0, 0]), (0.7, [30, 0, 0]))},
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.3, [15, 0, 0]))},
            'jaw': {'rotation': kf((0, [0, 0, 0]), (0.3, [25, 0, 0]))},
            'mane': {'scale': kf((0, [1, 1, 1]), (0.7, [1.15, 1.4, 1.1]))}}),
    })


# ---------------------------------------------------------------------------------------------
# 4. Ash Sower (Blackened line): tall hunched figure swinging a great censer of burning soot
# ---------------------------------------------------------------------------------------------

def ash_sower():
    robe, rag, soot, chain, iron, ember, eye = '#2a2326', '#1d181a', '#3a3234', '#5a5a5a', '#4a4440', '#b84a1a', '#d86a28'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 24, 0]},
             {'name': 'skirt', 'parent': 'root', 'pivot': [0, 24, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 44, -4]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 44, -4]},
             {'name': 'left_arm', 'parent': 'body', 'pivot': [8, 42, 0]},
             {'name': 'right_arm', 'parent': 'body', 'pivot': [-8, 42, 0]},
             {'name': 'chain', 'parent': 'right_arm', 'pivot': [-9.5, 20, -1]},
             {'name': 'censer', 'parent': 'chain', 'pivot': [-9.5, 11, -1]}]
    cubes = [
        cube('skirt', [-6.5, 0, -4.5], [13, 24, 9], robe, decor={'all': cracks(ember, 51)}, mat='cloth'),
        cube('skirt', [-6, 0, -5.5], [2, 10, 1], rag, mat='cloth'), cube('skirt', [-1, 0, -5.5], [3, 7, 1], rag, mat='cloth'),
        cube('skirt', [3, 0, -5.5], [2, 12, 1], rag, mat='cloth'), cube('skirt', [-4, 0, 4.5], [3, 9, 1], rag, mat='cloth'),
        cube('body', [-6, 24, -4], [12, 16, 8], robe, mat='cloth'),
        cube('body', [-8, 37, -5], [16, 6, 10], rag, mat='cloth'),                    # stooped shoulders
        cube('body', [-5, 42, 0], [10, 3, 6], soot, mat='cloth'),                     # the hump behind the hood
        cube('skull', [-4.5, 41, -11], [9, 10, 9], rag, decor={'north': hooded_face(rag, eye)}, mat='cloth'),
        cube('skull', [-3.5, 51, -9], [7, 2, 6], robe, mat='cloth'),
        cube('left_arm', [7, 20, -2.5], [4, 22, 5], rag, mat='cloth'),
        cube('left_arm', [7.5, 15, -2], [3, 5, 4], soot, decor={'all': cracks(ember, 52)}, mat='stone'),   # sooty hand
        cube('right_arm', [-11, 22, -2.5], [4, 20, 5], rag, mat='cloth'),
        cube('right_arm', [-10.5, 18, -2], [3, 4, 4], soot, mat='stone'),
        cube('chain', [-10, 11, -1.5], [1, 9, 1], chain, mat='metal'),
        cube('censer', [-14, 2, -5.5], [9, 9, 9], iron, decor={'north': censer_holes, 'south': censer_holes, 'east': censer_holes, 'west': censer_holes}, mat='metal'),
        cube('censer', [-12.5, 11, -4], [6, 2, 6], iron, mat='metal'),
        cube('censer', [-11, 0, -2.5], [3, 2, 3], ember, mat='glow'),
        cube('censer', [-13, 4, -4.5], [7, 5, 7], ember, inflate=-0.1, mat='glow'),   # the coals showing through
    ]
    geo, tex, ident = out('ash_sower')
    build('ash_sower', bones, cubes, 804, geo, tex, ident, bounds=(3, 4, 1.5), mats={ember: 'glow', eye: 'glow'})
    pend = {'chain': {'rotation': [swing(14, 90), 0, swing(8, 60)]}}
    walk = dict(pend, **{'skirt': {'rotation': [swing(4, 300), 0, 0]}, 'body': {'rotation': [14, 0, swing(3, 150)], 'position': [0, f'math.abs({swing(0.6, 300)})', 0]},
                         'left_arm': {'rotation': [swing(12, 300), 0, -4]}, 'right_arm': {'rotation': [f'-10 + {swing(8, 300, 180)}', 0, 4]}})
    idle = dict(pend, **{'body': {'rotation': [12, 0, swing(2, 50)]}, 'skull': {'rotation': [swing(3, 40), swing(10, 30), 0]},
                         'right_arm': {'rotation': [-10, 0, 4]}, 'left_arm': {'rotation': [swing(4, 60), 0, -3]}})
    anim('ash_sower', {
        'misc.idle': {'loop': True, 'animation_length': 4.0, 'bones': idle},
        'move.walk': {'loop': True, 'animation_length': 1.2, 'bones': walk},
        'attack.bite': {'loop': False, 'animation_length': 0.5, 'bones': {
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.2, [-110, 0, -10]), (0.35, [10, 0, 0]), (0.5, [0, 0, 0]))}}},
        # 18 ticks: censer swung back low, then over and out at tick 14 (0.7 s)
        'action.throw': hold(0.9, {
            'right_arm': {'rotation': kf((0, [-10, 0, 4]), (0.45, [45, 0, 10]), (0.7, [-175, 0, 0]), (0.9, [-120, 0, 0]))},
            'chain': {'rotation': kf((0, [0, 0, 0]), (0.45, [30, 0, 0]), (0.7, [-40, 0, 0]), (0.9, [0, 0, 0]))},
            'body': {'rotation': kf((0, [12, 0, 0]), (0.45, [0, 15, 0]), (0.7, [25, -15, 0]), (0.9, [18, -10, 0]))}}),
        # 12 ticks: a flat, round swing of the censer at tick 8 (0.4 s)
        'action.swing': hold(0.6, {
            'right_arm': {'rotation': kf((0, [-10, 0, 4]), (0.25, [-90, -60, 0]), (0.45, [-90, 120, 0]), (0.6, [-60, 140, 0]))},
            'chain': {'rotation': kf((0, [0, 0, 0]), (0.25, [0, 0, 40]), (0.45, [0, 0, -60]), (0.6, [0, 0, -30]))},
            'body': {'rotation': kf((0, [12, 0, 0]), (0.25, [10, 30, 0]), (0.45, [10, -50, 0]), (0.6, [12, -40, 0]))}}),
    })


# ---------------------------------------------------------------------------------------------
# 5. Mould Colossus (Mouldhusk line): a fungal husk six blocks tall, fists to the ground
# ---------------------------------------------------------------------------------------------

def mould_colossus():
    bark, bark2, moss, shelf, shelf2, eye, cap = '#5a4632', '#463627', '#5a7a3a', '#c8a870', '#a8805a', '#9ad040', '#7a8a4a'
    mossy = lambda s, n=8: {'all': g.patches(moss, s, n)}
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'left_leg', 'parent': 'root', 'pivot': [7, 20, 0]},
             {'name': 'right_leg', 'parent': 'root', 'pivot': [-7, 20, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 20, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 46, -10]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 46, -10]},
             {'name': 'left_arm', 'parent': 'body', 'pivot': [17, 56, -2]},
             {'name': 'left_fist', 'parent': 'left_arm', 'pivot': [20, 28, -2]},
             {'name': 'right_arm', 'parent': 'body', 'pivot': [-17, 56, -2]},
             {'name': 'right_fist', 'parent': 'right_arm', 'pivot': [-20, 28, -2]}]
    cubes = [
        cube('left_leg', [2, 0, -5], [10, 20, 10], bark2, decor=mossy(61, 4), mat='wood'),
        cube('right_leg', [-12, 0, -5], [10, 20, 10], bark2, decor=mossy(62, 4), mat='wood'),
        cube('left_leg', [1, 0, -7], [12, 4, 3], bark, mat='wood'), cube('right_leg', [-13, 0, -7], [12, 4, 3], bark, mat='wood'),
        cube('body', [-14, 20, -9], [28, 26, 18], bark, decor=mossy(63, 14), mat='wood'),     # the barrel of it
        cube('body', [-15, 44, -8], [30, 8, 17], moss, mat='fur'),                              # mossy hump, stepped
        cube('body', [-12, 52, -5], [24, 6, 13], moss, mat='fur'),
        cube('body', [-7, 58, -2], [14, 3, 8], moss, mat='fur'),
        cube('skull', [-6, 38, -20], [12, 11, 11], bark2, decor={'north': eyes(eye, 4, 2)}, mat='wood'),   # head slung low, forward
        cube('skull', [-5, 49, -17], [10, 3, 7], moss, mat='fur'),
        cube('skull', [-4, 36, -21], [8, 3, 2], bark, mat='wood'),
        # shelf fungus: broad brackets up its sides and back
        cube('body', [14, 32, -4], [5, 2, 9], shelf, mat='bone'), cube('body', [14, 26, 0], [3, 2, 6], shelf2, mat='bone'),
        cube('body', [-19, 36, -6], [5, 2, 9], shelf, mat='bone'), cube('body', [-17, 28, -1], [3, 2, 6], shelf2, mat='bone'),
        cube('body', [-8, 34, 9], [10, 2, 4], shelf, mat='bone'), cube('body', [3, 27, 9], [7, 2, 3], shelf2, mat='bone'),
        cube('body', [-9, 61, -1], [6, 3, 6], cap, decor={'up': specks(eye, 64, 3)}, mat='fur'),       # mushroom caps on top
        cube('body', [4, 59, 1], [5, 4, 5], cap, decor={'up': specks(eye, 65, 2)}, mat='fur'),
        cube('body', [-2, 62, 2], [3, 3, 3], shelf2, mat='bone'),
    ]
    for side, s in (('left', 1), ('right', -1)):
        arm, fist = f'{side}_arm', f'{side}_fist'
        x = 15 if s > 0 else -25
        cubes += [
            cube(arm, [x, 40, -7], [10, 18, 10], bark2, decor=mossy(66 + s, 5), mat='wood'),     # shoulder and upper arm
            cube(arm, [x + 1, 28, -6], [8, 12, 8], bark2, mat='wood'),
            cube(arm, [x - 1 if s > 0 else x + 1, 52, -6], [10, 4, 8], moss, mat='fur'),
            cube(fist, [x - 1 if s > 0 else x - 1, 6, -8], [12, 22, 12], bark, decor=mossy(68 + s, 6), mat='wood'),   # huge fist
            cube(fist, [x, 4, -9], [10, 3, 4], bark2, mat='wood'),
            cube(fist, [x + (11 if s > 0 else -3), 14, -4], [3, 2, 5], shelf, mat='bone'),
        ]
    geo, tex, ident = out('mould_colossus')
    build('mould_colossus', bones, cubes, 805, geo, tex, ident, bounds=(4.5, 4.6, 2), mats={eye: 'glow'})
    walk = {'left_leg': {'rotation': [swing(14, 180), 0, 0]}, 'right_leg': {'rotation': [swing(14, 180, 180), 0, 0]},
            'left_arm': {'rotation': [swing(12, 180, 180), 0, 0]}, 'right_arm': {'rotation': [swing(12, 180), 0, 0]},
            'body': {'rotation': [10, 0, swing(4, 90)], 'position': [0, f'math.abs({swing(1.0, 180)})', 0]}}
    idle = {'body': {'rotation': [8, 0, 0], 'scale': [f'1 + {swing(0.015, 50)}', f'1 + {swing(0.02, 50)}', f'1 + {swing(0.015, 50)}']},
            'skull': {'rotation': [swing(3, 35), swing(8, 22), 0]},
            'left_arm': {'rotation': [swing(3, 50), 0, 0]}, 'right_arm': {'rotation': [swing(3, 50, 180), 0, 0]}}
    raised = [-170, 0, 0]
    anim('mould_colossus', {
        'misc.idle': {'loop': True, 'animation_length': 7.2, 'bones': idle},
        'move.walk': {'loop': True, 'animation_length': 2.0, 'bones': walk},
        'attack.bite': {'loop': False, 'animation_length': 0.9, 'bones': {
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.45, [-130, 0, 10]), (0.6, [15, 0, 0]), (0.9, [0, 0, 0]))},
            'body': {'rotation': kf((0, [8, 0, 0]), (0.45, [-4, 0, 0]), (0.6, [16, 0, 0]), (0.9, [8, 0, 0]))}}},
        # 24 ticks: both fists up by 0.7 s, held, down at tick 20 (1.0 s)
        'action.slam': hold(1.2, {
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.7, raised), (0.9, raised), (1.0, [-20, 0, 0]), (1.2, [-15, 0, 0]))},
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.7, raised), (0.9, raised), (1.0, [-20, 0, 0]), (1.2, [-15, 0, 0]))},
            'body': {'rotation': kf((0, [8, 0, 0]), (0.7, [-12, 0, 0]), (0.9, [-14, 0, 0]), (1.0, [28, 0, 0]), (1.2, [26, 0, 0]))},
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.7, [-20, 0, 0]), (1.0, [10, 0, 0]))}}),
        # 26 ticks: reaches down (0.6 s), heaves it overhead (0.95 s), throws at tick 22 (1.1 s)
        'action.tear': hold(1.3, {
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.6, [-40, 0, 0]), (0.95, [-175, 0, -10]), (1.1, [-50, 0, 0]), (1.3, [-30, 0, 0]))},
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.6, [-40, 0, 0]), (0.95, [-170, 0, 10]), (1.1, [-50, 0, 0]), (1.3, [-30, 0, 0]))},
            'body': {'rotation': kf((0, [8, 0, 0]), (0.6, [35, 0, 0]), (0.95, [-15, 0, 0]), (1.1, [25, 0, 0]), (1.3, [18, 0, 0]))}}),
        # 44 ticks: pawing for 0.7 s, then head down and running
        'action.charge': hold(2.2, {
            'left_leg': {'rotation': kf((0, [0, 0, 0]), (0.2, [-25, 0, 0]), (0.35, [5, 0, 0]), (0.5, [-25, 0, 0]), (0.7, [0, 0, 0]),
                                       (0.85, [30, 0, 0]), (1.05, [-30, 0, 0]), (1.25, [30, 0, 0]), (1.45, [-30, 0, 0]), (1.65, [30, 0, 0]), (1.85, [-30, 0, 0]), (2.2, [0, 0, 0]))},
            'right_leg': {'rotation': kf((0, [0, 0, 0]), (0.7, [0, 0, 0]), (0.85, [-30, 0, 0]), (1.05, [30, 0, 0]), (1.25, [-30, 0, 0]),
                                        (1.45, [30, 0, 0]), (1.65, [-30, 0, 0]), (1.85, [30, 0, 0]), (2.2, [0, 0, 0]))},
            'body': {'rotation': kf((0, [8, 0, 0]), (0.7, [30, 0, 0]), (2.2, [30, 0, 0]))},
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.7, [-55, 0, -15]), (2.2, [-55, 0, -15]))},
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.7, [-55, 0, 15]), (2.2, [-55, 0, 15]))}}),
    })


# ---------------------------------------------------------------------------------------------
# 6. Rotbell (Mouldhusk line): a hulking figure carrying a great cracked bell on a yoke
# ---------------------------------------------------------------------------------------------

def rotbell():
    robe, rag, moss, bronze, verdi, wood, eye, crack = '#4a3c2c', '#33291f', '#5a7a3a', '#8a6a3a', '#5a8a6a', '#5a4632', '#9ad040', '#1a1612'

    def cracked(put, w, h):
        g.patches(verdi, 71 + w, 5)(put, w, h)
        x = w // 3
        for y in range(h):
            put(x, y, crack)
            if y % 3 == 2:
                x += 1

    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'left_leg', 'parent': 'root', 'pivot': [4, 16, 0]},
             {'name': 'right_leg', 'parent': 'root', 'pivot': [-4, 16, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 16, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 40, -7]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 40, -7]},
             {'name': 'left_arm', 'parent': 'body', 'pivot': [11, 40, -2]},
             {'name': 'right_arm', 'parent': 'body', 'pivot': [-11, 40, -2]},
             {'name': 'yoke', 'parent': 'body', 'pivot': [0, 46, 6]},
             {'name': 'bell', 'parent': 'yoke', 'pivot': [0, 52, 8]}]
    cubes = [
        cube('left_leg', [1, 0, -4], [7, 16, 8], rag, mat='cloth'), cube('right_leg', [-8, 0, -4], [7, 16, 8], rag, mat='cloth'),
        cube('left_leg', [0.5, 0, -5], [8, 3, 9], wood, mat='wood'), cube('right_leg', [-8.5, 0, -5], [8, 3, 9], wood, mat='wood'),
        cube('body', [-10, 16, -7], [20, 22, 13], robe, decor={'all': g.patches(moss, 72, 8)}, mat='cloth'),
        cube('body', [-12, 34, -8], [24, 7, 15], moss, mat='fur'),                     # mossy hunch
        cube('body', [-9, 10, -7.5], [3, 8, 1], rag, mat='cloth'), cube('body', [2, 9, -7.5], [4, 9, 1], rag, mat='cloth'),
        cube('skull', [-4.5, 32, -16], [9, 10, 9], rag, decor={'north': hooded_face(rag, eye)}, mat='cloth'),
        cube('skull', [-3.5, 42, -14], [7, 2, 6], moss, mat='fur'),
        cube('left_arm', [10, 14, -5], [7, 26, 7], rag, decor={'all': g.patches(moss, 73, 3)}, mat='cloth'),
        cube('left_arm', [10.5, 9, -5], [6, 5, 6], wood, mat='wood'),
        cube('right_arm', [-17, 14, -5], [7, 26, 7], rag, decor={'all': g.patches(moss, 74, 3)}, mat='cloth'),
        cube('right_arm', [-16.5, 9, -5], [6, 5, 6], wood, mat='wood'),
        # the yoke over its shoulders, and the bell hanging behind its head
        cube('yoke', [-14, 44, 3], [28, 4, 4], wood, mat='wood'),
        cube('yoke', [-12, 48, 4], [2, 14, 2], wood, mat='wood'), cube('yoke', [10, 48, 4], [2, 14, 2], wood, mat='wood'),
        cube('yoke', [-12, 60, 4], [24, 3, 3], wood, mat='wood'),
        cube('bell', [-4, 56, 3], [8, 4, 8], bronze, decor={'all': g.patches(verdi, 75, 3)}, mat='metal'),
        cube('bell', [-6, 48, 1], [12, 8, 12], bronze, decor={'all': cracked}, mat='metal'),
        cube('bell', [-7.5, 44, -0.5], [15, 4, 15], bronze, decor={'all': g.patches(verdi, 76, 4)}, mat='metal'),
        cube('bell', [-1, 42, 6], [2, 3, 2], '#3a3a3a', mat='metal'),                  # clapper
    ]
    geo, tex, ident = out('rotbell')
    build('rotbell', bones, cubes, 806, geo, tex, ident, bounds=(3, 4.2, 1.8), mats={eye: 'glow'})
    walk = {'left_leg': {'rotation': [swing(16, 220), 0, 0]}, 'right_leg': {'rotation': [swing(16, 220, 180), 0, 0]},
            'left_arm': {'rotation': [swing(10, 220, 180), 0, -3]}, 'right_arm': {'rotation': [swing(10, 220), 0, 3]},
            'body': {'rotation': [10, 0, swing(3, 110)], 'position': [0, f'math.abs({swing(0.8, 220)})', 0]},
            'bell': {'rotation': [swing(8, 220), 0, swing(4, 110)]}}
    idle = {'body': {'rotation': [8, 0, 0]}, 'skull': {'rotation': [swing(3, 35), swing(8, 22), 0]},
            'bell': {'rotation': [swing(3, 40), 0, swing(2, 30)]},
            'left_arm': {'rotation': [swing(3, 50), 0, -3]}, 'right_arm': {'rotation': [swing(3, 50, 180), 0, 3]}}
    anim('rotbell', {
        'misc.idle': {'loop': True, 'animation_length': 9.0, 'bones': idle},
        'move.walk': {'loop': True, 'animation_length': 1.63, 'bones': walk},
        'attack.bite': {'loop': False, 'animation_length': 0.8, 'bones': {
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.4, [-140, 0, 10]), (0.55, [15, 0, 0]), (0.8, [0, 0, 0]))},
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.4, [-140, 0, -10]), (0.55, [15, 0, 0]), (0.8, [0, 0, 0]))}}},
        # 28 ticks: grips the yoke and heaves the bell up (1.0 s), tolls at tick 25 (1.25 s)
        'action.toll': hold(1.4, {
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.5, [-160, 0, 15]), (1.4, [-165, 0, 15]))},
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.5, [-160, 0, -15]), (1.4, [-165, 0, -15]))},
            'body': {'rotation': kf((0, [8, 0, 0]), (1.0, [-18, 0, 0]), (1.2, [14, 0, 0]), (1.4, [10, 0, 0]))},
            'yoke': {'position': kf((0, [0, 0, 0]), (1.0, [0, 4, 0]), (1.2, [0, 0, 0]))},
            'bell': {'rotation': kf((0, [0, 0, 0]), (1.0, [-50, 0, 0]), (1.2, [35, 0, 0]), (1.3, [-15, 0, 0]), (1.4, [8, 0, 0])),
                     'scale': kf((0, [1, 1, 1]), (1.2, [1, 1, 1]), (1.25, [1.12, 0.92, 1.12]), (1.4, [1, 1, 1]))}}),
    })


def rat_snouts(bone, fur, skin, spots):
    """Little rat heads poking out of a heap: (x, y, z, facing) with facing -1 north, 1 south, 'e', 'w'."""
    out_ = []
    for x, y, z, f in spots:
        if f in (-1, 1):
            out_ += [cube(bone, [x, y, z], [2, 2, 3], fur, mat='fur'), cube(bone, [x + 0.5, y, z - 1 if f == -1 else z + 3], [1, 1, 1], skin, mat='leather')]
        else:
            out_ += [cube(bone, [x, y, z], [3, 2, 2], fur, mat='fur'), cube(bone, [x + (3 if f == 'e' else -1), y, z + 0.5], [1, 1, 1], skin, mat='leather')]
    return out_


# ---------------------------------------------------------------------------------------------
# 7. Warren Titan (Gnawing Mass line): an enormous digging heap of rats
# ---------------------------------------------------------------------------------------------

def warren_titan():
    fur, dark, skin, eye, tooth, claw, head = '#4a3c32', '#33281f', '#b8908a', '#d4d94a', '#d8c8a0', '#2a2624', '#6a5646'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 10, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 24, -14]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 24, -14]},
             {'name': 'left_arm', 'parent': 'body', 'pivot': [14, 26, -10]},
             {'name': 'right_arm', 'parent': 'body', 'pivot': [-14, 26, -10]},
             {'name': 'left_hind_leg', 'parent': 'root', 'pivot': [10, 12, 12]},
             {'name': 'right_hind_leg', 'parent': 'root', 'pivot': [-10, 12, 12]},
             {'name': 'tails', 'parent': 'body', 'pivot': [0, 10, 18]}]
    cubes = [
        cube('body', [-15, 6, -14], [30, 14, 32], dark, mat='fur'),
        cube('body', [-14, 20, -13], [28, 10, 29], fur, mat='fur'),
        cube('body', [-11, 30, -11], [22, 7, 24], fur, mat='fur'),
        cube('body', [-7, 37, -8], [14, 4, 16], dark, mat='fur'),
        # the face: one great rat head with long front teeth for gnawing through stone
        cube('skull', [-6, 16, -27], [12, 11, 13], head, decor={'north': both(eyes(eye, 2, 2), eyes(eye, 3, 2))}, mat='fur'),
        cube('skull', [-4, 15, -32], [8, 7, 5], head, mat='fur'),
        cube('skull', [-1.5, 19, -33], [3, 2, 1], skin, mat='leather'),
        cube('skull', [-2, 11, -32], [1.5, 4, 1], tooth, mat='bone'), cube('skull', [0.5, 11, -32], [1.5, 4, 1], tooth, mat='bone'),
        cube('skull', [-6, 27, -20], [3, 3, 1], skin, mat='leather'), cube('skull', [3, 27, -20], [3, 3, 1], skin, mat='leather'),
    ]
    for side, s in (('left', 1), ('right', -1)):
        arm = f'{side}_arm'
        x = 13 if s > 0 else -21
        cubes += [cube(arm, [x, 6, -16], [8, 20, 9], fur, mat='fur'),
                  cube(arm, [x - 1, 0, -19], [10, 6, 10], dark, mat='fur'),
                  cube(arm, [x - 1, 0, -22], [2, 2, 3], claw, mat='stone'), cube(arm, [x + 3, 0, -22], [2, 2, 3], claw, mat='stone'),
                  cube(arm, [x + 7, 0, -22], [2, 2, 3], claw, mat='stone')]
        leg = f'{side}_hind_leg'
        lx = 7 if s > 0 else -13
        cubes += [cube(leg, [lx, 0, 8], [6, 12, 8], dark, mat='fur')]
    cubes += [cube('tails', [-9, 4, 18], [1, 1, 10], skin, mat='leather'), cube('tails', [-3, 7, 18], [1, 1, 12], skin, mat='leather'),
              cube('tails', [4, 5, 18], [1, 1, 9], skin, mat='leather'), cube('tails', [9, 9, 17], [1, 1, 10], skin, mat='leather')]
    cubes += rat_snouts('body', fur, skin, [(-12, 12, -15, -1), (6, 16, -14, -1), (9, 26, -14, -1), (-8, 32, -12, -1), (-10, 8, 18, 1),
                                           (3, 24, 16, 1), (15, 14, -2, 'e'), (14, 24, 6, 'e'), (-18, 12, 4, 'w'), (-17, 26, -6, 'w')])
    geo, tex, ident = out('warren_titan')
    build('warren_titan', bones, cubes, 807, geo, tex, ident, bounds=(4, 3, 1.2), mats={eye: 'glow'})
    seethe = {'body': {'scale': [f'1 + {swing(0.015, 300)}', f'1 + {swing(0.025, 360)}', f'1 + {swing(0.015, 330)}']},
              'tails': {'rotation': [swing(8, 200), swing(14, 160), 0]}}
    walk = dict(seethe, **{'left_arm': {'rotation': [swing(25, 360), 0, 0]}, 'right_arm': {'rotation': [swing(25, 360, 180), 0, 0]},
                           'left_hind_leg': {'rotation': [swing(20, 360, 180), 0, 0]}, 'right_hind_leg': {'rotation': [swing(20, 360), 0, 0]},
                           'body': {'position': [0, f'math.abs({swing(0.8, 360)})', 0], 'rotation': [0, 0, swing(3, 180)]}})
    dig = {'left_arm': {'rotation': [f'-40 + {swing(45, 900)}', 0, 0]}, 'right_arm': {'rotation': [f'-40 + {swing(45, 900, 180)}', 0, 0]},
           'body': {'rotation': [22, 0, swing(4, 450)], 'position': [0, -3, 0]}, 'skull': {'rotation': [25, 0, 0]},
           'tails': {'rotation': [swing(20, 400), swing(20, 300), 0]}}
    anim('warren_titan', {
        'misc.idle': {'loop': True, 'animation_length': 2.0, 'bones': dict(seethe, skull={'rotation': [swing(4, 180), swing(8, 90), 0]})},
        'move.walk': {'loop': True, 'animation_length': 1.0, 'bones': walk},
        'attack.bite': {'loop': False, 'animation_length': 0.6, 'bones': {
            'left_arm': {'rotation': kf((0, [0, 0, 0]), (0.25, [-110, 0, -10]), (0.4, [15, 0, 0]), (0.6, [0, 0, 0]))},
            'right_arm': {'rotation': kf((0, [0, 0, 0]), (0.3, [-110, 0, 10]), (0.45, [15, 0, 0]), (0.6, [0, 0, 0]))},
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.25, [-15, 0, 0]), (0.4, [20, 0, 0]), (0.6, [0, 0, 0]))}}},
        'action.dig': {'loop': True, 'animation_length': 0.8, 'bones': dig},
        'action.rumble': {'loop': True, 'animation_length': 0.8, 'bones': dig},
    })


# ---------------------------------------------------------------------------------------------
# 8. Gnawing Ram (Gnawing Mass line): a low, wide heap of rats packed into a battering ram
# ---------------------------------------------------------------------------------------------

def gnawing_ram():
    fur, dark, skin, eye, bone, mud = '#4a3c32', '#33281f', '#b8908a', '#d4d94a', '#c8b898', '#4a3e30'

    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 10, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 18, -14]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 18, -14]},
             {'name': 'left_front_leg', 'parent': 'root', 'pivot': [10, 12, -9]},
             {'name': 'right_front_leg', 'parent': 'root', 'pivot': [-10, 12, -9]},
             {'name': 'left_hind_leg', 'parent': 'root', 'pivot': [10, 12, 10]},
             {'name': 'right_hind_leg', 'parent': 'root', 'pivot': [-10, 12, 10]},
             {'name': 'tails', 'parent': 'body', 'pivot': [0, 12, 15]}]
    cubes = [
        cube('body', [-15, 8, -13], [30, 14, 28], dark, mat='fur'),
        cube('body', [-13, 22, -11], [26, 8, 24], fur, mat='fur'),
        cube('body', [-9, 30, -8], [18, 4, 16], fur, mat='fur'),
        # the ram: a wide, low brow of packed rat skulls, a rat head under it
        cube('skull', [-14, 10, -22], [28, 16, 8], mud, decor={'all': g.patches(dark, 81, 8)}, mat='stone'),   # packed hard, caked in mud
        cube('skull', [-12, 26, -20], [24, 3, 6], mud, mat='stone'),
        # stepped horns of old bone, curling forward from the brow
        cube('skull', [-18, 20, -18], [4, 4, 4], bone, mat='bone'), cube('skull', [-20, 16, -21], [3, 5, 3], bone, mat='bone'),
        cube('skull', [-20, 12, -24], [3, 4, 3], bone, mat='bone'), cube('skull', [-19, 10, -26], [2, 3, 2], bone, mat='bone'),
        cube('skull', [14, 20, -18], [4, 4, 4], bone, mat='bone'), cube('skull', [17, 16, -21], [3, 5, 3], bone, mat='bone'),
        cube('skull', [17, 12, -24], [3, 4, 3], bone, mat='bone'), cube('skull', [17, 10, -26], [2, 3, 2], bone, mat='bone'),
        cube('skull', [-4, 5, -25], [8, 6, 7], fur, decor={'north': eyes(eye, 1, 1)}, mat='fur'),
        cube('skull', [-1, 6, -26], [2, 2, 1], skin, mat='leather'),
        cube('tails', [-8, 10, 15], [1, 1, 9], skin, mat='leather'), cube('tails', [-2, 13, 15], [1, 1, 11], skin, mat='leather'),
        cube('tails', [5, 11, 15], [1, 1, 8], skin, mat='leather'), cube('tails', [10, 14, 14], [1, 1, 9], skin, mat='leather'),
    ]
    for name, x, z in (('left_front_leg', 9, -12), ('right_front_leg', -15, -12), ('left_hind_leg', 9, 7), ('right_hind_leg', -15, 7)):
        cubes += [cube(name, [x, 0, z], [6, 12, 6], dark, mat='fur'), cube(name, [x - 0.5, 0, z - 1], [7, 2, 2], '#2a2624', mat='stone')]
    # rats packed into the brow, snouts out
    cubes += rat_snouts('skull', fur, skin, [(-11, 21, -23, -1), (-5, 17, -23, -1), (1, 22, -23, -1), (7, 18, -23, -1),
                                            (-9, 13, -23, -1), (4, 12, -23, -1), (10, 23, -23, -1)])
    cubes += rat_snouts('body', fur, skin, [(-13, 18, -12, -1), (8, 24, -10, -1), (15, 14, -2, 'e'), (14, 22, 6, 'e'),
                                           (-18, 12, 2, 'w'), (-16, 22, -4, 'w'), (-6, 16, 15, 1), (6, 24, 13, 1)])
    geo, tex, ident = out('gnawing_ram')
    build('gnawing_ram', bones, cubes, 808, geo, tex, ident, bounds=(3.5, 2.6, 1), mats={eye: 'glow', bone: 'bone'})
    trot = {'left_front_leg': {'rotation': [swing(25, 400), 0, 0]}, 'right_front_leg': {'rotation': [swing(25, 400, 180), 0, 0]},
            'left_hind_leg': {'rotation': [swing(25, 400, 180), 0, 0]}, 'right_hind_leg': {'rotation': [swing(25, 400), 0, 0]},
            'body': {'position': [0, f'math.abs({swing(0.7, 400)})', 0]}, 'tails': {'rotation': [swing(10, 200), swing(14, 160), 0]}}
    run = {'left_front_leg': {'rotation': [swing(45, 900), 0, 0]}, 'right_front_leg': {'rotation': [swing(45, 900, 60), 0, 0]},
           'left_hind_leg': {'rotation': [swing(45, 900, 180), 0, 0]}, 'right_hind_leg': {'rotation': [swing(45, 900, 240), 0, 0]},
           'body': {'rotation': [8, 0, 0], 'position': [0, f'-1 + math.abs({swing(1.2, 900)})', 0]}, 'skull': {'rotation': [12, 0, 0]},
           'tails': {'rotation': [30, swing(10, 450), 0]}}
    anim('gnawing_ram', {
        'misc.idle': {'loop': True, 'animation_length': 2.0, 'bones': {
            'body': {'scale': [f'1 + {swing(0.015, 300)}', f'1 + {swing(0.025, 360)}', 1]}, 'tails': {'rotation': [swing(8, 200), swing(12, 160), 0]},
            'skull': {'rotation': [swing(3, 180), swing(5, 90), 0]}}},
        'move.walk': {'loop': True, 'animation_length': 0.9, 'bones': trot},
        'attack.bite': {'loop': False, 'animation_length': 0.6, 'bones': {
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.25, [-25, 0, 0]), (0.4, [20, 0, 0]), (0.6, [0, 0, 0]))},
            'body': {'position': kf((0, [0, 0, 0]), (0.25, [0, 0, 2]), (0.4, [0, 0, -3]), (0.6, [0, 0, 0]))}}},
        # 22 ticks of pawing, head down
        'action.scrape': {'loop': True, 'animation_length': 0.5, 'bones': {
            'right_front_leg': {'rotation': [f'-20 + {swing(30, 720)}', 0, 0]},
            'body': {'rotation': [10, 0, 0], 'position': [0, -1.5, 0]}, 'skull': {'rotation': [15, swing(6, 360), 0]},
            'tails': {'rotation': [25, swing(20, 720), 0]}}},
        'action.charge': {'loop': True, 'animation_length': 0.4, 'bones': run},
        'action.stunned': {'loop': True, 'animation_length': 1.0, 'bones': {
            'skull': {'rotation': [20, swing(14, 360), swing(8, 360)]}, 'body': {'rotation': [0, 0, swing(4, 360)], 'position': [0, -1, 0]}}},
    })


# ---------------------------------------------------------------------------------------------
# 9. Sunken Hulk (water, any line): the rotten hull of a plague barge with rats riding its spine
# ---------------------------------------------------------------------------------------------

def sunken_hulk():
    wood, wood2, mould, weed, fur, skin, bone, eye, rag = '#4a3c2c', '#362a1e', '#4a6a3a', '#3a5a4a', '#4a3c32', '#b8908a', '#c8b898', '#d4d94a', '#3a3428'
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'root', 'pivot': [0, 12, 0]},
             {'name': 'head', 'parent': 'body', 'pivot': [0, 14, -22]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 14, -22]},
             {'name': 'left_oar', 'parent': 'body', 'pivot': [14, 14, -4]},
             {'name': 'right_oar', 'parent': 'body', 'pivot': [-14, 14, -4]},
             {'name': 'tail', 'parent': 'body', 'pivot': [0, 12, 22]},
             {'name': 'mast', 'parent': 'body', 'pivot': [0, 22, -2]}]
    planks = lambda s_: {'all': both(g.patches(mould, s_, 6), g.patches(wood2, s_ + 1, 5))}
    cubes = [
        # the hull, stepped narrow at the keel
        cube('body', [-4, 0, -18], [8, 4, 38], wood2, mat='wood'),
        cube('body', [-10, 4, -20], [20, 6, 42], wood, decor=planks(91), mat='wood'),
        cube('body', [-13, 10, -21], [26, 8, 44], wood, decor=planks(92), mat='wood'),
        cube('body', [-12, 18, -18], [24, 3, 38], wood2, mat='wood'),                    # the gunwale, broken in places
        cube('body', [-14, 12, -6], [1, 6, 10], wood2, mat='wood'), cube('body', [13, 12, 2], [1, 6, 10], wood2, mat='wood'),
        cube('body', [-13.5, 2, -16], [1, 10, 4], weed, mat='fur'), cube('body', [12.5, 3, -2], [1, 9, 4], weed, mat='fur'),   # mould trailing down
        cube('body', [-13.5, 4, 10], [1, 8, 3], weed, mat='fur'), cube('body', [12.5, 1, 14], [1, 11, 3], weed, mat='fur'),
        # the figurehead: a great pale rat skull on the prow
        cube('skull', [-5, 10, -30], [10, 9, 9], bone, decor={'north': eyes(eye, 3, 2)}, mat='bone'),
        cube('skull', [-3, 9, -35], [6, 6, 5], bone, mat='bone'),
        cube('skull', [-2, 6, -35], [1.5, 3, 1], bone, mat='bone'), cube('skull', [0.5, 6, -35], [1.5, 3, 1], bone, mat='bone'),
        cube('skull', [-5, 19, -27], [3, 3, 2], bone, mat='bone'), cube('skull', [2, 19, -27], [3, 3, 2], bone, mat='bone'),
        cube('mast', [-1.5, 21, -3.5], [3, 16, 3], wood2, mat='wood'),                   # a snapped mast with a rag of sail
        cube('mast', [1.5, 26, -3], [9, 9, 1], rag, mat='cloth'), cube('mast', [1.5, 22, -3], [5, 4, 1], rag, mat='cloth'),
        cube('tail', [-6, 6, 22], [12, 10, 4], wood2, mat='wood'),
        cube('tail', [-4, 8, 26], [8, 1, 8], weed, mat='fur'), cube('tail', [-1, 4, 26], [2, 4, 10], weed, mat='fur'),
    ]
    for side, s_ in (('left', 1), ('right', -1)):
        oar = f'{side}_oar'
        x = 13 if s_ > 0 else -26
        cubes += [cube(oar, [x, 13, -5], [13, 2, 2], wood2, mat='wood'), cube(oar, [x + (9 if s_ > 0 else 0), 12, -8], [4, 1, 8], wood, mat='wood')]
    cubes += rat_snouts('body', fur, skin, [(-6, 21, -12, -1), (3, 21, -6, -1), (-4, 21, 4, 1), (5, 21, 10, 1), (-9, 21, 12, 'w'), (8, 21, -14, 'e')])
    cubes += [cube('body', [-8, 21, -10], [5, 2, 6], fur, mat='fur'), cube('body', [2, 21, 6], [5, 2, 6], fur, mat='fur')]
    geo, tex, ident = out('sunken_hulk')
    build('sunken_hulk', bones, cubes, 809, geo, tex, ident, bounds=(4, 2.6, 1), mats={eye: 'glow'})
    swim = {'left_oar': {'rotation': [0, swing(30, 360), swing(12, 360, 90)]}, 'right_oar': {'rotation': [0, swing(-30, 360), swing(-12, 360, 90)]},
            'body': {'rotation': [swing(3, 180), 0, swing(4, 180, 90)], 'position': [0, swing(0.8, 180), 0]},
            'tail': {'rotation': [0, swing(14, 360), 0]}, 'mast': {'rotation': [swing(3, 180), 0, swing(4, 120)]}}
    idle = {'body': {'rotation': [swing(2, 60), 0, swing(3, 45)], 'position': [0, swing(0.6, 60), 0]},
            'tail': {'rotation': [0, swing(6, 90), 0]}, 'skull': {'rotation': [swing(3, 50), swing(5, 30), 0]},
            'left_oar': {'rotation': [0, swing(6, 60), 0]}, 'right_oar': {'rotation': [0, swing(-6, 60), 0]}}
    anim('sunken_hulk', {
        'misc.idle': {'loop': True, 'animation_length': 6.0, 'bones': idle},
        'move.walk': {'loop': True, 'animation_length': 1.0, 'bones': swim},
        'attack.bite': {'loop': False, 'animation_length': 0.5, 'bones': {
            'skull': {'rotation': kf((0, [0, 0, 0]), (0.2, [-20, 0, 0]), (0.3, [15, 0, 0]), (0.5, [0, 0, 0]))}}},
        # 40 ticks: a second of churning wake, then the ram
        'action.wake': hold(2.0, {
            'left_oar': {'rotation': kf((0, [0, 0, 0]), (0.25, [0, 40, 0]), (0.5, [0, -40, 0]), (0.75, [0, 40, 0]), (1.0, [0, -40, 0]), (2.0, [0, -20, 0]))},
            'right_oar': {'rotation': kf((0, [0, 0, 0]), (0.25, [0, -40, 0]), (0.5, [0, 40, 0]), (0.75, [0, -40, 0]), (1.0, [0, 40, 0]), (2.0, [0, 20, 0]))},
            'body': {'rotation': kf((0, [0, 0, 0]), (1.0, [-8, 0, 0]), (1.2, [6, 0, 0]), (2.0, [4, 0, 0]))},
            'skull': {'rotation': kf((0, [0, 0, 0]), (1.0, [-15, 0, 0]), (1.2, [10, 0, 0]))}}),
        'action.drag': {'loop': True, 'animation_length': 0.6, 'bones': {
            'body': {'rotation': [25, 0, swing(5, 600)]}, 'tail': {'rotation': [0, swing(25, 600), 0]},
            'left_oar': {'rotation': [0, swing(45, 600), 0]}, 'right_oar': {'rotation': [0, swing(-45, 600), 0]}}},
    })


# ---------------------------------------------------------------------------------------------
# The dead-cart: a cart of shrouded dead drawn by a sick horse, a handbell and lantern on a pole
# ---------------------------------------------------------------------------------------------

def plague_cart():
    hide, hide2, mane, blanket, wood, wood2, linen, linen2, iron, bronze, glow, eye = (
        '#6a5a48', '#54463a', '#2e2620', '#4a2420', '#5a4632', '#463627', '#b8ae98', '#9a9078', '#3a3a3a', '#8a6a3a', '#e8c86a', '#d4d94a')
    bones = [{'name': 'root', 'pivot': [0, 0, 0]},
             {'name': 'horse', 'parent': 'root', 'pivot': [0, 16, -17]},
             {'name': 'head', 'parent': 'horse', 'pivot': [0, 24, -27]},
             {'name': 'skull', 'parent': 'head', 'pivot': [0, 24, -27]},
             {'name': 'left_front_leg', 'parent': 'root', 'pivot': [3, 14, -24]},
             {'name': 'right_front_leg', 'parent': 'root', 'pivot': [-3, 14, -24]},
             {'name': 'left_hind_leg', 'parent': 'root', 'pivot': [3, 14, -10]},
             {'name': 'right_hind_leg', 'parent': 'root', 'pivot': [-3, 14, -10]},
             {'name': 'cart', 'parent': 'root', 'pivot': [0, 8, 12]},
             {'name': 'left_wheel', 'parent': 'cart', 'pivot': [11, 7, 14]},
             {'name': 'right_wheel', 'parent': 'cart', 'pivot': [-11, 7, 14]},
             {'name': 'bell', 'parent': 'cart', 'pivot': [-9, 30, -1]},
             {'name': 'lantern', 'parent': 'cart', 'pivot': [9, 30, -1]}]
    cubes = [
        # the horse: gaunt, a rag blanket over its back
        cube('horse', [-4, 14, -28], [8, 9, 20], hide, decor={'all': g.patches(hide2, 101, 6)}, mat='leather'),
        cube('horse', [-4.5, 20, -24], [9, 4, 12], blanket, mat='cloth'),
        cube('horse', [-4.6, 15, -22], [1, 5, 8], blanket, mat='cloth'), cube('horse', [3.6, 15, -22], [1, 5, 8], blanket, mat='cloth'),
        cube('horse', [-1, 17, -9], [2, 7, 2], mane, mat='fur'),                                       # tail
        cube('skull', [-2.5, 22, -33], [5, 9, 6], hide, mat='leather'),                                 # neck, low and tired
        cube('skull', [-2.5, 20, -39], [5, 5, 8], hide, decor={'north': eyes(eye, 1, 0)}, mat='leather'),
        cube('skull', [-1, 30, -32], [2, 3, 6], mane, mat='fur'),
        cube('skull', [-2.5, 28, -33], [1, 3, 2], hide2, mat='leather'), cube('skull', [1.5, 28, -33], [1, 3, 2], hide2, mat='leather'),
    ]
    for name, x, z in (('left_front_leg', 1.5, -26), ('right_front_leg', -4.5, -26), ('left_hind_leg', 1.5, -12), ('right_hind_leg', -4.5, -12)):
        cubes += [cube(name, [x, 0, z], [3, 14, 3], hide2, mat='leather'), cube(name, [x - 0.2, 0, z - 0.2], [3.4, 2, 3.4], mane, mat='stone')]
    cubes += [
        # shafts from cart to horse
        cube('cart', [-6, 14, -24], [1, 1, 24], wood2, mat='wood'), cube('cart', [5, 14, -24], [1, 1, 24], wood2, mat='wood'),
        # the bed and its sides
        cube('cart', [-10, 9, 0], [20, 3, 28], wood, mat='wood'),
        cube('cart', [-10, 12, 0], [1, 7, 28], wood2, mat='wood'), cube('cart', [9, 12, 0], [1, 7, 28], wood2, mat='wood'),
        cube('cart', [-9, 12, 0], [18, 6, 1], wood2, mat='wood'), cube('cart', [-9, 12, 27], [18, 5, 1], wood2, mat='wood'),
        # the load: the shrouded dead, wrapped in linen and bound
        cube('cart', [-8, 12, 2], [6, 4, 14], linen, decor={'all': g.patches(linen2, 102, 3)}, mat='cloth'),
        cube('cart', [-1, 12, 3], [6, 4, 15], linen2, mat='cloth'),
        cube('cart', [-6, 16, 9], [7, 4, 14], linen, decor={'all': g.patches(linen2, 103, 3)}, mat='cloth'),
        cube('cart', [2, 12, 17], [6, 4, 9], linen, mat='cloth'),
        cube('cart', [-8, 14.5, 6], [6, 1, 1], '#5a4a36', mat='cloth'), cube('cart', [-6, 18.5, 14], [7, 1, 1], '#5a4a36', mat='cloth'),
        # the pole up front: handbell on one arm, lantern on the other
        cube('cart', [-0.5, 12, 0.5], [1, 20, 1], wood2, mat='wood'),
        cube('cart', [-10, 31, 0], [20, 1, 1], wood2, mat='wood'),
        cube('bell', [-10.5, 25, -2.5], [3, 4, 3], bronze, mat='metal'), cube('bell', [-9.5, 29, -1.5], [1, 2, 1], iron, mat='metal'),
        cube('lantern', [7.5, 24, -2.5], [3, 4, 3], glow, mat='glow'), cube('lantern', [7, 28, -3], [4, 1, 4], iron, mat='metal'),
        cube('lantern', [8.5, 29, -1.5], [1, 2, 1], iron, mat='metal'),
    ]
    for side, x in (('left', 10), ('right', -12)):
        w = f'{side}_wheel'
        cubes += [cube(w, [x, 2, 9], [2, 10, 10], wood2, mat='wood'), cube(w, [x, 0, 11], [2, 14, 6], wood2, mat='wood'),
                  cube(w, [x, 4, 7], [2, 6, 14], wood2, mat='wood'), cube(w, [x - 0.5, 6, 13], [3, 2, 2], iron, mat='metal')]
    geo, tex, ident = out('plague_cart')
    build('plague_cart', bones, cubes, 810, geo, tex, ident, bounds=(3, 2.4, 1), mats={eye: 'glow', glow: 'glow'})
    walk = {'left_front_leg': {'rotation': [swing(18, 260), 0, 0]}, 'right_front_leg': {'rotation': [swing(18, 260, 180), 0, 0]},
            'left_hind_leg': {'rotation': [swing(18, 260, 180), 0, 0]}, 'right_hind_leg': {'rotation': [swing(18, 260), 0, 0]},
            'horse': {'position': [0, f'math.abs({swing(0.4, 260)})', 0]}, 'skull': {'rotation': [f'10 + {swing(5, 260)}', 0, 0]},
            'left_wheel': {'rotation': ['query.anim_time * -160', 0, 0]}, 'right_wheel': {'rotation': ['query.anim_time * -160', 0, 0]},
            'cart': {'rotation': [swing(1, 260), 0, swing(1.5, 130)]},
            'bell': {'rotation': [swing(25, 260), 0, swing(10, 130)]}, 'lantern': {'rotation': [swing(10, 260, 90), 0, swing(6, 130)]}}
    idle = {'skull': {'rotation': [f'14 + {swing(4, 40)}', swing(6, 25), 0]}, 'bell': {'rotation': [swing(18, 120), 0, 0]},
            'lantern': {'rotation': [swing(4, 50), 0, swing(3, 35)]}}
    anim('plague_cart', {'misc.idle': {'loop': True, 'animation_length': 9.0, 'bones': idle},
                         'move.walk': {'loop': True, 'animation_length': 2.25, 'bones': walk}})


ALL = {f.__name__: f for f in (stiltshade, carrion_shroud, cinderhound, ash_sower, mould_colossus, rotbell, warren_titan, gnawing_ram, sunken_hulk, plague_cart)}

if __name__ == '__main__':
    for n in (sys.argv[1:] or ALL):
        ALL[n]()
