"""Generates a rainbow-gradient replacement texture for the Ender Dragon.

The vanilla dragon.png (in textures/entity/enderdragon/) is a 256x256
UV-mapped skin. We don't touch or copy any original Mojang artwork here -
we simply draw our own diagonal rainbow gradient at the same resolution,
which the game will map onto the dragon's model via the existing (vanilla)
UV coordinates.
"""
import colorsys
from PIL import Image

SIZE = 256

img = Image.new("RGBA", (SIZE, SIZE))
pixels = img.load()

for y in range(SIZE):
    for x in range(SIZE):
        # diagonal hue sweep for a smooth rainbow across the whole skin
        hue = ((x + y) / (SIZE * 2)) % 1.0
        r, g, b = colorsys.hsv_to_rgb(hue, 0.85, 1.0)
        pixels[x, y] = (int(r * 255), int(g * 255), int(b * 255), 255)

out_path = "resourcepack/assets/minecraft/textures/entity/enderdragon/dragon.png"
img.save(out_path)
print("saved", out_path, img.size)
