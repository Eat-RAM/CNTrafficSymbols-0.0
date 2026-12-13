from argparse import ArgumentParser, Namespace
from typing import Dict, Iterable, List, Optional, Tuple

from .multifunc_sign_textures import all_pieces
from .reg_utils import create_parser, ensure_output_dir, write_json_idempotent
from .tag_swap_recipes import resolve_tag_items
from .wideboard_parent_models import IntOrFloat, parent_suffix


BACK: str = "cntrafficsymbols_0d0:block/full_square_backboard"
CUSTOM_PIECES: Dict[str, Tuple[IntOrFloat, IntOrFloat, IntOrFloat]] = \
{name: (x1, x2, y2) for name, x1, x2, y2 in all_pieces()}


def blocks(tags_dir: str) -> Iterable[str]:
    for item in resolve_tag_items(tags_dir, "wideboard"):
        yield item.split(":", maxsplit=1)[-1]


def make_child_model(
    name: str, x1: IntOrFloat, x2: IntOrFloat, y2: IntOrFloat, mode: str
) -> Dict[str, object]:
    suf: str = parent_suffix(x1, x2, y2)
    tex: Dict[str, str] = {
        "front": f"cntrafficsymbols_0d0:block/{name}",
        "side": BACK
    }
    if mode != "double" or (x1 != 0 or x2 != 16):
        tex["back"] = BACK
    return {
        "parent": f"cntrafficsymbols_0d0:block/wideboard_{mode}{suf}",
        "textures": tex
    }


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = create_parser("Generate all wideboard models")
    parser.add_argument("--tags-dir", required=True, type=str,
                        help="Directory containing tags")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for block in blocks(args.tags_dir):
        if block == "highway_exit_number_short_left":
            continue
        x1, x2, y2 = CUSTOM_PIECES.get(block, (0, 16, 16))
        for mode in ("standing", "wall", "double"):
            write_json_idempotent(
                args.dir, f"{block}_{mode}.json",
                make_child_model(block, x1, x2, y2, mode), args.dry_run
            )


if __name__ == "__main__":
    main()
