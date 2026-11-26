#!/usr/bin/env python3
"""Parse Jeff Nippard's High Frequency Full Body XLSX (4x / 5x) into Fit app JSON.

Layout differs from Essentials: B=week, C=workout, D=exercise, E=warmup sets,
F=working sets, G=reps, I=RPE or %1RM, J=rest, K=notes. No substitutions.
"""

import json
import re
import sys

import openpyxl

from parse_programme import make_exercise

PROGRAMME_NAME = "Jeff Nippard's High Frequency Full Body Program"
WEEK_PATTERN = re.compile(r"^week\s+(\d+)", re.IGNORECASE)


def parse_intensity(value) -> str:
    """'RPE8' -> '8'; 0.775 (fraction of 1RM) -> '77.5%'."""
    if value is None:
        return ""
    if isinstance(value, (int, float)):
        return f"{value * 100:g}%"
    # Strip the "RPE" prefix, including the sheet's typos "RP8" and "PRE8".
    return re.sub(r"^[A-Z]+\s*", "", str(value).strip(), flags=re.IGNORECASE)


def parse_reps(value) -> str:
    if isinstance(value, float) and value.is_integer():
        return str(int(value))
    return str(value).strip() if value is not None else ""


ACRONYMS = {"Ez": "EZ", "Rdl": "RDL", "Db": "DB", "Ohp": "OHP", "21S": "21s"}


def title(text: str) -> str:
    return " ".join(ACRONYMS.get(w, w) for w in text.strip().title().split())


def day_name(workout: str) -> str:
    """'LOWER FOCUSED FULL BODY 2' -> 'Lower Focused 2'."""
    name = re.sub(r"\s*FULL BODY", "", workout.strip(), flags=re.IGNORECASE)
    return title(name)


def parse_programme(xlsx_path: str) -> dict:
    ws = openpyxl.load_workbook(xlsx_path, data_only=True).worksheets[0]
    weeks = []
    current_week = None
    current_day = None

    for row in ws.iter_rows(min_row=1, min_col=2, max_col=11, values_only=True):
        week, workout, exercise, warmup, sets, reps, _load, intensity, rest, notes = row

        week_match = WEEK_PATTERN.match(str(week).strip()) if week else None
        if week_match:
            current_week = {"week": int(week_match.group(1)), "days": []}
            weeks.append(current_week)
            current_day = None

        if current_week is None or not exercise or not isinstance(sets, (int, float)):
            continue

        if workout:
            current_day = {"day": day_name(workout), "exercises": []}
            current_week["days"].append(current_day)

        exercise_entry = make_exercise(
            exercise, warmup, sets, parse_reps(reps), None, rest, notes,
            order=len(current_day["exercises"]) + 1,
        )
        exercise_entry["name"] = title(str(exercise))
        exercise_entry["rpe"] = parse_intensity(intensity)
        current_day["exercises"].append(exercise_entry)

    return {"name": PROGRAMME_NAME, "weeks": weeks}


def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <input.xlsx> <output.json>", file=sys.stderr)
        sys.exit(1)

    programme = parse_programme(sys.argv[1])
    with open(sys.argv[2], "w") as f:
        json.dump(programme, f, indent=2)

    for w in programme["weeks"]:
        days = ", ".join(f"{d['day']}({len(d['exercises'])})" for d in w["days"])
        print(f"  Week {w['week']}: {days}")


if __name__ == "__main__":
    main()
