#!/usr/bin/env python3
# SPDX-FileCopyrightText: Marcin Drzewiecki
#
# SPDX-License-Identifier: GPL-3.0-or-later

"""Records the responses that the mock server of the iOS tests replays.

Run with the time to ask for, a weekday noon within the current timetable:
    iosApp/Scripts/record_fixtures.py 2027-01-04T10:58:00Z

The responses are cut down to what the app needs. As the recorded stop has no live data, some
departures are changed to cover a delay, a cancellation and a change of platform. MockServer
moves all times, so that the recorded moment becomes the present.
"""

import json
import struct
import sys
import urllib.parse
import urllib.request
import zlib
from datetime import datetime, timedelta
from pathlib import Path

SERVER = "https://api.transitous.org"
OUTPUT = Path(__file__).resolve().parents[1] / "TestSupport/Fixtures"
STOP = "pl-Poznań_5"
STOP_AREA = {"min": "52.404,16.925", "max": "52.414,16.905"}
DESTINATION = "52.4560,16.9300"
LINE = ("16", "TRAM", "52.410336,16.914349")
DROPPED = {"alternatives", "importance", "agencyFareUrl", "routeUrl", "communicationPeriod"}
"""Fields to leave out. They must be optional in the MOTIS specification, or nothing decodes."""

EMPTIED = {"debugOutput", "requestParameters"}
"""Large fields that the specification requires but the app does not read."""


def fetch(path: str, **parameters) -> object:
    query = urllib.parse.urlencode({"language": "en"} | parameters)
    request = urllib.request.Request(
        f"{SERVER}{path}?{query}", headers={"User-Agent": "bimba-ios-fixtures"}
    )
    with urllib.request.urlopen(request, timeout=90) as response:
        return json.load(response)


def trimmed(value: object) -> object:
    if isinstance(value, dict):
        return {k: {} if k in EMPTIED else trimmed(v) for k, v in value.items() if k not in DROPPED}
    return [trimmed(v) for v in value] if isinstance(value, list) else value


def save(name: str, content: object, is_recorded: bool = True) -> None:
    text = json.dumps(trimmed(content) if is_recorded else content, ensure_ascii=False, separators=(",", ":"))
    (OUTPUT / name).write_text(text + "\n")
    print(f"{name}: {len(text.encode())} bytes")


def delay(call: dict, minutes: int) -> None:
    for key in ("arrival", "departure"):
        if key in call:
            time = datetime.fromisoformat(call[key]) + timedelta(minutes=minutes)
            call[key] = time.strftime("%Y-%m-%dT%H:%M:%SZ")


def record_departures(time: str) -> None:
    board = fetch("/api/v6/stoptimes", stopId=STOP, n=12, time=time)
    calls = board["stopTimes"]
    calls[1]["realTime"] = calls[3]["realTime"] = True
    delay(calls[3]["place"], 2)
    calls[3]["place"] |= {"track": "2", "scheduledTrack": "1"}
    calls[4]["cancelled"] = calls[4]["place"]["cancelled"] = True
    save("stoptimes.json", board)


def record_journeys(time: str) -> None:
    plan = fetch("/api/v6/plan", fromPlace=STOP, toPlace=DESTINATION, detailedLegs="true", time=time)
    plan["itineraries"] = [i for i in plan["itineraries"] if i["transfers"] > 0][:2]
    save("plan.json", plan)
    save("plan-disrupted.json", disrupt(plan))
    transit = next(leg for leg in plan["itineraries"][0]["legs"] if "tripId" in leg)
    save("trip.json", fetch("/api/v6/trip", tripId=transit["tripId"]))


def disrupt(plan: dict) -> dict:
    """The same journeys with everything that can go wrong, under other IDs."""
    plan = json.loads(json.dumps(plan))
    for index, journey in enumerate(plan["itineraries"]):
        journey["id"] = f"disrupted-{index}"
    first, second = plan["itineraries"]
    tram = first["legs"][0]
    tram["realTime"] = True
    for call in (tram["from"], *tram["intermediateStops"], tram["to"]):
        delay(call, 2)
        call["departureTimestampReason"] = call["arrivalTimestampReason"] = "PREDICTED"
    tram["startTime"] = first["startTime"] = tram["from"]["departure"]
    tram["endTime"] = tram["to"]["arrival"]
    tram["from"] |= {"track": "2", "scheduledTrack": "1"}
    tram["to"] |= {"track": "4", "scheduledTrack": "4"}
    tram["intermediateStops"][0] |= {"pickupType": "NOT_ALLOWED", "dropoffType": "NOT_ALLOWED"}
    tram["intermediateStops"][1]["cancelled"] = True
    waiting = tram["intermediateStops"][2]
    waiting["departure"] = (
        datetime.fromisoformat(waiting["departure"]) + timedelta(minutes=1)
    ).strftime("%Y-%m-%dT%H:%M:%SZ")
    tram["alerts"] = [
        {"headerText": "Track works", "url": "https://example.com/works", "descriptionText":
         "Trams run every 20 minutes until the end of the month. Allow more time for changes."},
        {"headerText": "Lifts out of order", "descriptionText": ""},
    ]
    first["legs"][2]["scheduled"] = False
    second["legs"][0]["cancelled"] = True
    return plan


def record_line() -> None:
    """The longest variant of the line in each direction."""
    line, mode, place = LINE
    latitude, longitude = map(float, place.split(","))
    routes = fetch(
        "/api/experimental/map/routes", zoom=20,
        min=f"{latitude - 0.0001},{longitude + 0.0001}", max=f"{latitude + 0.0001},{longitude - 0.0001}",
    )
    variants = [route | {"segments": []} for route in routes["routes"]
                if route["mode"] == mode and any(r["id"] == line for r in route["transitRoutes"])]
    chosen = {}
    for route in sorted(variants, key=lambda route: -route["numStops"]):
        details = fetch("/api/experimental/map/route-details", routeIdx=route["routeIdx"])
        names = [stop["name"] for stop in details["stops"]]
        if not any(len(set(zip(names, names[1:])) & set(zip(other, other[1:]))) for other in chosen):
            chosen[tuple(names)] = route
            save(f"route-details-{route['routeIdx']}.json", details)
    save("routes.json", routes | {"routes": list(chosen.values()), "polylines": [], "stops": []})


def write_tile() -> None:
    """A plain map tile with a grid of streets, drawn here to avoid copying real map data."""
    size = 256

    def pixel(x: int, y: int) -> bytes:
        is_street = x % 64 < 5 or y % 64 < 5
        is_park = 69 <= x < 128 and 133 <= y < 192
        return b"\xff\xff\xff" if is_street else b"\xcf\xe8\xc4" if is_park else b"\xee\xea\xe2"

    rows = b"".join(b"\0" + b"".join(pixel(x, y) for x in range(size)) for y in range(size))

    def chunk(kind: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    header = struct.pack(">IIBBBBB", size, size, 8, 2, 0, 0, 0)
    (OUTPUT / "tile.png").write_bytes(
        b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(rows, 9))
        + chunk(b"IEND", b"")
    )


def write_style(name: str, background: str, opacity: float) -> None:
    save(name, {
        "version": 8, "name": "Mock",
        "sources": {"tiles": {
            "type": "raster", "tiles": ["{server}/tiles/{z}/{x}/{y}.png"], "tileSize": 256, "maxzoom": 18,
        }},
        "layers": [
            {"id": "background", "type": "background", "paint": {"background-color": background}},
            {"id": "tiles", "type": "raster", "source": "tiles", "paint": {"raster-opacity": opacity}},
        ],
    }, is_recorded=False)


def main() -> None:
    time = sys.argv[1]
    OUTPUT.mkdir(parents=True, exist_ok=True)
    for old in OUTPUT.glob("route-details-*.json"):
        old.unlink()
    save("recording.json", {"time": time})
    places = [p for p in fetch("/api/v1/geocode", text="Most Teatralny", place="52.41,16.91")
              if p["lat"] > 0 and p.get("tz")]
    save("geocode.json", places[:5])
    save("reverse-geocode.json", fetch("/api/v1/reverse-geocode", place="52.4085,16.9140", type="ADDRESS")[:2])
    stops = [s for s in fetch("/api/v6/map/stops", **STOP_AREA) if s["stopId"].startswith("pl-Poznań")]
    save("stops.json", stops[:30])
    record_departures(time)
    record_journeys(time)
    record_line()
    write_tile()
    write_style("style-bright.json", "#eeeae2", 1)
    write_style("style-dark.json", "#101418", 0.15)


if __name__ == "__main__":
    main()
