from argparse import ArgumentParser, Namespace
from typing import List, Optional

from .reg_utils import (
    COLORS, CompactDict, create_parser, ensure_output_dir,
    write_json_idempotent
)


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate all full1 cylindrical rod recipes")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for color in COLORS:
        to_write = {
            "type": "minecraft:stonecutting",
            "ingredient": f"minecraft:{color}_concrete",
            "result": {
                "id": f"cntrafficsymbols_0d0:{color}_full1_cylindrical_rod",
                "count": 12
            }
        }
        write_json_idempotent(args.dir, f"{color}_full1_cylindrical_rod.json",
                              to_write, args.dry_run)
        to_write = {
            "type": "minecraft:crafting_shaped",
            "category": "misc",
            "key": CompactDict({
                "R": f"cntrafficsymbols_0d0:{color}_half1_cylindrical_rod"
            }),
            "pattern": [
                "RRR",
                "RRR",
                "RRR"
            ],
            "result": {
                "id":
                f"cntrafficsymbols_0d0:{color}_extended_full1_cylindrical_rod",
                "count": 4
            },
            "show_notification": True
        }
        write_json_idempotent(
            args.dir, f"{color}_extended_full1_cylindrical_rod.json",
            to_write, args.dry_run, compact=True
        )
        to_write = {
            "type": "minecraft:crafting_shaped",
            "category": "misc",
            "key": CompactDict({
                "R": f"cntrafficsymbols_0d0:{color}_half1_cylindrical_rod"
            }),
            "pattern": [
                "RR ",
                "RRR",
                " RR"
            ],
            "result": {
                "id": "cntrafficsymbols_0d0:"
                     f"{color}_retracted_full1_cylindrical_rod",
                "count": 4
            },
            "show_notification": True
        }
        write_json_idempotent(
            args.dir, f"{color}_retracted_full1_cylindrical_rod.json",
            to_write, args.dry_run, compact=True
        )


if __name__ == "__main__":
    main()
