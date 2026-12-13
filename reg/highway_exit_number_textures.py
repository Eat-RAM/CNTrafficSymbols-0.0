from argparse import ArgumentParser, Namespace
from os import path
from typing import List, Optional
from PIL import Image, ImageDraw

from .reg_utils import create_parser, ensure_output_dir


GREEN = (0, 144, 48, 255)
WHITE = (255, 255, 255, 255)
SCALE: float = 2.56  # 256 px per 100 cm


def render_sign(
    total_cm: float, x_off: float, ell_cx: float, ell_a: float
) -> Image.Image:
    w_px = round(total_cm * SCALE)
    h_px = 256
    img = Image.new("RGBA", (w_px, h_px), GREEN)
    draw = ImageDraw.Draw(img)

    m_out = 3.0 * SCALE
    m_in = 6.0 * SCALE
    r_out = 9.0 * SCALE
    r_in = 6.0 * SCALE
    sign_w = (235.0 if total_cm < 250 else 300.0) * SCALE
    x0 = x_off * SCALE

    draw.rounded_rectangle(
        [x0 + m_out, m_out, x0 + sign_w - m_out, h_px - m_out],
        radius=r_out, fill=WHITE
    )
    draw.rounded_rectangle(
        [x0 + m_in, m_in, x0 + sign_w - m_in, h_px - m_in],
        radius=r_in, fill=GREEN
    )

    ex0 = (ell_cx - ell_a) * SCALE
    ex1 = (ell_cx + ell_a) * SCALE
    ey0 = 10.0 * SCALE
    ey1 = 90.0 * SCALE
    draw.ellipse([ex0, ey0, ex1, ey1], fill=WHITE)
    return img


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate highway exit sign textures")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    short_img = render_sign(237.5, 1.25, 159.25, 65.0)
    long_img = render_sign(300.0, 0.0, 190.5, 97.5)

    short_left = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    short_left.paste(short_img.crop((0, 0, 96, 256)), (160, 0))

    slices = (
        ("highway_exit_number_short_middle.png", short_img, (96, 0, 352, 256)),
        ("highway_exit_number_short_right.png", short_img, (352, 0, 608, 256)),
        ("highway_exit_number_long_left.png", long_img, (0, 0, 256, 256)),
        ("highway_exit_number_long_middle.png", long_img, (256, 0, 512, 256)),
        ("highway_exit_number_long_right.png", long_img, (512, 0, 768, 256)),
    )
    if not args.dry_run:
        short_left.save(path.join(args.dir, "highway_exit_number_short_left.png"))
        for fn, src, box in slices:
            src.crop(box).save(path.join(args.dir, fn))


if __name__ == "__main__":
    main()
