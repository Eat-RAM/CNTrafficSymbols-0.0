from argparse import ArgumentParser, Namespace
from typing import List, Optional, Tuple

from .reg_utils import create_parser, ensure_output_dir, write_json_idempotent
from .thin_45_floor_line_item_models import DISPLAY


ITEMS: Tuple[str, ...] = (
    "yellow_grid_line_inner",
    "yellow_grid_line_edge",
    "yellow_grid_line_corner",
    "yellow_wide_grid_line_inner",
    "yellow_wide_grid_line_edge",
    "yellow_wide_grid_line_corner1",
    "yellow_wide_grid_line_corner2"
)


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate yellow grid line item models")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for name in ITEMS:
        to_write = {
            "parent": f"cntrafficsymbols_0d0:block/{name}",
            "gui_light": "front",
            "display": DISPLAY
        }
        write_json_idempotent(
            args.dir, f"{name}.json", to_write, args.dry_run, compact=True
        )


if __name__ == "__main__":
    main()
