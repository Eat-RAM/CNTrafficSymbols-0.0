from argparse import ArgumentParser, Namespace
from typing import Any, Dict, List, Optional, Tuple, Set, Union

from .multifunc_sign_textures import all_pieces
from .reg_utils import (
    CompactDict, CompactList, create_parser, ensure_output_dir,
    write_json_idempotent
)


IntOrFloat = Union[int, float]


def parent_suffix(x1: IntOrFloat, x2: IntOrFloat, y2: IntOrFloat) -> str:
    w_suf: str = ""
    if x1 == 0 and x2 < 16:
        w_suf = f"_lw{round(x2 * 62.5)}"
    elif x1 > 0 and x2 == 16:
        w_suf = f"_rw{round((16 - x1) * 62.5)}"
    h_suf: str = f"_dh{round(y2 * 62.5)}" if y2 < 16 else ""
    return w_suf + h_suf


def make_elem(
    x1: IntOrFloat, y2: IntOrFloat, z1: IntOrFloat, x2: IntOrFloat,
    z2: IntOrFloat, south_front: bool, north_front: bool, is_wall: bool
) -> Dict[str, Any]:
    s_tex: str = "#front" if south_front else "#back"
    n_tex: str = "#front" if north_front else "#back"
    back_uv: List[IntOrFloat] = [0, 0, 16, 16]
    faces: Dict[str, Any] = {
        "down": CompactDict({
            "uv": [x1, 8 if is_wall else z1, x2, 8+z2-z1 if is_wall else z2],
            "texture": "#side", "cullface": "down"
        }),
        "up": CompactDict({
            "uv": [x1, 8 if is_wall else z1, x2, 8+z2-z1 if is_wall else z2],
            "texture": "#side", **({"cullface": "up"} if y2 == 16 else {})
        }),
        "north": CompactDict({
            "uv": [16-x2, 16-y2, 16-x1, 16] if north_front else back_uv,
            "texture": n_tex, **({"cullface": "north"} if is_wall else {})
        }),
        "south": CompactDict({
            "uv": [x1, 16-y2, x2, 16] if south_front else back_uv,
            "texture": s_tex
        }),
        "west": CompactDict({
            "uv": [8 if is_wall else z1, 0, 8+z2-z1 if is_wall else z2, y2],
            "texture": "#side"
        }),
        "east": CompactDict({
            "uv": [8 if is_wall else z1, 0, 8+z2-z1 if is_wall else z2, y2],
            "texture": "#side"
        })
    }
    if x1 == 0:
        faces["west"]["cullface"] = "west"
    if x2 == 16:
        faces["east"]["cullface"] = "east"
    return {
        "from": CompactList([x1, 0, z1]),
        "to": CompactList([x2, y2, z2]),
        "faces": faces
    }


def make_parent_model(
    x1: IntOrFloat, x2: IntOrFloat, y2: IntOrFloat, mode: str
) -> Dict[str, Any]:
    if mode == "standing":
        elems = [make_elem(x1, y2, 8, x2, 9, True, False, False)]
    elif mode == "wall":
        elems = [make_elem(x1, y2, 0, x2, 1, True, False, True)]
    elif x1 == 0 and x2 == 16:
        elems = [make_elem(0, y2, 7, 16, 9, True, True, False)]
    else:
        elems = [
            make_elem(x1, y2, 8, x2, 9, True, False, False),
            make_elem(16 - x2, y2, 7, 16 - x1, 8, False, True, False)
        ]
    return {
        "parent": "minecraft:block/block",
        "textures": CompactDict({"particle": "#front"}),
        "elements": elems
    }


def main(argv: Optional[List[str]] = None) -> None:
    parser: ArgumentParser = \
    create_parser("Generate wideboard parent models")
    args: Namespace = parser.parse_args(argv)
    ensure_output_dir(args.dir, args.dry_run)

    specs: List[Tuple[IntOrFloat, IntOrFloat, IntOrFloat]] = [(10, 16, 16)]
    seen: Set[Tuple[IntOrFloat, IntOrFloat, IntOrFloat]] = {(10, 16, 16)}
    for _, x1, x2, y2 in all_pieces():
        spec = (x1, x2, y2)
        if spec not in seen:
            seen.add(spec)
            specs.append(spec)

    for x1, x2, y2 in specs:
        suf = parent_suffix(x1, x2, y2)
        for mode in ("standing", "wall", "double"):
            write_json_idempotent(
                args.dir, f"wideboard_{mode}{suf}.json",
                make_parent_model(x1, x2, y2, mode), args.dry_run, compact=True
            )


if __name__ == "__main__":
    main()
