from argparse import ArgumentParser, Namespace
from os import path
from typing import List, Optional, Tuple
from PIL import Image, ImageDraw

from .reg_utils import create_parser, ensure_output_dir


GREEN = (0, 144, 48, 255)
WHITE = (255, 255, 255, 255)
SCALE: float = 2.56  # 256 px per 100 cm


def render_base(w_px: int, h_px: int) -> Image.Image:
    img = Image.new("RGBA", (w_px, h_px), GREEN)
    draw = ImageDraw.Draw(img)
    m_out = round(4.0 * SCALE)
    m_in = round(8.0 * SCALE)
    r_out = round(12.0 * SCALE)
    r_in = round(8.0 * SCALE)
    draw.rounded_rectangle(
        [m_out, m_out, w_px - m_out, h_px - m_out],
        radius=r_out, fill=WHITE
    )
    draw.rounded_rectangle(
        [m_in, m_in, w_px - m_in, h_px - m_in],
        radius=r_in, fill=GREEN
    )
    return img


def render_arrow_right() -> Image.Image:
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw.polygon(
        [(18, 12), (52, 12), (52, 46), (42, 36), (42, 22), (28, 22)],
        fill=WHITE
    )
    draw.polygon([(12, 44), (40, 16), (48, 24), (20, 52)], fill=WHITE)
    return img


def all_pieces() -> List[Tuple[str, float, float, float]]:
    out: List[Tuple[str, float, float, float]] = [
        ("green_multifunc_sign_tm", 0, 16, 16),
        ("green_multifunc_sign_tm_h50", 0, 16, 8),
        ("green_multifunc_sign_mm", 0, 16, 16),
        ("green_multifunc_sign_bm", 0, 16, 16),
        ("green_multifunc_sign_ls_tl", 0, 16, 16),
        ("green_multifunc_sign_ls_tl_h50", 0, 16, 8),
        ("green_multifunc_sign_ls_ml", 0, 16, 16),
        ("green_multifunc_sign_ls_bl", 0, 16, 16),
        ("green_multifunc_sign_rs_tr", 0, 16, 16),
        ("green_multifunc_sign_rs_tr_h50", 0, 16, 8),
        ("green_multifunc_sign_rs_mr", 0, 16, 16),
        ("green_multifunc_sign_rs_br", 0, 16, 16),
    ]
    for row, y2 in (("tr", 16), ("tr", 8), ("mr", 16), ("br", 16)):
        h_suf = "_h50" if y2 == 8 else ""
        rs_row = row[0] + "l"
        for w_suf, w16 in (("", 16), ("_w75", 12), ("_w50", 8)):
            out.append((f"green_multifunc_sign_ls_{row}{w_suf}{h_suf}",
                        0, w16, y2))
            out.append((f"green_multifunc_sign_rs_{rs_row}{w_suf}{h_suf}",
                        16 - w16, 16, y2))
    return out


def crop_piece(
    name: str, b100: Image.Image, b50: Image.Image
) -> Image.Image:
    h50 = name.endswith("_h50")
    src = b50 if h50 else b100
    y0, y1 = (0, 128) if h50 else (
        (0, 256) if ("_t" in name) else (
            (512, 768) if ("_b" in name) else (256, 512)
        )
    )
    if "_w75" in name:
        w_px = 192
    elif "_w50" in name:
        w_px = 128
    else:
        w_px = 256

    if "_tm" in name or "_mm" in name or "_bm" in name:
        return src.crop((256, y0, 512, y1))
    is_ls = "_ls_" in name
    is_left_col = name.endswith(("_tl", "_tl_h50", "_ml", "_bl")) or (
        "_tl_w" in name or "_ml_w" in name or "_bl_w" in name
    )
    if is_ls:
        if is_left_col:
            return src.crop((0, y0, 256, y1))
        return src.crop((768 - w_px, y0, 768, y1))
    # rs is horizontal mirror of ls
    if not is_left_col:
        return src.crop((768 - 256, y0, 768, y1))
    return src.crop((0, y0, w_px, y1))


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate green multifunc sign textures")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)
    if args.dry_run:
        return

    b100 = render_base(768, 768)
    b50 = render_base(768, 640)

    for name, x1, x2, y2 in all_pieces():
        piece = crop_piece(name, b100, b50)
        if piece.size != (256, 256):
            canvas = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
            canvas.paste(piece, (round(x1 * 16), 128 if y2 == 8 else 0))
            piece = canvas
        piece.save(path.join(args.dir, f"{name}.png"))

    render_arrow_right().save(
        path.join(args.dir, "interchange_arrow_right.png")
    )


if __name__ == "__main__":
    main()
