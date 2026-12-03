from argparse import ArgumentParser, Namespace
from typing import List, Optional, Tuple

from .reg_utils import (
    COLORS, CompactDict, create_parser, ensure_output_dir,
    write_json_idempotent
)


FACE9_FORMS: Tuple[str, ...] = (
    "half1", "extended_half1", "retracted_half1",
    "extended_full1", "retracted_full1"
)

FACE9_POSITIONS: Tuple[str, ...] = (
    "down_center", "down_south", "down_southeast", "down_east",
    "down_northeast", "down_north", "down_northwest", "down_west",
    "down_southwest", "up_center", "up_south", "up_southeast", "up_east",
    "up_northeast", "up_north", "up_northwest", "up_west", "up_southwest",
    "north_center", "north_upper", "north_uppereast", "north_east",
    "north_lowereast", "north_lower", "north_lowerwest", "north_west",
    "north_upperwest"
)

FULL1_POSITIONS: Tuple[str, ...] = (
    "y_center", "y_south", "y_southeast", "y_east", "y_northeast",
    "y_north", "y_northwest", "y_west", "y_southwest",
    "z_center", "z_upper", "z_lower", "z_lowerwest", "z_west", "z_upperwest"
)


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate all cylindrical rod models")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for color in COLORS:
        for form in FACE9_FORMS:
            tex_form: str = "full1" if "full1" in form else "half1"
            for pos in FACE9_POSITIONS:
                to_write = {
                    "parent":
                    f"cntrafficsymbols_0d0:block/{form}_cylindrical_rod_{pos}",
                    "textures": CompactDict({
                        "side": "cntrafficsymbols_0d0:block/"
                               f"{color}_{tex_form}_cylindrical_rod"
                    })
                }
                write_json_idempotent(
                    args.dir, f"{color}_{form}_cylindrical_rod_{pos}.json",
                    to_write, args.dry_run, compact=True
                )
        for pos in FULL1_POSITIONS:
            to_write = {
                "parent":
                f"cntrafficsymbols_0d0:block/full1_cylindrical_rod_{pos}",
                "textures": CompactDict({
                    "side": "cntrafficsymbols_0d0:block/"
                           f"{color}_full1_cylindrical_rod"
                })
            }
            write_json_idempotent(
                args.dir, f"{color}_full1_cylindrical_rod_{pos}.json",
                to_write, args.dry_run, compact=True
            )


if __name__ == "__main__":
    main()
