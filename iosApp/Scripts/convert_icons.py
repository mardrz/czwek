#!/usr/bin/env python3
# SPDX-FileCopyrightText: Marcin Drzewiecki
#
# SPDX-License-Identifier: GPL-3.0-or-later

"""Converts Android's vector drawables into SVG image sets of the iOS asset catalog.

Image names stay the same as on Android, because the shared module refers to icons by them.
The licence comment of each drawable moves to its SVG. Drawables with one colour become
template images, which take the colour of the text around them; others keep their colours.

Run with: uv run --with cairosvg iosApp/Scripts/convert_icons.py
"""

import json
import re
import xml.etree.ElementTree as ElementTree
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DRAWABLES = ROOT / "app/src/main/res/drawable"
CATALOG = ROOT / "iosApp/Resources/Assets.xcassets"
EXTRA = [ROOT / "app/src/main/res/drawable-anydpi-v24/no_companion.xml"]
UNUSED = {"ic_account_box", "ic_favorite", "ic_home", "ic_launcher_foreground", "ic_launcher_foreground_mono"}
ICON_BACKGROUND = "#2F2F37"

ANDROID = "{http://schemas.android.com/apk/res/android}"
ATTRIBUTES = {
    "pathData": "d", "fillAlpha": "fill-opacity", "strokeAlpha": "stroke-opacity",
    "strokeWidth": "stroke-width", "strokeLineCap": "stroke-linecap",
    "strokeLineJoin": "stroke-linejoin",
}
LIGHT = {"?attr/colorPrimary": "#0c6780", "?attr/colorOnSurface": "#181c20", "?attr/colorSurface": "#f7f9ff"}
DARK = {"?attr/colorPrimary": "#89d0ed", "?attr/colorOnSurface": "#e0e2e8", "?attr/colorSurface": "#101418"}
"""The app's palette, for drawables that mix theme colours."""


def colour(value: str | None, theme: dict[str, str]) -> str:
    if value is None:
        return "none"
    if value in theme:
        return theme[value]
    if value == "@android:color/white":
        return "#ffffff"
    digits = value.removeprefix("#")
    if len(digits) == 8:
        return "none" if digits[:2] == "00" else f"#{digits[2:]}"
    if len(digits) in (3, 6):
        return value
    raise SystemExit(f"Unknown colour {value}")


def shapes(element: ElementTree.Element, colours: set[str], theme: dict[str, str]) -> str:
    """SVG elements for everything inside a vector or a group, collecting the colours in use."""
    result = ""
    for child in element:
        get = lambda name, default=None: child.get(ANDROID + name, default)
        if child.tag == "group":
            move = f"translate({get('translateX', 0)} {get('translateY', 0)})"
            size = f"scale({get('scaleX', 1)} {get('scaleY', 1)})"
            result += f'<g transform="{move} {size}">{shapes(child, colours, theme)}</g>\n'
        elif child.tag == "path":
            paint = {"fill": colour(get("fillColor"), theme), "stroke": colour(get("strokeColor"), theme)}
            colours |= set(paint.values()) - {"none"}
            if paint["stroke"] == "none":
                del paint["stroke"]
            paint |= {svg: " ".join(get(name).split()) for name, svg in ATTRIBUTES.items()
                      if get(name) and ("stroke" in paint or not name.startswith("stroke"))}
            result += "<path " + " ".join(f'{k}="{v}"' for k, v in paint.items()) + "/>\n"
        else:
            raise SystemExit(f"Unsupported element {child.tag}")
    return result


def convert(path: Path, theme: dict[str, str]) -> tuple[str, bool]:
    """The drawable as SVG, and whether it has a single colour."""
    source = path.read_text()
    vector = ElementTree.fromstring(source)
    width, height = (vector.get(ANDROID + k).removesuffix("dp") for k in ("width", "height"))
    view = " ".join(vector.get(ANDROID + k) for k in ("viewportWidth", "viewportHeight"))
    colours: set[str] = set()
    content = shapes(vector, colours, theme)
    licence = re.search(r"<!--.*?-->", source, re.DOTALL)
    if not licence or "SPDX-License-Identifier" not in licence[0]:
        raise SystemExit(f"{path.name}: no licence")
    svg = (f'{licence[0]}\n<svg xmlns="http://www.w3.org/2000/svg" width="{width}" '
           f'height="{height}" viewBox="0 0 {view}">\n{content}</svg>\n')
    return svg, len(colours) == 1


def write_json(path: Path, content: dict) -> None:
    path.write_text(json.dumps(content | {"info": {"author": "xcode", "version": 1}}, indent=2) + "\n")


def write_icon(path: Path) -> None:
    svg, is_template = convert(path, LIGHT)
    dark, _ = convert(path, DARK)
    folder = CATALOG / f"{path.stem}.imageset"
    folder.mkdir(parents=True, exist_ok=True)
    (folder / f"{path.stem}.svg").write_text(svg)
    images = [{"filename": f"{path.stem}.svg", "idiom": "universal"}]
    if dark != svg and not is_template:
        (folder / f"{path.stem}-dark.svg").write_text(dark)
        images.append({
            "appearances": [{"appearance": "luminosity", "value": "dark"}],
            "filename": f"{path.stem}-dark.svg", "idiom": "universal",
        })
    write_json(folder / "Contents.json", {
        "images": images,
        "properties": {
            "preserves-vector-representation": True,
            "template-rendering-intent": "template" if is_template else "original",
        },
    })


def write_app_icon() -> None:
    """The launcher icon without its rounded background, because iOS adds its own corners."""
    import cairosvg

    svg, _ = convert(DRAWABLES / "ic_launcher_foreground.xml", LIGHT)
    background = f'<rect x="-10" y="-10" width="60" height="60" fill="{ICON_BACKGROUND}"/>'
    svg = re.sub(rf'<path fill="{ICON_BACKGROUND}".*?/>', background, svg, count=1, flags=re.IGNORECASE)
    svg = svg.replace('viewBox="0 0 40 40"', 'viewBox="6 6 28 28"')
    folder = CATALOG / "AppIcon.appiconset"
    folder.mkdir(parents=True, exist_ok=True)
    cairosvg.svg2png(svg.encode(), write_to=str(folder / "AppIcon.png"), output_width=1024, output_height=1024)
    write_json(folder / "Contents.json", {
        "images": [{"filename": "AppIcon.png", "idiom": "universal", "platform": "ios", "size": "1024x1024"}]
    })


def main() -> None:
    CATALOG.mkdir(parents=True, exist_ok=True)
    write_json(CATALOG / "Contents.json", {})
    drawables = [p for p in sorted(DRAWABLES.glob("*.xml")) if p.stem not in UNUSED] + EXTRA
    for path in drawables:
        write_icon(path)
    write_app_icon()
    print(f"{len(drawables)} icons")


if __name__ == "__main__":
    main()
