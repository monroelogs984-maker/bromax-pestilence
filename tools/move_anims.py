#!/usr/bin/env python3
"""Wind-up animations ("action.<name>") for the special moves of the older mobs (see entity/ai/Move).
Each pose builds over the wind-up, holds, snaps into the strike, and returns to rest, so the tell
matches the move's wind-up length in ticks.

    python3 tools/move_anims.py
"""
import json
import os

ANIMS = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'bromaxpestilence', 'animations', 'entity')


def move(ticks, poses, strike=None, shake=None):
    """poses/strike: bone -> [x, y, z] rotation; shake: bone -> (axis, degrees) wobble during the wind-up."""
    w = ticks / 20
    bones = {}
    names = set(poses) | set(strike or {}) | set(shake or {})
    for b in names:
        pose = poses.get(b, [0, 0, 0])
        hit = (strike or {}).get(b, pose)
        frames = {'0': [0, 0, 0], f'{w * 0.6:.2f}': pose, f'{w:.2f}': pose, f'{w + 0.1:.2f}': hit, f'{w + 0.4:.2f}': [0, 0, 0]}
        if shake and b in shake:
            axis, deg = shake[b]
            steps = max(2, int(w / 0.1))
            for i in range(1, steps):
                t = w * i / steps
                v = list(pose) if t >= w * 0.6 else [p * t / (w * 0.6) for p in pose]
                v[axis] += deg if i % 2 else -deg
                frames[f'{t:.2f}'] = v
        bones[b] = {'rotation': dict(sorted(frames.items(), key=lambda kv: float(kv[0])))}
    return {'loop': False, 'animation_length': round(w + 0.4, 2), 'bones': bones}


QUAD_FRONT = ('right_front_leg', 'left_front_leg')
MOVES = {
    'afflicted_cow': {'trample': move(20, {'head': [35, 0, 0]}, {'head': [15, 0, 0]}, {'right_front_leg': (0, 30)})},
    'afflicted_pig': {'toss': move(12, {'head': [35, 0, 0]}, {'head': [-40, 0, 0]})},
    'afflicted_sheep': {'shake': move(16, {'body': [0, 0, 0], 'head': [20, 0, 0]}, {'head': [-10, 0, 0]}, {'body': (2, 12)})},
    'afflicted_chicken': {'flutter': move(8, {'right_wing': [0, 0, 60], 'left_wing': [0, 0, -60]}, {'body': [-20, 0, 0]},
                                           {'right_wing': (2, 25), 'left_wing': (2, 25)})},
    'afflicted_horse': {'rear': move(18, {'body': [-35, 0, 0], 'right_front_leg': [-60, 0, 0], 'left_front_leg': [-60, 0, 0], 'head': [-20, 0, 0]},
                                     {'body': [5, 0, 0], 'right_front_leg': [20, 0, 0], 'left_front_leg': [20, 0, 0], 'head': [10, 0, 0]})},
    'afflicted_wolf': {'howl': move(20, {'head': [-50, 0, 0]}, {'head': [-45, 0, 0]}),
                       'lunge': move(6, {'head': [15, 0, 0], 'body': [10, 0, 0]}, {'head': [-15, 0, 0], 'body': [-10, 0, 0]})},
    'afflicted_villager': {'clutch': move(14, {'arms': [-50, 0, 0], 'head': [10, 0, 0]}, {'arms': [-90, 0, 0]})},
    'plague_bearer': {'toll': move(20, {'right_arm': [-150, 0, 0]}, {'right_arm': [-60, 0, 0]}, {'right_arm': (2, 10)})},
    'gravedigger': {'fling': move(14, {'right_arm': [40, 0, 0], 'torso': [15, 0, 0]}, {'right_arm': [-130, 0, 0], 'torso': [-10, 0, 0]})},
    'flagellant': {'lash': move(12, {'left_arm': [-170, 0, 0]}, {'left_arm': [-40, 0, 0]}),
                   'chant': move(20, {'right_arm': [-150, 0, 15], 'left_arm': [-150, 0, -15], 'head': [-20, 0, 0]}, None, {'head': (1, 8)})},
    'censer_monk': {'sweep': move(16, {'left_arm': [0, 0, -80], 'torso': [0, 120, 0]}, {'left_arm': [0, 0, -90], 'torso': [0, -60, 0]})},
    'mourner': {'wail': move(24, {'right_arm': [-120, 0, 20], 'left_arm': [-120, 0, -20], 'head': [20, 0, 0]},
                             {'right_arm': [-160, 0, 30], 'left_arm': [-160, 0, -30], 'head': [-30, 0, 0]})},
    'herald_captain': {'rally': move(20, {'left_arm': [-170, 0, 0], 'head': [-15, 0, 0]}, {'left_arm': [-150, 0, 0]}, {'left_arm': (2, 8)})},
    'penitent': {'shove': move(14, {'torso': [-12, 0, 0], 'right_arm': [-80, 0, 0], 'left_arm': [-80, 0, 0]},
                               {'torso': [20, 0, 0], 'right_arm': [-95, 0, 0], 'left_arm': [-95, 0, 0]})},
    'bone_collector': {'hurl': move(10, {'right_arm': [-170, 0, 0]}, {'right_arm': [-40, 0, 0]})},
    'rat_king': {'squeal': move(20, {'head': [-40, 0, 0]}, {'head': [-30, 0, 0]}, {'knot': (2, 8)}),
                 'ram': move(16, {'knot': [20, 0, 0], 'head': [25, 0, 0]}, {'knot': [-10, 0, 0], 'head': [-10, 0, 0]})},
    'pale_rider': {'toll': move(30, {'rider_arm_right': [-170, 0, 0]}, {'rider_arm_right': [-90, 0, 0]}, {'rider_arm_right': (2, 12)}),
                   'volley': move(20, {'rider_arm_left': [-90, 0, 0], 'rider_arm_right': [-90, 30, 0]}, {'rider_arm_right': [-90, 0, 0]}),
                   'ride_down': move(20, {'body': [-25, 0, 0], 'right_front_leg': [-50, 0, 0], 'left_front_leg': [-50, 0, 0], 'head': [-20, 0, 0]},
                                     {'body': [5, 0, 0], 'right_front_leg': [10, 0, 0], 'left_front_leg': [10, 0, 0]}),
                   'miasma_rain': move(30, {'rider_arm_right': [-160, 0, 20], 'rider_arm_left': [-160, 0, -20], 'rider_head': [-30, 0, 0]},
                                       {'rider_arm_right': [-120, 0, 40], 'rider_arm_left': [-120, 0, -40]})},
    'gravewarden': {'raise': move(30, {'right_arm': [-150, 0, 15], 'left_arm': [-150, 0, -15], 'head': [-25, 0, 0]}, None, {'torso': (1, 6)}),
                    'leap': move(20, {'torso': [30, 0, 0], 'head': [-20, 0, 0], 'right_arm': [40, 0, 0], 'left_arm': [40, 0, 0]},
                                 {'torso': [-15, 0, 0], 'right_arm': [-150, 0, 0], 'left_arm': [-150, 0, 0]}),
                    'stomp': move(18, {'right_arm': [-170, 0, 0], 'torso': [-10, 0, 0]}, {'right_arm': [20, 0, 0], 'torso': [25, 0, 0]}),
                    'miasma_ring': move(24, {'head': [-30, 0, 0], 'torso': [-10, 0, 0]}, {'head': [20, 0, 0], 'torso': [10, 0, 0]})},
}

if __name__ == '__main__':
    for model, moves in MOVES.items():
        p = os.path.join(ANIMS, f'{model}.animation.json')
        d = json.load(open(p))
        geo = json.load(open(p.replace('animations', 'geo').replace('.animation.json', '.geo.json')))
        have = {b['name'] for b in geo['minecraft:geometry'][0]['bones']}
        for name, a in moves.items():
            missing = set(a['bones']) - have
            assert not missing, (model, name, missing)
            d['animations'][f'action.{name}'] = a
        json.dump(d, open(p, 'w'), indent=2)
    print(sum(len(m) for m in MOVES.values()), 'wind-up animations written')
