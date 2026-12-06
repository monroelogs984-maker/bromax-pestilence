#!/usr/bin/env python3
"""Hand-painted icons for the 0.11 gear and goodies (vanilla style: tinted outline, light from the
top-left). Uses remaster.py's painters; everything written is appended to tools/handmade.txt.

    python3 tools/gear_icons.py
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from gen_assets import ASSETS, write_json  # noqa: E402
from remaster import ITEMS, HANDMADE, canvas, put, diag, outline, grid, write_png, hexc  # noqa: E402

# shared ramps
STEEL = {'H': '#f0f4f6', 'L': '#c8d0d6', 'M': '#9aa4ac', 'D': '#6e7880'}
GOLD = {'g': '#e8c060', 'G': '#b08830', 'y': '#fff0a8'}
WOOD = {'w': '#8a6440', 'W': '#5e4228'}
BARK = '#4a3c2a'
MOSS = {'M': '#5e6e38', 'm': '#45522a', 'L': '#8aa050', 'h': '#b8d070'}
OUT = '#2a2622'
OUT_GREEN = '#1e2216'


def save(name, img, model=None):
    write_png(os.path.join(ITEMS, f'{name}.png'), img)
    write_json(os.path.join(ASSETS, 'models', 'item', f'{name}.json'), model or {
        'parent': 'minecraft:item/generated', 'textures': {'layer0': f'bromaxpestilence:item/{name}'}})
    return f'textures/item/{name}.png'


def handheld(name, img):
    return save(name, img, {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'bromaxpestilence:item/{name}'}})


def keyed(rows, *keys, outline_colour=OUT):
    key = {'o': outline_colour}
    for k in keys:
        key.update(k)
    return grid(rows, key)


# ---------------------------------------------------------------------------------------------
# Batch 1: materials and the Hallowed arms
# ---------------------------------------------------------------------------------------------

def hallowed_steel():
    return keyed([
        '................',
        '................',
        '................',
        '................',
        '................',
        '...oooooooooo...',
        '..oHHHHHHHHHLo..',
        '..oHLLLLgLLLMo..',
        '..oLLLLgygLLMo..',
        '..oLLLLLgLLLMo..',
        '..oMMMMMMMMMDo..',
        '..oDDDDDDDDDDo..',
        '...oooooooooo...',
        '................',
        '................',
        '................'], STEEL, GOLD)


def blightmass():
    return keyed([
        '................',
        '................',
        '................',
        '.......ooo......',
        '.....ooMLMoo....',
        '....oMLhLMmMo...',
        '...oMLLMMmMbo...',
        '..oMLMMmMbbMmo..',
        '..oMMmMMbbMmMo..',
        '..obbMMmMMMhmo..',
        '..oMbbMMmMLMbo..',
        '...omMhMMmMbbo..',
        '...oobbMmbbmo...',
        '.....oooooooo...',
        '................',
        '................'], MOSS, {'b': BARK}, outline_colour=OUT_GREEN)


def hallowed_falchion():
    img = canvas()
    s = {k: v for k, v in STEEL.items()}

    def blade(t, o):
        low = -2 if t < 5 else -3                  # broadens toward the clipped point
        if t >= 10:
            low = -3 + (t - 9)
        if o < low or o > 1:
            return None
        if t == 0 and o == -1:
            return GOLD['g']                       # a gold cross stamped by the guard
        if o == low:
            return s['H']
        if o == 1:
            return s['D']
        return s['L'] if o < 0 else s['M']
    diag(img, -2, 13, range(-4, 2), blade)
    diag(img, -4, -3, range(-3, 4), lambda t, o: GOLD['g'] if o < 1 else GOLD['G'])
    diag(img, -9, -5, range(-1, 2), lambda t, o: '#7a5432' if o < 0 else '#5a3d22' if o == 0 else '#3e2a18')
    diag(img, -11, -10, range(-1, 2), lambda t, o: GOLD['y'] if o < 0 else GOLD['G'])
    outline(img, OUT)
    return img


def hallowed_morning_star():
    img = canvas()
    # haft, bottom-left to the head
    diag(img, -13, 2, range(-1, 1), lambda t, o: WOOD['w'] if o < 0 else WOOD['W'])
    diag(img, -1, 0, range(-1, 2), lambda t, o: GOLD['g'] if o < 1 else GOLD['G'])       # collar
    cx, cy, r = 10.5, 4.5, 3.1
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if d <= r:
                lit = (x - cx) + (y - cy)
                c = STEEL['H'] if lit < -2.2 else STEEL['L'] if lit < 0 else STEEL['M'] if lit < 2 else STEEL['D']
                put(img, x, y, c)
    for x, y in ((10, 0), (11, 0), (15, 4), (15, 5), (6, 4), (6, 5), (10, 9), (11, 9), (7, 1), (14, 1), (14, 8)):
        put(img, x, y, STEEL['M'] if (x + y) % 2 else STEEL['L'])                           # spikes
    for x in (9, 10, 11, 12):
        put(img, x, 4, GOLD['g'] if x < 11 else GOLD['G'])                                   # a gold band
    outline(img, OUT)
    return img


def hallowed_bill():
    img = canvas()
    diag(img, -14, 3, range(-1, 1), lambda t, o: WOOD['w'] if o < 0 else WOOD['W'])        # long haft
    rows = [
        '...........HL...',
        '..........HLLM..',
        '.........HLLMMD.',
        '.......HHLLMD...',
        '......LLLLMMD...',
        '.......MMgMD....',
        '......gGMMD.....',
        '.....LM..D......',
        '....HD..........']
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != '.':
                put(img, x, y + 1, {**STEEL, **GOLD}[c])
    outline(img, OUT)
    return img


def hallowed_quarrel():
    img = canvas()
    diag(img, -9, 6, range(0, 1), lambda t, o: '#8a6440')                                    # shaft
    diag(img, 7, 10, range(-1, 2), lambda t, o: STEEL['H'] if o < 0 else STEEL['L'] if o == 0 else STEEL['M'])
    diag(img, 11, 12, range(0, 1), lambda t, o: STEEL['L'])                                  # point
    diag(img, 5, 6, range(-1, 2), lambda t, o: GOLD['g'] if o < 1 else GOLD['G'])           # gold binding
    diag(img, -12, -8, range(-2, 3), lambda t, o: '#f4f0e4' if o < 0 else '#d8d0bc' if o < 2 else None)   # white fletching
    outline(img, OUT)
    return img


def batch1():
    # The Hallowed arms moved to 32x (tools/icons32.py); only the materials stay here.
    return [save('hallowed_steel', hallowed_steel()), save('blightmass', blightmass())]


def votive(wax, wax_l, wax_d, deco=None):
    rows = [
        '................', '.......fF.......', '......fYFf......', '......fYYf......', '.......fF.......',
        '.......kk.......', '.....oWWWWo.....', '.....oWLWWDo....', '.....oWLWWDo....', '.....oWLWWDo....',
        '.....oWLWWDo....', '.....oWWWWDo....', '...ooBBBBBBBoo..', '..oBbbbbbbbbbBo.', '...oooooooooo...', '................']
    img = keyed(rows, {'W': wax, 'L': wax_l, 'D': wax_d, 'f': '#e07a1c', 'F': '#f8b840', 'Y': '#fff0a0', 'k': '#2a2622',
                       'B': '#8a8478', 'b': '#5a5650'})
    for x, y, c in deco or ():
        img[y][x] = hexc(c)
    return img


def form_remains():
    return keyed([
        '................', '................', '................', '......oooo......', '....ooAaAaoo....',
        '...oAaaGaaAao...', '..oAaGgaaAaaao..', '..oaaaaRRaaGao..', '.oAaRRRRrRaaao..', '.oaaRrRRRRgGAao.',
        '.oAaaaRRrRaaaao.', '..oaGaaaaaaGao..', '..ooaaAaaaaoo...', '....oooooooo....', '................', '................'],
        {'A': '#5a5450', 'a': '#3e3a36', 'R': '#6e6250', 'r': '#4e4436', 'G': '#6e8a3a', 'g': '#9ab858'}, outline_colour='#1a1816')


def tainted_fish():
    return keyed([
        '................', '................', '................', '..........oo....', '.....ooooooGo...',
        '...ooSSSSSSoGo..', '..oSsSSSGSSoGGo.', '.oEsSSgSSSSSoGo.', '.oSSSSSSSgSSoGo.', '..oMMSSgSSSoGGo.',
        '...ooMMMMMMoGo..', '.....oooooooo...', '................', '................', '................', '................'],
        {'S': '#8a9070', 's': '#a8ae8c', 'M': '#626848', 'G': '#5a6440', 'g': '#5e7a2e', 'E': '#d4d94a'}, outline_colour='#1e2216')


def tainted_rations():
    return keyed([
        '................', '................', '................', '................', '....oooooooo....',
        '...oBBBbBBBBo...', '..oBbBBBgBBBBo..', '..oBBBgggBbBBo..', '..oBBBBgBBBBBo..', '..ocBBBBBBBBco..',
        '..occcccccccco..', '...occcccccco...', '....oooooooo....', '................', '................', '................'],
        {'B': '#a8905a', 'b': '#c4ac74', 'g': '#6e8a3a', 'c': '#7a6440'})


def hallowed_water():
    return keyed([
        '................', '......oooo......', '......oKKo......', '.......oo.......', '......oGGo......',
        '.....oAWWAo.....', '....oAWHWWAo....', '...oAWHWWWWAo...', '...oAWWWWWWAo...', '...oAWWWWWWAo...',
        '...oAAWWWWAAo...', '....oAAAAAAo....', '.....oooooo.....', '................', '................', '................'],
        {'K': '#8a6a43', 'G': '#e8c060', 'A': '#a8c8d4', 'W': '#d8ecf0', 'H': '#ffffff'}, outline_colour='#24323a')


def vinegar_bandage():
    return keyed([
        '................', '................', '................', '.....oooooo.....', '....oWWWWWWo....',
        '...oWHWWWWWLo...', '...oWWwwwwWLo...', '...oWwoooowLo...', '...oWwo..owLo...', '...oWwoooowLo...',
        '...oWWwwwwWLLo..', '....oLLLLLLoLLLo', '.....oooooo.oooo', '................', '................', '................'],
        {'W': '#e8e0c8', 'H': '#fffaee', 'L': '#c4b898', 'w': '#b8a87a'})


def batch2():
    made = []
    made.append(save('tallow_votive', votive('#e8dcb8', '#fff6dc', '#c4b48c')))
    made.append(save('herbal_votive', votive('#a8b480', '#c8d4a0', '#7a8a58', [(8, 8, '#4a6a3a'), (7, 10, '#4a6a3a')])))
    made.append(save('hallowed_votive', votive('#f4f0e4', '#ffffff', '#d0c8b4', [(7, 8, '#c09a48'), (7, 9, '#e8c060'), (8, 9, '#e8c060'), (7, 10, '#c09a48')])))
    made.append(save('form_remains', form_remains()))
    made.append(save('tainted_fish', tainted_fish()))
    made.append(save('tainted_rations', tainted_rations()))
    made.append(save('hallowed_water', hallowed_water()))
    made.append(save('vinegar_bandage', vinegar_bandage()))
    # the Marked effect: a carrion crow in flight
    rows = ['..................', '..................', '..................', '..................',
            '..oo..........oo..', '.oWWoo......ooWWo.', '..oWWWoo..ooWWWo..', '...oWWWWooWWWWo...',
            '....oWWWBBWWWo....', '.....ooBEBBoo.....', '.......oBBo.......', '.......oTTo.......',
            '........oo........', '..................', '..................', '..................', '..................', '..................']
    img = grid(rows, {'o': '#0e0c10', 'W': '#3a3644', 'B': '#2a2632', 'E': '#c8a040', 'T': '#4a4652'}, size=18)
    write_png(os.path.join(ASSETS, 'textures', 'mob_effect', 'marked.png'), img)
    made.append('textures/mob_effect/marked.png')
    return made


BATCHES = [batch1, batch2]

if __name__ == '__main__':
    made = []
    for b in BATCHES:
        made += b()
    existing = open(HANDMADE).read().splitlines()
    with open(HANDMADE, 'a') as f:
        for m in made:
            if m not in existing:
                f.write(m + '\n')
    print('painted:', len(made))
