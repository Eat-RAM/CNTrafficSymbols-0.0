from argparse import ArgumentParser, Namespace
from typing import List, Optional

from .reg_utils import create_parser, ensure_output_dir, write_json_idempotent
from .wideboard_models import make_child_model


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate highway exit short left models")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    name: str = "highway_exit_number_short_left"
    for mode in ("standing", "wall", "double"):
        write_json_idempotent(
            args.dir, f"{name}_{mode}.json",
            make_child_model(name, 10, 16, 16, mode), args.dry_run
        )


if __name__ == "__main__":
    main()
