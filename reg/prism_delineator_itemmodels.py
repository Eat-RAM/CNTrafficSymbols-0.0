from argparse import ArgumentParser, Namespace
from typing import List, Optional, Tuple

from .reg_utils import create_parser, ensure_output_dir, write_json_idempotent


POSTS: Tuple[Tuple[str, str], ...] = (
    ("prism_delineator", "prism_delineator"),
    ("prism_delineator_luminous", "prism_delineator"),
    *((f"prism_delineator_{i}hm", f"prism_delineator_{i}hm")
      for i in range(1, 10)),
    *((f"prism_delineator_luminous_{i}hm", f"prism_delineator_{i}hm")
      for i in range(1, 10))
)


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate prism delineator item definitions")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for item_name, model_base in POSTS:
        to_write = {
            "model": {
                "type": "minecraft:model",
                "model": f"cntrafficsymbols_0d0:block/{model_base}_center"
            }
        }
        write_json_idempotent(
            args.dir, f"{item_name}.json", to_write, args.dry_run
        )


if __name__ == "__main__":
    main()
