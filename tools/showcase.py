#!/usr/bin/env python3
"""CurseForge gallery shots, staged in the dev client's "preview" save.

    python3 tools/showcase.py            # writes the preview datapack function + run/showcase.txt
    ./gradlew runClient --offline -PpestShowcase=$PWD/runs/client/showcase.txt
    # pictures land in runs/client/screenshots/showcase_<name>.png; then: python3 tools/showcase.py --restore

Each scene is a lineup (or a small set piece) on its own patch of cleared ground around the preview
player's spawn; client/DevPreview moves a camera to each one and takes one 1920x1080 screenshot.
"""
import os
import shutil
import time
import sys

ROOT = os.path.join(os.path.dirname(__file__), '..')
SAVE = os.path.join(ROOT, 'runs', 'client', 'saves', 'preview')
FN = os.path.join(SAVE, 'datapacks')
SHOTS = os.path.join(ROOT, 'runs', 'client', 'showcase.txt')
P = 'bromaxpestilence:'
ORIGIN = (-32, 67, -32)          # the preview player's spawn; floor is one below


def fn_dir():
    for d in os.listdir(FN):
        f = os.path.join(FN, d, 'data', 'preview', 'function')
        if os.path.isdir(f):
            return f
    raise SystemExit('no preview datapack')


def lineup(ids, spacing, zig=0.0, turn=0):
    """Mobs side by side, facing the camera (south), alternately a little forward/back and turned."""
    n = len(ids)
    out = []
    for i, e in enumerate(ids):
        nbt = ''
        if isinstance(e, tuple):
            e, nbt = e
        x = (i - (n - 1) / 2) * spacing
        z = zig if i % 2 else -zig
        yaw = (turn if i % 2 else -turn) if turn else 0
        out.append((e, x, z, yaw, nbt))
    return out


def group(name, floor, kind, ids, spacing, height, pitch=4, zig=0.6, turn=15, extra=0.0):
    """A lineup scene with the camera placed to fill a 45-degree view with it."""
    width = spacing * (len(ids) - 1) + spacing
    dist = max(4.0, width * 0.78) + extra
    return (name, floor, kind, lineup(ids, spacing, zig=zig, turn=turn), (0, height, dist, 180, pitch))


T2 = ('{Tier:2}')
GROUPS = [
    group('scourges_titans', 'bromaxpestilence:infested_dirt', 'plague', ['mould_colossus', 'stiltshade', 'rotbell'], 5.5, 3.2, 2, zig=1.2),
    group('scourges_hunters', 'bromaxpestilence:infested_dirt', 'plague', ['ash_sower', 'gnawing_ram', 'warren_titan'], 5.5, 2.4, 4, zig=1.2),
    group('scourges_swift', 'bromaxpestilence:blighted_soil', 'plague', ['cinderhound', 'carrion_shroud', 'sunken_hulk'], 5, 2.0, 6, zig=1.2),
    group('pale_rider', 'bromaxpestilence:blighted_soil', 'grave', ['gravewarden', 'pale_rider'], 4.5, 2.2, 3, zig=0.8, turn=20),
    group('rat_king', 'minecraft:coarse_dirt', 'plague', ['rat_king', 'black_bloom'], 5, 2.0, 6, zig=0.8, turn=20, extra=3),
    group('heralds_1', 'minecraft:coarse_dirt', 'grave', ['plague_bearer', 'gravedigger', 'flagellant', 'censer_monk', 'ratcatcher', 'mourner'], 1.9, 1.6, 3),
    group('heralds_2', 'minecraft:coarse_dirt', 'grave', ['bone_collector', 'herald_captain', 'penitent', 'plague_alchemist', 'body_snatcher', 'miasma_wraith'], 1.9, 1.6, 3),
    group('afflicted_1', 'minecraft:grass_block', 'field', ['afflicted_horse', 'afflicted_cow', 'afflicted_goat', 'afflicted_wolf', 'afflicted_villager'], 2.4, 1.4, 5, turn=25),
    group('afflicted_2', 'minecraft:grass_block', 'field', ['afflicted_llama', 'afflicted_pig', 'afflicted_sheep', 'afflicted_fox', 'afflicted_chicken'], 2.2, 1.2, 6, turn=25),
    group('forms', 'bromaxpestilence:blighted_soil', 'plague', ['miasma_clot', ('gnawing_mass', T2), ('choking_shade', T2), ('blackened', T2), ('mouldhusk', T2)], 3, 1.8, 4),
    group('allies_1', 'minecraft:grass_block', 'village', ['watchman', 'searcher', 'plague_doctor', 'hallowed_knight'], 2, 1.6, 3),
    group('allies_2', 'minecraft:grass_block', 'village', ['herbwife', 'mendicant_friar', 'lazaretto_nurse', 'ratter'], 2, 1.5, 4),
    group('vermin_rats', 'minecraft:coarse_dirt', 'plague', ['sewer_rat', 'plague_rat', 'bloated_rat', 'rat_swarm'], 1.6, 0.9, 12),
    group('vermin_more', 'minecraft:coarse_dirt', 'plague', ['burrower_rat', 'carrion_crow', 'carrion_kite', 'pustule'], 2, 1.2, 8),
]
SCENES = [(g[0], None, g[1], g[2], g[3], g[4]) for g in GROUPS]


def scatter(kind, cx, cy, cz):
    """A little set dressing behind and around a lineup."""
    c = []
    if kind == 'plague':
        for dx, dz in [(-9, -5), (-4, -7), (3, -6), (8, -4), (12, -8), (-13, -3), (5, 3), (-7, 4)]:
            c.append(f'setblock {cx + dx} {cy} {cz + dz} bromaxpestilence:plague_fungus')
        c.append(f'fill {cx - 16} {cy - 1} {cz - 12} {cx - 10} {cy - 1} {cz - 8} bromaxpestilence:infested_stone')
        c.append(f'setblock {cx + 14} {cy} {cz - 9} bromaxpestilence:rat_warren[stage=2]')
        c.append(f'setblock {cx - 14} {cy} {cz - 10} bromaxpestilence:plague_pit[stage=2]')
    elif kind == 'grave':
        c.append(f'setblock {cx - 15} {cy} {cz - 4} bromaxpestilence:pyre[lit=true]')
        c.append(f'summon {P}corpse {cx - 13} {cy} {cz - 3} {{source:"minecraft:villager"}}')
        c.append(f'summon {P}corpse {cx + 13} {cy} {cz - 3} {{source:"minecraft:cow"}}')
    elif kind == 'field':
        c.append(f'fill {cx - 14} {cy} {cz - 9} {cx + 14} {cy} {cz - 9} minecraft:oak_fence')
        c.append(f'setblock {cx - 10} {cy} {cz - 6} bromaxpestilence:rotten_hay')
        c.append(f'setblock {cx + 11} {cy} {cz - 6} bromaxpestilence:rotten_hay')
        c.append(f'setblock {cx + 11} {cy + 1} {cz - 6} bromaxpestilence:rotten_hay')
        c.append(f'summon {P}corpse {cx - 6} {cy} {cz - 5} {{source:"minecraft:sheep"}}')
    elif kind == 'village':
        c.append(f'fill {cx - 14} {cy - 1} {cz - 2} {cx + 14} {cy - 1} {cz + 2} minecraft:dirt_path')
        c.append(f'setblock {cx - 11} {cy} {cz - 5} bromaxpestilence:herb_brazier[lit=true]')
        c.append(f'setblock {cx + 11} {cy} {cz - 5} bromaxpestilence:votive_shrine[lit=true]')
        c.append(f'fill {cx - 6} {cy} {cz - 9} {cx + 6} {cy + 3} {cz - 9} minecraft:spruce_planks')
        c.append(f'fill {cx - 6} {cy + 4} {cz - 9} {cx + 6} {cy + 4} {cz - 9} minecraft:spruce_slab')
        c.append(f'setblock {cx} {cy + 2} {cz - 8} minecraft:bell[attachment=single_wall,facing=south]')
    return c


def gear_scene(cx, cy, cz):
    """Armour stands: the Doctor's garb, Hallowed and Blightborn sets, with their weapons."""
    def stand(x, feet, legs, chest, head, hand, yaw):
        items = ','.join(f'{{id:"{P}{i}",count:1}}' for i in (feet, legs, chest, head))
        return (f'summon minecraft:armor_stand {x} {cy} {cz} {{ShowArms:1b,NoBasePlate:1b,Rotation:[{yaw}f,0f],'
                f'ArmorItems:[{items}],HandItems:[{{id:"{P}{hand}",count:1}},{{}}],Pose:{{RightArm:[-15f,0f,0f]}}}}')
    return [
        stand(cx - 3.5, 'doctors_boots', 'doctors_trousers', 'doctors_coat', 'plague_mask', 'consecrated_cleaver', 15),
        stand(cx - 1.2, 'hallowed_sabatons', 'hallowed_cuisses', 'hallowed_brigandine', 'hallowed_sallet', 'hallowed_falchion', 5),
        stand(cx + 1.2, 'hallowed_sabatons', 'hallowed_cuisses', 'hallowed_brigandine', 'hallowed_sallet', 'hallowed_bill', -5),
        stand(cx + 3.5, 'blightborn_treads', 'blightborn_greaves', 'blightborn_husk', 'blightborn_cowl', 'blightborn_reaper', -15),
        f'setblock {cx - 6} {cy} {cz - 2} bromaxpestilence:herb_brazier[lit=true]',
        f'setblock {cx + 6} {cy} {cz - 2} bromaxpestilence:votive_shrine[lit=true]',
    ]


def cart_scene(cx, cy, cz):
    return [f'fill {cx - 16} {cy - 1} {cz - 2} {cx + 16} {cy - 1} {cz + 2} minecraft:dirt_path',
            f'summon {P}plague_cart {cx} {cy} {cz} {{NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[60f,0f]}}',
            f'summon {P}afflicted_villager {cx - 3} {cy} {cz + 2} {{NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[30f,0f]}}',
            f'summon {P}afflicted_villager {cx + 3} {cy} {cz - 2.5} {{NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[80f,0f]}}',
            f'summon {P}death_knell {cx + 7} {cy} {cz - 5} {{Stage:4,Silent:1b,PersistenceRequired:1b}}',
            f'setblock {cx - 8} {cy} {cz - 6} bromaxpestilence:miasma_well[stage=2]',
            f'fill {cx - 14} {cy - 1} {cz - 9} {cx - 4} {cy - 1} {cz - 4} bromaxpestilence:infested_dirt',
            f'setblock {cx - 6} {cy} {cz - 8} bromaxpestilence:plague_fungus',
            f'setblock {cx - 11} {cy} {cz - 5} bromaxpestilence:plague_fungus',
            f'summon {P}corpse {cx - 5} {cy} {cz + 3} {{source:"minecraft:villager"}}']


EXTRA = [('gear', (-60, 60), 'minecraft:stone_bricks', gear_scene, (0, 1.4, 9, 180, 3)),
         ('dead_cart', (120, 0), 'minecraft:grass_block', cart_scene, (-1, 2.4, 10, 188, 9))]


def build():
    ox, oy, oz = ORIGIN
    fy = oy - 1
    cmds = ['gamerule doDaylightCycle false', 'gamerule doWeatherCycle false', 'gamerule doMobSpawning false',
            'gamerule mobGriefing false', 'weather clear', 'time set 2000', 'difficulty normal']
    shots = []
    every = [(s[0], s[2], s[3], s[4], s[5]) for s in SCENES] + [(e[0], e[2], None, e[3], e[4]) for e in EXTRA]
    for k, (name, floor, sc, ents, cam) in enumerate(every):
        cx, cz = ox + (k % 4 - 1.5) * 50, oz + (k // 4 - 1.5) * 50
        cx, cz = int(cx), int(cz)
        cmds += [f'forceload add {cx - 20} {cz - 20} {cx + 20} {cz + 20}',
                 f'kill @e[type=!player,x={cx - 24},y={fy - 4},z={cz - 24},dx=48,dy=30,dz=48]',
                 f'fill {cx - 22} {oy} {cz - 14} {cx + 22} {oy + 14} {cz + 24} minecraft:air',
                 f'fill {cx - 22} {oy + 15} {cz - 14} {cx + 22} {oy + 30} {cz + 24} minecraft:air',
                 f'fill {cx - 22} {fy - 3} {cz - 14} {cx + 22} {fy - 1} {cz + 24} minecraft:dirt',
                 f'fill {cx - 22} {fy} {cz - 14} {cx + 22} {fy} {cz + 24} {floor}']
        if callable(ents):
            cmds += ents(cx, oy, cz)
        else:
            cmds += scatter(sc, cx, oy, cz)
            for e, x, z, yaw, nbt in ents:
                tag = 'NoAI:1b,Silent:1b,PersistenceRequired:1b,Invulnerable:1b,Rotation:[%sf,0f]' % yaw
                extra = nbt[1:-1] + ',' if nbt else ''
                cmds.append(f'summon {P}{e} {cx + x:.2f} {oy} {cz + z:.2f} {{{extra}{tag}}}')
        cdx, cdy, cdz, yaw, pitch = cam
        shots.append(f'{name} {cx + cdx + 0.5} {oy + cdy} {cz + cdz + 0.5} {yaw} {pitch}')
    cmds += ['kill @e[type=item]', 'gamemode spectator @a', f'tp @a {ox} {oy + 40} {oz}', 'tag @a add showcased']
    f = fn_dir()
    tag = f'showcased{int(time.time())}'   # tags persist in the save: a fresh one makes every run rebuild
    # chunks named by forceload only load over the next ticks, so build a few seconds later
    loads = [c for c in cmds if c.startswith('forceload')]
    build_cmds = ['kill @e[type=!player]'] + [c for c in cmds if not c.startswith('forceload') and not c.endswith('add showcased')]
    open(os.path.join(f, 'showcase.mcfunction'), 'w').write('\n'.join(loads + [f'tag @a add {tag}', 'schedule function preview:showcase_build 60t']) + '\n')
    open(os.path.join(f, 'showcase_build.mcfunction'), 'w').write('\n'.join(build_cmds) + '\n')
    tick = os.path.join(f, 'tick.mcfunction')
    if not os.path.exists(tick + '.orig'):
        shutil.copy(tick, tick + '.orig')
    open(tick, 'w').write(open(tick + '.orig').read().rstrip('\n') + f'\nexecute if entity @a[tag=!{tag}] run function preview:showcase\n')
    open(SHOTS, 'w').write('# name x y z yaw pitch (written by tools/showcase.py)\n' + '\n'.join(shots) + '\n')
    print(len(shots), 'shots,', len(cmds), 'commands')


def restore():
    f = fn_dir()
    tick = os.path.join(f, 'tick.mcfunction')
    if os.path.exists(tick + '.orig'):
        shutil.move(tick + '.orig', tick)
    print('preview tick restored')


if __name__ == '__main__':
    restore() if '--restore' in sys.argv else build()
