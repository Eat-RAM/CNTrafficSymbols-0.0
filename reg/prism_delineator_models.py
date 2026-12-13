from argparse import ArgumentParser, Namespace
from typing import Any, Dict, List, Optional, Tuple

from .reg_utils import (
    CompactDict, CompactList, create_parser, ensure_output_dir,
    write_json_idempotent
)


POSITIONS: Tuple[Tuple[str, float, float], ...] = (
    ("center", 8.0, 8.0), ("north", 8.0, 2.0), ("northeast", 14.0, 2.0),
    ("east", 14.0, 8.0), ("southeast", 14.0, 14.0), ("south", 8.0, 14.0),
    ("southwest", 2.0, 14.0), ("west", 2.0, 8.0), ("northwest", 2.0, 2.0)
)

TEX: str = "cntrafficsymbols_0d0:block/prism_delineator"


def white_faces(cull_down: bool = False) -> Dict[str, Any]:
    faces: Dict[str, Any] = {}
    for side in ("down", "up", "north", "south", "west", "east"):
        f: Dict[str, Any] = \
        CompactDict({"uv": [8, 0, 9.5, 2], "texture": "#this"})
        if side == "down" and cull_down:
            f["cullface"] = "down"
        faces[side] = f
    return faces


def build_model(cx: float, cz: float) -> Dict[str, Any]:
    x1: float = cx - 0.75
    x2: float = cx + 0.75
    z1: float = cz - 1.0
    z2: float = cz + 1.0
    elements: List[Dict[str, Any]] = [
        {
            "from": CompactList([x1, 0.0, z1]),
            "to": CompactList([x2, 16.25, z2]),
            "faces": {
                "down": CompactDict({
                    "uv": [8, 0, 9.5, 2], "texture": "#this",
                    "cullface": "down"
                }),
                "west": CompactDict({"uv": [0, 0, 2, 16], "texture": "#this"}),
                "south":
                CompactDict({"uv": [2, 0, 3.5, 16], "texture": "#this"}),
                "east": CompactDict({"uv": [4, 0, 6, 16], "texture": "#this"}),
                "north":
                CompactDict({"uv": [6, 0, 7.5, 16], "texture": "#this"})
            }
        },
        {
            "from": CompactList([x1, 15.77, z1]),
            "to": CompactList([x2, 16.25, round(z1 + 1.9599, 4)]),
            "rotation": CompactDict({
                "origin": [cx, 16.25, z1],
                "axis": "x",
                "angle": -22.5
            }),
            "faces": white_faces()
        },
        {
            "from": CompactList([x1, 16.53, round(z1 + 1.8107, 4)]),
            "to": CompactList([x2, 17.0, z2]),
            "faces": white_faces()
        },
        {
            "from": CompactList([x1, 16.0, round(z1 + 0.85, 4)]),
            "to": CompactList([x2, 16.54, z2]),
            "faces": white_faces()
        }
    ]
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": "#this", "this": TEX},
        "elements": elements
    }


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = create_parser("Generate prism delineator models")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    for name, cx, cz in POSITIONS:
        write_json_idempotent(
            args.dir, f"prism_delineator_{name}.json", build_model(cx, cz),
            args.dry_run, compact=True
        )
        for i in range(1, 10):
            tex = f"cntrafficsymbols_0d0:block/prism_delineator_{i}hm"
            child = {
                "parent":
                f"cntrafficsymbols_0d0:block/prism_delineator_{name}",
                "textures": {"particle": "#this", "this": tex}
            }
            write_json_idempotent(
                args.dir, f"prism_delineator_{i}hm_{name}.json", child,
                args.dry_run, compact=True
            )


if __name__ == "__main__":
    main()
