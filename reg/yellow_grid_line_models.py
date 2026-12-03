from argparse import ArgumentParser, Namespace
from typing import Any, Dict, Iterable, List, Optional, Tuple, Union

from .reg_utils import (
    CompactDict, CompactList, create_parser, ensure_output_dir,
    write_json_idempotent
)


IntOrFloat = Union[int, float]

TEX: str = "cntrafficsymbols_0d0:block/yellow_floor_line_eighths"


def make_faces(cull_edges: Tuple[str, ...] = ()) -> Dict[str, Any]:
    faces: Dict[str, Any] = {
        "down": CompactDict({
            "uv": [0, 0, 16, 16], "texture": "#this", "cullface": "down"
        }),
        "up": CompactDict({"uv": [0, 0, 16, 16], "texture": "#this"})
    }
    for side in ("north", "south", "west", "east"):
        f: Dict[str, Any] = {"uv": [0, 15.5, 16, 16], "texture": "#this"}
        if side in cull_edges:
            f["cullface"] = side
        faces[side] = CompactDict(f)
    return faces


def make_diag(
    x1: IntOrFloat, z1: IntOrFloat, x2: IntOrFloat, z2: IntOrFloat,
    ox: float, oz: float, angle: IntOrFloat
) -> Dict[str, Any]:
    return {
        "from": CompactList([x1, 0, z1]),
        "to": CompactList([x2, 0.5, z2]),
        "rotation": CompactDict({
            "origin": [ox, 0.0, oz],
            "axis": "y",
            "angle": angle
        }),
        "faces": make_faces()
    }


def make_box(
    x1: IntOrFloat, z1: IntOrFloat, x2: IntOrFloat, z2: IntOrFloat,
    cull_edges: Tuple[str, ...]
) -> Dict[str, Any]:
    return {
        "from": CompactList([x1, 0, z1]),
        "to": CompactList([x2, 0.5, z2]),
        "faces": make_faces(cull_edges)
    }


def wrap_model(elements: Iterable[Dict[str, Any]]) -> Dict[str, Any]:
    return {
        "ambientocclusion": False,
        "textures": CompactDict({"particle": "#this", "this": TEX}),
        "elements": [*elements]
    }


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate yellow grid line block models")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    diag_in1 = make_diag(-3.3137, 7, 19.3137, 9, 8.0, 8.0, -45)
    diag_in2 = make_diag(-3.3137, 7, 19.3137, 9, 8.0, 8.0, 45)
    edge_border = make_box(0, 0, 16, 3, ("north", "west", "east"))
    edge_d1 = make_diag(-4, 15, 16, 17, 16.0, 16.0, -45)
    edge_d2 = make_diag(0, 15, 20, 17, 0.0, 16.0, 45)
    corner_b1 = make_box(0, 0, 3, 16, ("north", "south", "west"))
    corner_b2 = make_box(3, 0, 16, 3, ("north", "east"))
    corner_d1 = make_diag(-3, 15, 16, 17, 16.0, 16.0, -45)
    corner_d2 = make_diag(-0.5, 7, 16.5, 9, 8.0, 8.0, 45)

    models: Dict[str, Dict[str, Any]] = {
        "yellow_grid_line_inner": wrap_model((diag_in1, diag_in2)),
        "yellow_grid_line_edge": wrap_model((edge_border, edge_d1, edge_d2)),
        "yellow_grid_line_corner": wrap_model(
            (corner_b1, corner_b2, corner_d1, corner_d2)
        ),
        "yellow_wide_grid_line_inner": wrap_model((diag_in1,)),
        "yellow_wide_grid_line_edge": wrap_model((edge_border, edge_d1)),
        "yellow_wide_grid_line_edge_flipped": wrap_model(
            (edge_border, edge_d2)
        ),
        "yellow_wide_grid_line_corner1": wrap_model(
            (corner_b1, corner_b2, corner_d2)
        ),
        "yellow_wide_grid_line_corner2": wrap_model(
            (corner_b1, corner_b2, corner_d1)
        ),
    }

    for name, data in models.items():
        write_json_idempotent(
            args.dir, f"{name}.json", data, args.dry_run, compact=True
        )


if __name__ == "__main__":
    main()
