from argparse import ArgumentParser, Namespace
from typing import List, Optional

from .reg_utils import (
    CompactDict, create_parser, ensure_output_dir, write_json_idempotent
)


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate yellow grid line blockstates")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    inner = {
        "variants": {
            "": CompactDict({
                "model": "cntrafficsymbols_0d0:block/yellow_grid_line_inner"
            })
        }
    }
    edge = {
        "variants": {
            f"facing={d}": CompactDict({
                "model": "cntrafficsymbols_0d0:block/yellow_grid_line_edge",
                **({"y": y} if y else {})
            }) for d, y in (
                ("north", 0), ("east", 90), ("south", 180), ("west", 270)
            )
        }
    }
    wide_inner = {
        "variants": {
            "rotation=q13": CompactDict({
                "model":
                "cntrafficsymbols_0d0:block/yellow_wide_grid_line_inner"
            }),
            "rotation=q24": CompactDict({
                "model":
                "cntrafficsymbols_0d0:block/yellow_wide_grid_line_inner",
                "y": 90
            })
        }
    }
    wide_edge = {
        "variants": {
            f"facing={d},rotation={q}": CompactDict({
                "model": "cntrafficsymbols_0d0:block/yellow_wide_grid_line_"
                        f"edge{'_flipped' if (q=='q24')==(not y%180) else ''}",
                **({"y": y} if y else {})
            }) for d, y in (
                ("north", 0), ("east", 90), ("south", 180), ("west", 270)
            ) for q in ("q13", "q24")
        }
    }

    write_json_idempotent(
        args.dir, "yellow_grid_line_inner.json", inner, args.dry_run,
        compact=True
    )
    write_json_idempotent(
        args.dir, "yellow_grid_line_edge.json", edge, args.dry_run,
        compact=True
    )
    write_json_idempotent(
        args.dir, "yellow_wide_grid_line_inner.json", wide_inner,
        args.dry_run, compact=True
    )
    write_json_idempotent(
        args.dir, "yellow_wide_grid_line_edge.json", wide_edge,
        args.dry_run, compact=True
    )

    for block_name in (
        "yellow_grid_line_corner",
        "yellow_wide_grid_line_corner1", "yellow_wide_grid_line_corner2"
    ):
        corner_data = {
            "variants": {
                f"corner={c}": CompactDict({
                    "model": f"cntrafficsymbols_0d0:block/{block_name}",
                    **({"y": y} if y else {})
                }) for c, y in (
                    ("northwest", 0), ("northeast", 90),
                    ("southeast", 180), ("southwest", 270)
                )
            }
        }
        write_json_idempotent(
            args.dir, f"{block_name}.json", corner_data, args.dry_run,
            compact=True
        )


if __name__ == "__main__":
    main()
