from argparse import ArgumentParser, Namespace
from typing import Dict, List, Optional, Tuple

from .reg_utils import create_parser, ensure_output_dir, write_json_idempotent
from .tag_swap_recipes import resolve_tag_items


COLORS: Dict[str, Tuple[str, Dict[str, int]]] = {
    "green": ("lime", {
        "_1000x1000": 8, "_750x1000": 10, "_500x1000": 16, "_375x1000": 21,
        "_1000x500": 16, "_750x500": 21, "_500x500": 32
    }),
    "yellow": ("yellow", {"": 8})
}


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = create_parser("Generate all wideboard recipes")
    parser.add_argument("--tags-dir", required=True, type=str,
                        help="Directory containing tags")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for board_color, ing_spec in COLORS.items():
        base_tag_name: str = board_color + "_wideboard"
        ing_color: str = ing_spec[0]
        for suff, count in ing_spec[1].items():
            tag_name: str = base_tag_name + suff
            for block in resolve_tag_items(args.tags_dir, tag_name):
                craft = {
                    "type": "minecraft:stonecutting",
                    "ingredient": f"minecraft:{ing_color}_concrete",
                    "result": {
                        "id": f"cntrafficsymbols_0d0:{block}",
                        "count": count
                    }
                }
                write_json_idempotent(
                    args.dir, f"{block}.json", craft, args.dry_run
                )


if __name__ == "__main__":
    main()
