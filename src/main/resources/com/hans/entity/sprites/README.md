# Fighting-game sprites (2 characters, 20 PNGs)

Pure pixel art, transparent PNG (RGBA, alpha is only 0 or 255), no anti-aliasing.
Character 1 uses the 17-colour palette of reference 1; character 2 uses only hot pink (255,0,96) and black from reference 2.

## Conventions
- Everything faces RIGHT (toward the opponent).
- `right_*` = lead hand/foot (screen-right, used for jab/hook/kick). `left_*` = rear (screen-left).
- Body parts are cropped to their own size:
  rage_head 32x32, torso 30x24, hands 14x14, feet 18x10.
- All attack/death frames share one canvas: **96 x 80 px**, feet baseline at y = 76, so frames swap with no jitter.
  Draw them at the same (x, y) on screen.

## Assembling the body parts yourself (guard stance, top-left corners on the 96x80 canvas)
| part        | x  | y  |
|-------------|----|----|
| left_foot   | 17 | 66 |
| right_foot  | 41 | 66 |
| torso       | 23 | 40 |
| rage_head   | 22 | 11 | (draw after the torso; it overlaps the top 3 rows)
| left_hand   | 26 | 40 |
| right_hand  | 50 | 40 |

## Java
    BufferedImage img = ImageIO.read(new File("sprites/character_1/attacks/jab.png"));
    // or: new ImageIcon("sprites/character_1/attacks/jab.png")
Scale up with nearest-neighbour (e.g. `RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR`) to keep edges crisp.
