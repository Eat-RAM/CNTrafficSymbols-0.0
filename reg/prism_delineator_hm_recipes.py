from argparse import ArgumentParser, Namespace
from typing import List, Optional

from .reg_utils import (
    CompactDict, create_parser, ensure_output_dir, write_json_idempotent
)


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate all prism delineator hm recipes")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for prefix, tag in (
        ("prism_delineator", "prism_delineator_hm"),
        ("prism_delineator_luminous", "prism_delineator_luminous_hm")
    ):
        for i in range(1, 10):
            craft = {
                "type": "minecraft:crafting_shaped",
                "category": "misc",
                "key": {
                    "R": f"cntrafficsymbols_0d0:{prefix}",
                    "S": f"cntrafficsymbols_0d0:highway_{i}hm"
                },
                "pattern": [
                    "RS"
                ],
                "result":
                CompactDict({"id": f"cntrafficsymbols_0d0:{prefix}_{i}hm"}),
                "show_notification": True
            }
            swap = {
                "type": "minecraft:stonecutting",
                "ingredient": f"#cntrafficsymbols_0d0:{tag}",
                "result": {
                    "id": f"cntrafficsymbols_0d0:{prefix}_{i}hm"
                }
            }
            write_json_idempotent(
                args.dir, f"{prefix}_{i}hm.json", craft, args.dry_run,
                compact=True
            )
            write_json_idempotent(
                args.dir, f"{prefix}_{i}hm_swap.json", swap, args.dry_run
            )
    for i in range(1, 10):
        to_write = {
            "type": "minecraft:crafting_shaped",
            "category": "misc",
            "key": {
                "D": f"cntrafficsymbols_0d0:prism_delineator_{i}hm",
                "L": "minecraft:redstone_lamp"
            },
            "pattern": [
                "DDD",
                "DLD",
                "DDD"
            ],
            "result": {
                "id": f"cntrafficsymbols_0d0:prism_delineator_luminous_{i}hm",
                "count": 8
            },
            "show_notification": True
        }
        write_json_idempotent(
            args.dir, f"prism_delineator_luminous_{i}hm_compose.json",
            to_write, args.dry_run
        )


if __name__ == "__main__":
    main()
