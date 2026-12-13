from argparse import ArgumentParser, Namespace
from typing import Any, Dict, List, Optional, Tuple

from .reg_utils import (
    CompactDict, create_parser, ensure_output_dir, write_json_idempotent
)


DIRS: Tuple[Tuple[str, int], ...] = \
(("north", 0), ("east", 90), ("south", 180), ("west", 270))
POS_NAMES: Tuple[str, ...] = (
    "center", "north", "northeast", "east", "southeast", "south",
    "southwest", "west", "northwest"
)
POSTS: Tuple[Tuple[str, str], ...] = (
    ("prism_delineator", "prism_delineator"),
    ("prism_delineator_luminous", "prism_delineator"),
    *((f"prism_delineator_{i}hm", f"prism_delineator_{i}hm")
      for i in range(1, 10)),
    *((f"prism_delineator_luminous_{i}hm", f"prism_delineator_{i}hm")
      for i in range(1, 10))
)


def build_blockstate(model_base: str) -> Dict[str, Any]:
    variants: Dict[str, Any] = {}
    for d, y in DIRS:
        for pos in POS_NAMES:
            model_pos: str
            if pos == "center" or y == 0:
                model_pos = pos
            else:
                steps: int = y // 90
                ring: Tuple[str, ...] = POS_NAMES[1:]
                pos_idx: int = ring.index(pos)
                model_pos = ring[(pos_idx-steps*2) % 8]
            entry: Dict[str, Any] = {
                "model": "cntrafficsymbols_0d0:block/"
                        f"{model_base}_{model_pos}"
            }
            if y != 0:
                entry["y"] = y
            variants[f"facing={d},position={pos}"] = CompactDict(entry)
    return {"variants": variants}


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate prism delineator blockstates")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for block_name, model_base in POSTS:
        write_json_idempotent(
            args.dir, f"{block_name}.json", build_blockstate(model_base),
            args.dry_run, compact=True
        )


if __name__ == "__main__":
    main()
