#!/usr/bin/env python3
"""Preflight a Minecraft mod jar (and optional store page) before publishing.

Checks the jar's loader metadata, identity, version, Minecraft range, and
file name, then validates a Markdown page and its local images.

Usage:
    python3 scripts/preflight.py --jar build/libs/examplemod-1.4.2+1.21.1-neoforge.jar \
        --mod-version 1.4.2 --mc-version 1.21.1 --loader neoforge --page-dir docs/page

Exit codes: 0 = pass (warnings allowed), 1 = fail, 2 = usage/IO error.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import zipfile
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any

try:
    import tomllib
except ModuleNotFoundError:  # pragma: no cover - Python < 3.11
    tomllib = None

JAR_METADATA = (
    "fabric.mod.json",
    "quilt.mod.json",
    "META-INF/neoforge.mods.toml",
    "META-INF/mods.toml",
)
ID_RE = re.compile(r"^[a-z][a-z0-9_]{1,63}$")
VERSION_RE = re.compile(r"^\d+\.\d+(?:\.\d+)?(?:[-+][0-9A-Za-z.-]+)?$")
IMAGE_RE = re.compile(r"!\[([^\]]*)\]\(\s*(<[^>]+>|[^)\s]+)(?:\s+\"[^\"]*\")?\s*\)")
HTML_IMG_RE = re.compile(r"<img\b[^>]*>", re.IGNORECASE)
PLACEHOLDERS = (
    "TODO",
    "TBD",
    "lorem ipsum",
    "<GALLERY_IMAGE_URL",
    "<PLACEHOLDER",
    "<USER>",
    "<REPO>",
    "<AUTHOR>",
    "<ARTIST>",
    "<INVITE>",
    "<URL>",
)


@dataclass
class Report:
    errors: list[str] = field(default_factory=list)
    warnings: list[str] = field(default_factory=list)
    checks: list[dict[str, str]] = field(default_factory=list)
    metadata: dict[str, Any] = field(default_factory=dict)

    def ok(self, code: str, message: str) -> None:
        self.checks.append({"level": "PASS", "code": code, "message": message})

    def warn(self, code: str, message: str) -> None:
        self.warnings.append(f"{code}: {message}")
        self.checks.append({"level": "WARN", "code": code, "message": message})

    def fail(self, code: str, message: str) -> None:
        self.errors.append(f"{code}: {message}")
        self.checks.append({"level": "FAIL", "code": code, "message": message})


def version_tuple(value: str) -> tuple[int, int, int]:
    match = re.match(r"(\d+)(?:\.(\d+))?(?:\.(\d+))?", value.strip())
    if not match:
        return (0, 0, 0)
    major, minor, patch = match.groups()
    return (int(major), int(minor or 0), int(patch or 0))


def _single_constraint(mc: str, token: str) -> bool | None:
    token = token.strip()
    if token in ("", "*", "any"):
        return True
    if token.startswith(("[", "(")) and token.endswith(("]", ")")):
        left_closed = token[0] == "["
        right_closed = token[-1] == "]"
        inner = token[1:-1]
        if "," not in inner:
            return None
        low, high = (part.strip() for part in inner.split(",", 1))
        current = version_tuple(mc)
        if low and not (
            current >= version_tuple(low) if left_closed else current > version_tuple(low)
        ):
            return False
        if high and not (
            current <= version_tuple(high) if right_closed else current < version_tuple(high)
        ):
            return False
        return True

    match = re.match(r"(>=|<=|>|<|=|\^|~)?\s*(\d+(?:\.\d+){0,2})(?:\.(?:x|\*))?$", token)
    if not match:
        return None
    operator, raw = match.groups()
    current = version_tuple(mc)
    target = version_tuple(raw)
    if operator == ">=":
        return current >= target
    if operator == ">":
        return current > target
    if operator == "<=":
        return current <= target
    if operator == "<":
        return current < target
    if operator == "=":
        return current == target
    if operator == "^":
        return target <= current < (target[0] + 1, 0, 0)
    if operator == "~":
        return target <= current < (target[0], target[1] + 1, 0)
    # A bare "1.21" is treated as a prefix: 1.21 and 1.21.x both satisfy it.
    return current[: len(target)] == target


def satisfies(mc: str, constraint: str) -> bool | None:
    """Best-effort check of Fabric/Maven-style constraints. None = unknown."""
    if not constraint or not str(constraint).strip():
        return None
    text = str(constraint).strip()
    if text in ("*", "any"):
        return True
    if text.startswith(("[", "(")):
        return _single_constraint(mc, text)

    tokens = [token for token in re.split(r"\s+", text) if token]
    results: list[bool] = []
    for token in tokens:
        result = _single_constraint(mc, token)
        if result is None:
            return None
        results.append(result)
    return all(results) if results else None


def as_text(value: Any) -> str:
    if isinstance(value, str):
        return value
    if isinstance(value, dict):
        for key in ("en_us", "en_US", "en"):
            if isinstance(value.get(key), str):
                return value[key]
        return next((item for item in value.values() if isinstance(item, str)), "")
    return ""


def jar_metadata(path: Path) -> tuple[str, dict[str, Any], list[str]]:
    with zipfile.ZipFile(path) as archive:
        bad = archive.testzip()
        if bad:
            raise ValueError(f"corrupt zip entry: {bad}")
        names = set(archive.namelist())
        present = [name for name in JAR_METADATA if name in names]
        if not present:
            raise ValueError(
                "no loader metadata found (looked for " + ", ".join(JAR_METADATA) + ")"
            )
        selected = present[0]
        if len(present) > 1:
            # Multi-loader jars are legitimate; note the first one for the report.
            pass
        raw = archive.read(selected)
        if len(raw) > 5_000_000:
            raise ValueError(f"{selected} is unexpectedly large ({len(raw)} bytes)")
        text = raw.decode("utf-8", errors="replace")

    if selected.endswith(".json"):
        data = json.loads(text)
        if selected == "fabric.mod.json":
            return "fabric", data, present
        quilt = data.get("quilt_loader", {})
        meta = {
            "id": quilt.get("id"),
            "version": quilt.get("version"),
            "name": (quilt.get("metadata") or {}).get("name"),
            "description": (quilt.get("metadata") or {}).get("description"),
            "license": (quilt.get("metadata") or {}).get("license"),
            "depends": quilt.get("depends", []),
        }
        return "quilt", meta, present

    if tomllib is None:
        raise ValueError("Python 3.11+ is required to read TOML metadata")
    data = tomllib.loads(text)
    mods = data.get("mods") or []
    if not mods:
        raise ValueError(f"{selected} has no [[mods]] entry")
    mod = mods[0]
    loader = "neoforge" if selected.endswith("neoforge.mods.toml") else "forge"
    deps = data.get("dependencies", {}).get(mod.get("modId"), [])
    meta = {
        "id": mod.get("modId"),
        "version": mod.get("version"),
        "name": mod.get("displayName"),
        "description": mod.get("description"),
        "license": data.get("license"),
        "depends": deps,
    }
    return loader, meta, present


def check_jar(path: Path, report: Report, expected: dict[str, str]) -> dict[str, Any]:
    if not path.is_file():
        report.fail("jar.missing", f"{path} does not exist")
        return {}
    if path.suffix.lower() != ".jar":
        report.fail("jar.extension", f"expected .jar, got {path.suffix}")
    if path.stat().st_size < 1024:
        report.fail("jar.size", "jar is smaller than 1 KiB")
        return {}
    report.ok("jar.size", f"{path.stat().st_size / 1024:.1f} KiB")

    name = path.name
    if " " in name:
        report.fail("jar.name.spaces", "file name contains spaces")
    if re.search(r"-(dev|sources|javadoc)\.jar$", name, re.IGNORECASE):
        report.fail("jar.name.artifact", "file is a dev/sources/javadoc artifact")
    if not re.search(r"\+\d+\.\d+", name):
        report.warn("jar.name.mc", "file name does not contain +<mc_version> metadata")
    if not re.search(r"-(fabric|forge|neoforge|quilt)\.jar$", name, re.IGNORECASE):
        report.warn("jar.name.loader", "file name does not end with -<loader>.jar")
    if name != name.lower():
        report.warn("jar.name.case", "file name is not lowercase")

    try:
        loader, meta, present = jar_metadata(path)
    except (zipfile.BadZipFile, ValueError, json.JSONDecodeError) as error:
        report.fail("jar.metadata", str(error))
        return {}

    mod_id = str(meta.get("id") or "").strip()
    mod_version = str(meta.get("version") or "").strip()
    name_value = as_text(meta.get("name")).strip()
    description = as_text(meta.get("description")).strip()
    license_value = as_text(meta.get("license")).strip()

    report.metadata = {
        "file": str(path),
        "loader": loader,
        "metadata_file": present[0],
        "mod_id": mod_id,
        "mod_version": mod_version,
        "name": name_value,
        "license": license_value,
        "dependencies": meta.get("depends"),
    }

    if loader != expected.get("loader"):
        report.fail(
            "jar.loader",
            f"metadata says {loader}, expected {expected.get('loader') or 'any'}",
        )
    else:
        report.ok("jar.loader", f"loader metadata: {loader}")

    if not ID_RE.match(mod_id):
        report.fail("jar.id", f"invalid mod id {mod_id!r} (expected ^[a-z][a-z0-9_]{{1,63}}$)")
    else:
        report.ok("jar.id", f"mod id: {mod_id}")

    if not mod_version:
        report.fail("jar.version", "metadata version is empty")
    elif "${" in mod_version or "@" in mod_version:
        report.warn("jar.version.token", f"version is not expanded: {mod_version!r}")
    else:
        expected_version = expected.get("mod_version")
        if expected_version and not (
            mod_version == expected_version
            or mod_version.startswith(expected_version + "+")
            or mod_version.startswith(expected_version + "-")
        ):
            report.fail(
                "jar.version",
                f"metadata version {mod_version!r} does not match --mod-version {expected_version!r}",
            )
        else:
            report.ok("jar.version", f"version: {mod_version}")

    if not name_value:
        report.fail("jar.name", "display name is empty")
    elif len(name_value) > 80:
        report.warn("jar.name.length", "display name is longer than 80 characters")
    else:
        report.ok("jar.name", f"name: {name_value}")

    if len(description) < 20:
        report.fail("jar.description", "description is missing or too short")
    elif len(description) > 2000:
        report.warn("jar.description.length", "description is longer than 2000 characters")
    else:
        report.ok("jar.description", f"description: {len(description)} chars")

    if not license_value:
        report.warn("jar.license", "no license in loader metadata")
    else:
        report.ok("jar.license", f"license: {license_value}")

    mc_version = expected.get("mc_version")
    deps = meta.get("depends")
    mc_constraint = None
    if isinstance(deps, dict):
        mc_constraint = deps.get("minecraft")
    elif isinstance(deps, list):
        for entry in deps:
            if isinstance(entry, dict) and (
                entry.get("id") == "minecraft" or entry.get("modId") == "minecraft"
            ):
                mc_constraint = (
                    entry.get("versions")
                    or entry.get("version")
                    or entry.get("versionRange")
                )
                break
            if isinstance(entry, str) and entry.startswith("minecraft"):
                mc_constraint = entry.split(" ", 1)[1] if " " in entry else None
    if mc_version and mc_constraint:
        result = satisfies(mc_version, str(mc_constraint))
        if result is False:
            report.fail(
                "jar.mc",
                f"metadata requires Minecraft {mc_constraint!r}, release targets {mc_version!r}",
            )
        elif result is None:
            report.warn(
                "jar.mc.unknown",
                f"could not parse Minecraft constraint {mc_constraint!r}; check manually",
            )
        else:
            report.ok("jar.mc", f"Minecraft {mc_version} satisfies {mc_constraint!r}")
    elif mc_version:
        report.warn("jar.mc.missing", "no minecraft dependency found in loader metadata")

    for dep in meta.get("depends") or []:
        if isinstance(dep, dict):
            dep_id = dep.get("modId") or dep.get("id")
        else:
            dep_id = dep
        if dep_id == mod_id:
            report.fail("jar.dep.self", f"mod depends on itself ({mod_id})")

    return report.metadata


def check_page(page_dir: Path, report: Report) -> dict[str, Any]:
    if not page_dir.exists():
        report.warn("page.missing", f"page directory {page_dir} does not exist")
        return {}
    body_path = page_dir / "body.md"
    if not body_path.is_file():
        report.fail("page.body", f"{body_path} does not exist")
        return {}
    body = body_path.read_text(encoding="utf-8")
    report.ok("page.body", f"body: {len(body)} chars")

    lowered = body.lower()
    for placeholder in PLACEHOLDERS:
        if placeholder.lower() in lowered:
            report.fail("page.placeholder", f"placeholder {placeholder!r} is still present")

    words = len(re.findall(r"\b[\w'-]+\b", re.sub(r"[#>*`|\-]", " ", body)))
    if words < 250:
        report.warn("page.words", f"body has only {words} words; description may be too thin")
    elif words > 1200:
        report.warn("page.words", f"body has {words} words; consider cutting it")
    else:
        report.ok("page.words", f"{words} words")

    image_refs = IMAGE_RE.findall(body)
    html_images = HTML_IMG_RE.findall(body)
    total_images = len(image_refs) + len(html_images)
    if total_images < 4:
        report.warn("page.images", f"only {total_images} images; use a hero + 4 proof shots")
    else:
        report.ok("page.images", f"{total_images} images")

    for alt, target in image_refs:
        if not alt.strip():
            report.fail("page.image.alt", f"image has no alt text: {target}")
        target = target.strip().strip("<>")
        if target.startswith(("http://", "https://")):
            continue
        local = (page_dir / target).resolve()
        try:
            local.relative_to(page_dir.resolve())
        except ValueError:
            report.fail("page.image.path", f"image escapes page directory: {target}")
            continue
        if not local.is_file():
            report.fail("page.image.missing", f"local image not found: {target}")

    icon = next(
        (
            candidate
            for candidate in (page_dir / "icon.png", page_dir / "assets" / "icon.png")
            if candidate.is_file()
        ),
        None,
    )
    if icon:
        try:
            from PIL import Image  # type: ignore

            with Image.open(icon) as image:
                width, height = image.size
                size_kib = icon.stat().st_size / 1024
                if width < 400 or height < 400:
                    report.fail("page.icon.size", f"icon is {width}x{height}; CurseForge needs >=400x400")
                elif width != height:
                    report.fail("page.icon.ratio", f"icon is {width}x{height}; must be square")
                else:
                    report.ok("page.icon", f"{width}x{height}, {size_kib:.0f} KiB")
                if size_kib > 256:
                    report.warn("page.icon.weight", f"icon is {size_kib:.0f} KiB; Modrinth limit is 256 KiB")
        except ImportError:
            report.warn("page.icon.pillow", "Pillow not installed; skipped icon dimension check")
        except Exception as error:  # noqa: BLE001 - report, do not crash preflight
            report.fail("page.icon.open", f"cannot read icon: {error}")

    hero = next(
        (
            page_dir / name
            for name in (
                "01-hero.png",
                "hero.png",
                "assets/01-hero.png",
                "assets/hero.png",
            )
            if (page_dir / name).is_file()
        ),
        None,
    )
    if hero:
        try:
            from PIL import Image  # type: ignore

            with Image.open(hero) as image:
                width, height = image.size
                if width < 1280 or height < 720:
                    report.fail("page.hero.size", f"hero is {width}x{height}; use at least 1280x720")
                elif abs((width / height) - (16 / 9)) > 0.02:
                    report.warn("page.hero.ratio", f"hero is {width}x{height}; 16:9 recommended")
                else:
                    report.ok("page.hero", f"{width}x{height}")
        except ImportError:
            pass
        except Exception as error:  # noqa: BLE001
            report.fail("page.hero.open", f"cannot read hero: {error}")

    return {"body": str(body_path), "words": words, "images": total_images}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--jar", required=True, type=Path)
    parser.add_argument("--mod-version")
    parser.add_argument("--mc-version")
    parser.add_argument("--loader", choices=["fabric", "forge", "neoforge", "quilt"])
    parser.add_argument("--page-dir", type=Path)
    parser.add_argument("--strict", action="store_true", help="treat warnings as failures")
    parser.add_argument("--json", action="store_true", dest="as_json")
    args = parser.parse_args()

    report = Report()
    check_jar(
        args.jar,
        report,
        {
            "mod_version": args.mod_version or "",
            "mc_version": args.mc_version or "",
            "loader": args.loader or "",
        },
    )
    page = check_page(args.page_dir, report) if args.page_dir else {}

    if args.strict:
        report.errors.extend(f"strict: {warning}" for warning in report.warnings)
        report.warnings.clear()

    status = "FAIL" if report.errors else ("WARN" if report.warnings else "PASS")
    if args.as_json:
        print(
            json.dumps(
                {
                    "status": status,
                    "errors": report.errors,
                    "warnings": report.warnings,
                    "checks": report.checks,
                    "metadata": report.metadata,
                    "page": page,
                },
                indent=2,
                ensure_ascii=False,
            )
        )
    else:
        print(f"== Preflight: {args.jar.name} ==")
        for check in report.checks:
            print(f"[{check['level']}] {check['code']}: {check['message']}")
        print(f"\nResult: {status} ({len(report.errors)} errors, {len(report.warnings)} warnings)")

    return 1 if report.errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
