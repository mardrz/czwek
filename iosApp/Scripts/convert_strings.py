#!/usr/bin/env python3
# SPDX-FileCopyrightText: Marcin Drzewiecki
#
# SPDX-License-Identifier: GPL-3.0-or-later

"""Converts the Android string resources into the String Catalogs of the iOS app.

Run without arguments after changing any strings.xml, or with --check to verify that the
catalogs are up to date and that every string key used in Swift and in the shared module exists.

Input: app/src/main/res/values*/strings.xml, and iosApp/Localisation/strings.xml for strings
that only iOS has. The latter are in English only until somebody translates them.

Output, in iosApp/Resources:
- Localizable.xcstrings: plain texts. Every argument becomes a string, such as %1$@, because
  numbers are formatted before they are put into a text. In plurals, argument 1 is the count
  that selects the form, so the arguments of the text itself start from 2.
- Annotated.xcstrings: texts whose parts are spoken in different languages, as
  <s lang="en">...</s> or <s decoration="apply">...</s>.
- InfoPlist.xcstrings: why the app asks for permissions.
"""

import argparse
import json
import re
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parents[2]
ANDROID = ROOT / "app/src/main/res"
IOS_ONLY = ROOT / "iosApp/Localisation/strings.xml"
OUTPUT = ROOT / "iosApp/Resources"
SHARED = ROOT / "shared/src/commonMain/kotlin/xyz/apiote/bimba/czwek/shared"

LOCALES = {
    "en": "values", "en-GB": "values-en-rGB", "en-US": "values-en-rUS", "ar": "values-ar",
    "de": "values-de", "es": "values-es", "et": "values-et", "fr": "values-fr",
    "it": "values-it", "pl": "values-pl", "ru": "values-ru", "ta": "values-ta",
    "tr": "values-tr",
}
"""Localisations that Android ships, by the name used on iOS."""

ANDROID_ONLY = re.compile(
    r"acra_.*|foreground_service_not_allowed|title_activity_.*|icu_format_for_ordinal_stop"
    r"|journey_companion_channel.*|home_fab_description|will_be_applied_on_app_restart"
)
INFO_PLIST = {"NSLocationWhenInUseUsageDescription": ("no_location_message", "location_permission")}
"""The Android string with the translations, and the string for iOS that replaces it in English."""
UNTRANSLATED = "Only on iOS, not translated yet."

Element = ElementTree.Element


def unescape(text: str) -> str:
    """Resolves Android's escapes and quoting, after collapsing white space."""
    text = re.sub(r"\s+", " ", text)
    text = re.sub(r'(?<!\\)"', "", text)
    text = re.sub(r"\\u([0-9a-fA-F]{4})", lambda m: chr(int(m[1], 16)), text)
    return re.sub(r"\\(.)", lambda m: "\n" if m[1] == "n" else m[1], text)


def convert_text(text: str, first_argument: int = 1) -> str:
    """Converts escapes, placeholders, links and tags of a text without child elements."""
    text = re.sub(r"</?annot\w*[^>]*>", "", text)
    text = re.sub(r'<a href="([^"]*)">(.*?)</a>', r"[\2](\1)", text)
    counter = iter(range(1, 100))

    def placeholder(match: re.Match) -> str:
        position = int(match[1]) if match[1] else next(counter)
        return f"%{position + first_argument - 1}$@"

    text = re.sub(r"%(?:(\d+)\$)?[sd]", placeholder, unescape(text))
    return re.sub(r" *\n *", "\n", text)


def segments(element: Element, attributes: dict) -> list[tuple[str, dict]]:
    """Flattens nested annotations into pieces of text with the attributes that apply to them."""
    kept = {k: v for k, v in element.attrib.items() if k in ("lang", "decoration")}
    inner = attributes | kept
    pieces = [(element.text or "", inner)]
    for child in element:
        pieces += segments(child, inner)
        pieces.append((child.tail or "", inner))
    return pieces


def plain(element: Element, first_argument: int = 1) -> str:
    return convert_text("".join(element.itertext()), first_argument).strip(" ")


def annotated(element: Element) -> str | None:
    """The text with a flat <s> tag per piece, or None when nothing in it is annotated."""
    merged: list[tuple[str, dict]] = []
    for text, attributes in segments(element, {}):
        attributes = {k: v for k, v in attributes.items() if k != "name"}
        if merged and merged[-1][1] == attributes:
            merged[-1] = (merged[-1][0] + text, attributes)
        elif text:
            merged.append((text, attributes))
    if not any(attributes for _, attributes in merged):
        return None
    result = ""
    for text, attributes in merged:
        content = escape(convert_text(text))
        tags = "".join(f' {k}="{v}"' for k, v in sorted(attributes.items()))
        result += f"<s{tags}>{content}</s>" if tags else content
    return result


def read(path: Path) -> dict[str, tuple[Element, str]]:
    """Resources by name, each with the comment that stands before it."""
    parser = ElementTree.XMLParser(target=ElementTree.TreeBuilder(insert_comments=True))
    resources, comment = {}, ""
    for element in ElementTree.parse(path, parser).getroot():
        if element.tag is ElementTree.Comment:
            comment = " ".join((element.text or "").split())
            continue
        resources[element.get("name")] = (element, comment)
        comment = ""
    return resources


def unit(value: str) -> dict:
    return {"stringUnit": {"state": "translated", "value": value}}


def plural(element: Element) -> dict:
    """All forms. iOS insists on "other", which some translations rightly lack for whole numbers."""
    forms = {item.get("quantity"): unit(plain(item, first_argument=2)) for item in element}
    forms.setdefault("other", forms.get("many") or list(forms.values())[-1])
    return unit("%#@count@") | {
        "substitutions": {
            "count": {"argNum": 1, "formatSpecifier": "lld", "variations": {"plural": forms}}
        }
    }


def entry(comment: str, localisations: dict) -> dict:
    result = {"comment": comment} if comment else {}
    return result | {"extractionState": "manual", "localizations": localisations}


def catalog(strings: dict) -> str:
    content = {"sourceLanguage": "en", "strings": dict(sorted(strings.items())), "version": "1.0"}
    return json.dumps(content, ensure_ascii=False, indent=2, separators=(",", " : ")) + "\n"


def convert() -> dict[str, str]:
    """Contents of all catalogs by file name."""
    resources = {locale: read(ANDROID / folder / "strings.xml") for locale, folder in LOCALES.items()}
    ios_only = read(IOS_ONLY)
    if clash := ios_only.keys() & resources["en"].keys():
        raise SystemExit(f"Already in the Android strings: {sorted(clash)}")

    texts, annotations, info_plist = {}, {}, {}
    for name, (_, comment) in resources["en"].items():
        if ANDROID_ONLY.fullmatch(name):
            continue
        found = {
            locale: strings[name][0] for locale, strings in resources.items() if name in strings
        }
        texts[name] = entry(comment, {
            locale: plural(e) if e.tag == "plurals" else unit(plain(e)) for locale, e in found.items()
        })
        marked = {locale: annotated(e) for locale, e in found.items() if e.tag != "plurals"}
        if any(marked.values()):
            annotations[name] = entry(comment, {
                locale: unit(marked[locale] or escape(plain(found[locale]))) for locale in marked
            })
    for name, (element, comment) in ios_only.items():
        value = plural(element) if element.tag == "plurals" else unit(plain(element))
        texts[name] = entry(f"{comment} {UNTRANSLATED}".strip(), {"en": value})
    for key, (name, english) in INFO_PLIST.items():
        found = {locale: strings[name][0] for locale, strings in resources.items() if name in strings}
        found |= {locale: ios_only[english][0] for locale in found if locale.split("-")[0] == "en"}
        info_plist[key] = entry(
            ios_only[english][1], {locale: unit(plain(e)) for locale, e in found.items()}
        )
    return {
        "Localizable.xcstrings": catalog(texts),
        "Annotated.xcstrings": catalog(annotations),
        "InfoPlist.xcstrings": catalog(info_plist),
    }


def used_keys() -> dict[str, str]:
    """String keys found in the code, with a file that uses each."""
    swift = re.compile(r'(?:Strings\.(?:text|plural|segments)\(|\b(?:title|label)Key:)\s*"([A-Za-z]\w*)"')
    kotlin = re.compile(r'(?:LocalisedText(?:\.of|\.plural)?|spoken|counted)\(\s*"(\w+)"')
    keys = {}
    for folder, pattern, suffix in (
        (ROOT / "iosApp", swift, "*.swift"), (SHARED, kotlin, "*.kt")
    ):
        for file in folder.rglob(suffix):
            if "UnitTests" in file.parts:
                continue
            for key in pattern.findall(file.read_text()):
                keys.setdefault(key, str(file.relative_to(ROOT)))
    return keys


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="change nothing, fail on differences")
    arguments = parser.parse_args()

    catalogs = convert()
    problems = []
    for name, content in catalogs.items():
        path = OUTPUT / name
        if not arguments.check:
            path.write_text(content)
        elif not path.exists() or path.read_text() != content:
            problems.append(f"{path.relative_to(ROOT)} is out of date, run {Path(__file__).name}")
    known = json.loads(catalogs["Localizable.xcstrings"])["strings"]
    problems += [f"{file}: no string called {key}" for key, file in sorted(used_keys().items())
                 if key not in known]
    print("\n".join(problems) or f"{len(known)} strings, all keys in the code exist")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
