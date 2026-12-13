import math

from argparse import ArgumentParser, Namespace
from os import path
from typing import List, Optional
from PIL import Image

from .reg_utils import create_parser, ensure_output_dir


WHITE_R = (255, 255, 255, 255)
WHITE = (240, 240, 240, 255)
BLACK = (0, 0, 0, 255)
TAN_22D5: float = math.tan(math.radians(22.5))


def build_base_texture() -> Image.Image:
    img: Image.Image = Image.new("RGBA", (128, 128), WHITE)
    px = img.load()
    assert px is not None

    mid_y: float = 48.0
    half_h: float = 17.0

    for x in range(16):
        yc: float = mid_y - (x - 7.5) * TAN_22D5
        for y in range(128):
            if abs(y - yc) <= half_h:
                px[x, y] = BLACK
        if 6 <= x <= 9:
            for y in range(36, 61):
                px[x, y] = WHITE_R

    yc_high: float = mid_y - 8.0 * TAN_22D5
    for x in range(16, 32):
        for y in range(128):
            if abs(y - yc_high) <= half_h:
                px[x, y] = BLACK

    for x in range(32, 48):
        yc: float = mid_y + (x - 39.5) * TAN_22D5
        for y in range(128):
            if abs(y - yc) <= half_h:
                px[x, y] = BLACK

    yc_low: float = mid_y + 8.0 * TAN_22D5
    for x in range(48, 64):
        for y in range(128):
            if abs(y - yc_low) <= half_h:
                px[x, y] = BLACK

    return img


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = create_parser("Generate delineator post textures")
    parser.add_argument("--texture", required=True, type=str,
                        help="Source block texture directory")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    base: Image.Image = build_base_texture()
    if not args.dry_run:
        base.save(path.join(args.dir, "prism_delineator.png"))

    for i in range(1, 10):
        hm_path: str = path.join(args.texture, f"highway_{i}hm.png")
        hm_img: Image.Image = Image.open(hm_path).convert("RGBA")
        out: Image.Image = base.copy()
        out.paste(hm_img, (0, 5), hm_img)
        if not args.dry_run:
            out.save(path.join(args.dir, f"prism_delineator_{i}hm.png"))


if __name__ == "__main__":
    main()
