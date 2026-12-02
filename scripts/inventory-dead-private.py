#!/usr/bin/env python3
# Read-only inventory of unreachable-looking Java members.
# Does not delete or modify source. Stdlib only.
"""Deep scan of non-public Java members across the monorepo (crypto, protocol
and plugins included). Writes optional JSON/markdown reports; never auto-deletes.
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
from collections import Counter, defaultdict
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Dict, Iterator, List, Optional, Sequence, Set, Tuple

ROOT = Path(__file__).resolve().parents[1]

SKIP_DIR_NAMES = {
    ".git",
    "target",
    "dist",
    "tools",
    "integra",
    "fire",
    "node_modules",
    ".idea",
    ".archify",
}

JVM_SPECIAL = {
    "readObject",
    "writeObject",
    "readResolve",
    "writeReplace",
    "readObjectNoData",
    "serialVersionUID",
}

GENERIC_NAMES = {
    "get",
    "set",
    "run",
    "init",
    "load",
    "parse",
    "build",
    "create",
    "update",
    "delete",
    "start",
    "stop",
    "close",
    "open",
    "read",
    "write",
    "apply",
    "call",
    "execute",
    "process",
    "handle",
    "check",
    "validate",
    "format",
    "toString",
    "hashCode",
    "equals",
    "compare",
    "compareTo",
    "clone",
    "main",
    "valueOf",
    "of",
    "from",
    "to",
    "put",
    "add",
    "remove",
    "clear",
    "size",
    "isEmpty",
    "contains",
    "iterator",
    "next",
    "hasNext",
    "LOGGER",
    "logger",
    "LOG",
}

MODIFIERS = {
    "public",
    "protected",
    "private",
    "static",
    "final",
    "abstract",
    "synchronized",
    "native",
    "strictfp",
    "transient",
    "volatile",
    "default",
    "sealed",
    "non-sealed",
}

JAVA_KEYWORDS = {
    "if",
    "else",
    "for",
    "while",
    "do",
    "switch",
    "case",
    "default",
    "try",
    "catch",
    "finally",
    "throw",
    "throws",
    "return",
    "new",
    "class",
    "interface",
    "enum",
    "record",
    "extends",
    "implements",
    "package",
    "import",
    "this",
    "super",
    "null",
    "true",
    "false",
    "void",
    "boolean",
    "byte",
    "short",
    "int",
    "long",
    "char",
    "float",
    "double",
    "assert",
    "break",
    "continue",
    "goto",
    "instanceof",
    "synchronized",
    "volatile",
    "transient",
    "native",
    "strictfp",
}

STRING_LITERAL = re.compile(r'"(?:\\.|[^"\\])*"')
IDENT = re.compile(r"\b([A-Za-z_][\w$]*)\b")
IMPORT_LINE = re.compile(
    r"^[ \t]*import\s+(?:static\s+)?(?P<name>[\w.]+)\s*;",
    re.MULTILINE,
)
PROP_KEY = re.compile(r"^([A-Za-z_][\w.]*)\s*=")

LINE_TYPE = re.compile(
    r"^[ \t]*(?P<mods>(?:(?:public|protected|private|static|final|abstract|"
    r"synchronized|native|strictfp|transient|volatile|default|sealed|non-sealed)\s+)*)"
    r"(?:class|interface|enum|record)\s+(?P<name>[A-Za-z_][\w$]*)\b"
)
LINE_METHOD = re.compile(
    r"^[ \t]*(?P<mods>(?:(?:public|protected|private|static|final|abstract|"
    r"synchronized|native|strictfp|transient|volatile|default|sealed|non-sealed)\s+)*)"
    r"(?P<ret>[\w.$<>,\[\]]+(?:\[\])*)\s+(?P<name>[A-Za-z_][\w$]*)\s*\("
)
LINE_FIELD = re.compile(
    r"^[ \t]*(?P<mods>(?:(?:public|protected|private|static|final|abstract|"
    r"synchronized|native|strictfp|transient|volatile|default|sealed|non-sealed)\s+)*)"
    r"(?P<ftype>[\w.$<>,\[\]]+(?:\[\])*)\s+(?P<name>[A-Za-z_][\w$]*)\s*(?:=|;)"
)

# Runtime / build config surfaces only. Do NOT index docs/*.md reports — they
# self-pollute the name index after an inventory run.
CONFIG_SUFFIXES = {
    ".properties",
    ".xml",
    ".yml",
    ".yaml",
    ".mf",
    ".sh",
    ".csv",
    ".conf",
    ".cfg",
    ".policy",
}

SKIP_CONFIG_DIR_NAMES = SKIP_DIR_NAMES | {
    "docs",
    ".cursor",
    ".github",
    ".archify",
}

# Known deleted top-level types whose i18n keys may linger.
KNOWN_ORPHAN_I18N_PREFIXES = ("CMSInformation.",)


@dataclass
class Candidate:
    path: str
    kind: str
    name: str
    line: int
    status: str
    reason: str
    zone: str
    visibility: str


def module_of(rel: Path) -> str:
    parts = rel.parts
    return parts[0] if parts else ""


def zone_of(rel: Path) -> str:
    """Reporting zone; does not by itself exclude from purge."""
    text = rel.as_posix()
    mod = module_of(rel)
    if mod.startswith("afirma-crypto-"):
        return "crypto"
    if mod in {
        "afirma-simple-plugins",
        "afirma-simple-plugins-manager",
        "afirma-simple-plugin-hash",
        "afirma-simple-plugin-validatecerts",
    } or mod.startswith("afirma-simple-plugin-"):
        return "plugins"
    if mod == "afirma-simple" and "/standalone/protocol/" in f"/{text}/":
        return "protocol"
    return "eligible"


def is_excluded_path(rel: Path) -> Tuple[bool, str]:
    text = rel.as_posix()
    if any(p in SKIP_DIR_NAMES for p in rel.parts):
        return True, "skip-dir"
    if "/src/test/" in f"/{text}/" or text.startswith("tests/"):
        return True, "tests"
    # Wave 3: all main sources under the monorepo (afirma-* and related).
    if "/src/main/java/" not in f"/{text}/":
        return True, "out-of-scope"
    return False, zone_of(rel)


def indent_width(line: str) -> int:
    n = 0
    for ch in line:
        if ch == "\t":
            n += 4
        elif ch == " ":
            n += 1
        else:
            break
    return n


def has_override_above(lines: Sequence[str], line_idx_1based: int) -> bool:
    """True if @Override appears within the previous 3 non-empty code lines."""
    seen = 0
    i = line_idx_1based - 2  # 0-based previous
    while i >= 0 and seen < 3:
        raw = lines[i].split("//", 1)[0].strip()
        if not raw:
            i -= 1
            continue
        if raw.startswith("@Override") or raw == "@Override":
            return True
        if raw.startswith("@"):
            i -= 1
            continue
        # Hit a real statement/decl before @Override
        return False
    return False


def strip_comments_keep_strings(src: str) -> str:
    out: List[str] = []
    i = 0
    n = len(src)
    while i < n:
        ch = src[i]
        nxt = src[i + 1] if i + 1 < n else ""
        if ch == '"' or ch == "'":
            quote = ch
            out.append(ch)
            i += 1
            while i < n:
                c = src[i]
                out.append(c)
                if c == "\\" and i + 1 < n:
                    out.append(src[i + 1])
                    i += 2
                    continue
                if c == quote:
                    i += 1
                    break
                i += 1
            continue
        if ch == "/" and nxt == "/":
            while i < n and src[i] != "\n":
                i += 1
            continue
        if ch == "/" and nxt == "*":
            i += 2
            while i < n - 1:
                if src[i] == "\n":
                    out.append("\n")
                if src[i] == "*" and src[i + 1] == "/":
                    i += 2
                    break
                i += 1
            else:
                i = n
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def count_identifier_occurrences(text: str, name: str) -> int:
    return sum(1 for m in IDENT.finditer(text) if m.group(1) == name)


def extract_string_literals(src: str) -> Set[str]:
    return {m.group(0)[1:-1] for m in STRING_LITERAL.finditer(src)}


def iter_java_files(root: Path) -> Iterator[Path]:
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIR_NAMES]
        for name in filenames:
            if name.endswith(".java"):
                yield Path(dirpath) / name


def visibility_of(mods: str) -> Optional[str]:
    tokens = mods.split()
    if "public" in tokens or "protected" in tokens:
        return None
    if "native" in tokens:
        return None
    if "private" in tokens:
        return "private"
    return "package"


def _valid_type_token(token: str) -> bool:
    if not token or any(ch in token for ch in "(){};"):
        return False
    parts = re.split(r"[<>,\[\]]+", token)
    simple = [p for p in parts if p]
    if not simple:
        return False
    head = simple[0]
    if head in JAVA_KEYWORDS and head != "void":
        if head not in {
            "boolean",
            "byte",
            "short",
            "int",
            "long",
            "char",
            "float",
            "double",
        }:
            return False
    return True


def parse_members(path: Path, src: str) -> List[Tuple[str, str, int, str, bool]]:
    """Return (kind, name, line, visibility, is_static).

    Members declared inside ``interface`` / ``annotation`` types are skipped:
    interface fields are implicitly ``public static final``.
    """
    results: List[Tuple[str, str, int, str, bool]] = []
    lines = src.splitlines()
    # Track brace depth of interface bodies via a simple stack of ("class"|"interface", depth).
    type_stack: List[Tuple[str, int]] = []
    depth = 0
    for idx, raw in enumerate(lines, 1):
        line = raw.split("//", 1)[0]
        stripped = line.strip()
        # Update type stack before processing declarations on this line.
        mt_probe = LINE_TYPE.match(line)
        opens = line.count("{")
        closes = line.count("}")
        if mt_probe:
            kind_kw = "interface" if re.search(r"\binterface\b", line) else (
                "annotation" if "@interface" in line else "class"
            )
            # Interface/annotation opens on same or following lines; record at current depth.
            type_stack.append((kind_kw, depth))
        in_interface = any(k in {"interface", "annotation"} for k, _ in type_stack)

        if stripped and not stripped.startswith("@"):
            if not in_interface:
                mm = LINE_METHOD.match(line)
                if mm:
                    name = mm.group("name")
                    ret = mm.group("ret")
                    if (
                        name not in JAVA_KEYWORDS
                        and _valid_type_token(ret)
                        and ret not in MODIFIERS
                    ):
                        vis = visibility_of(mm.group("mods") or "")
                        if vis is not None:
                            mods = (mm.group("mods") or "").split()
                            is_static = "static" in mods
                            accept = True
                            if vis == "package" and not is_static:
                                # Class-body members are typically one indent unit; method
                                # bodies are deeper (avoids constructor locals as "fields").
                                if indent_width(line) > 4 or has_override_above(lines, idx):
                                    accept = False
                            if accept:
                                results.append(("method", name, idx, vis, is_static))
                else:
                    mf = LINE_FIELD.match(line)
                    if mf:
                        name = mf.group("name")
                        ftype = mf.group("ftype")
                        if (
                            name not in JAVA_KEYWORDS
                            and _valid_type_token(ftype)
                            and ftype not in MODIFIERS
                        ):
                            vis = visibility_of(mf.group("mods") or "")
                            if vis is not None:
                                mods = (mf.group("mods") or "").split()
                                is_static = "static" in mods
                                accept = True
                                if vis == "package" and not is_static and indent_width(line) > 4:
                                    accept = False
                                if accept:
                                    results.append(("field", name, idx, vis, is_static))
            # Nested/top types still recorded when not interface itself? Skip type candidates inside interfaces.
            mt = LINE_TYPE.match(line)
            if mt and not in_interface:
                vis = visibility_of(mt.group("mods") or "")
                if vis is not None:
                    mods = (mt.group("mods") or "").split()
                    results.append(("type", mt.group("name"), idx, vis, "static" in mods))

        depth += opens - closes
        while type_stack and depth <= type_stack[-1][1]:
            type_stack.pop()
    return results


def looks_like_constructor(path: Path, name: str, kind: str) -> bool:
    return kind == "method" and path.stem == name


def build_repo_name_index(root: Path) -> Set[str]:
    found: Set[str] = set()
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_CONFIG_DIR_NAMES]
        for fname in filenames:
            path = Path(dirpath) / fname
            suffix = path.suffix.lower()
            try:
                if fname.endswith(".java"):
                    text = path.read_text(encoding="utf-8", errors="replace")
                    for lit in extract_string_literals(text):
                        for tok in IDENT.findall(lit):
                            found.add(tok)
                elif (
                    suffix in CONFIG_SUFFIXES
                    or fname == "MANIFEST.MF"
                    or "META-INF" in path.parts
                ):
                    text = path.read_text(encoding="utf-8", errors="replace")
                    for tok in IDENT.findall(text):
                        found.add(tok)
            except OSError:
                continue
    return found


def build_global_ident_counts(root: Path) -> Counter:
    counts: Counter = Counter()
    for path in iter_java_files(root):
        try:
            src = path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            continue
        stripped = strip_comments_keep_strings(src)
        no_strings = STRING_LITERAL.sub('""', stripped)
        counts.update(IDENT.findall(no_strings))
    return counts


def find_unused_imports(rel: Path, src: str, zone: str) -> List[Candidate]:
    out: List[Candidate] = []
    stripped = strip_comments_keep_strings(src)
    for m in IMPORT_LINE.finditer(src):
        full = m.group("name")
        simple = full.rsplit(".", 1)[-1]
        if simple == "*":
            continue
        line = src.count("\n", 0, m.start()) + 1
        lines = stripped.splitlines()
        body = "\n".join(
            ln for i, ln in enumerate(lines, 1) if i != line and not IMPORT_LINE.match(ln)
        )
        if count_identifier_occurrences(body, simple) == 0:
            out.append(
                Candidate(
                    rel.as_posix(),
                    "import",
                    simple,
                    line,
                    "candidate",
                    "unused-import",
                    zone,
                    "import",
                )
            )
    return out


def find_orphan_i18n_keys(root: Path) -> List[Dict[str, str]]:
    """Keys in .properties whose prefix matches a known-deleted type."""
    orphans: List[Dict[str, str]] = []
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIR_NAMES]
        for fname in filenames:
            if not fname.endswith(".properties"):
                continue
            path = Path(dirpath) / fname
            try:
                text = path.read_text(encoding="utf-8", errors="replace")
            except OSError:
                continue
            rel = path.relative_to(root).as_posix()
            for i, raw in enumerate(text.splitlines(), 1):
                m = PROP_KEY.match(raw.strip())
                if not m:
                    continue
                key = m.group(1)
                for prefix in KNOWN_ORPHAN_I18N_PREFIXES:
                    if key.startswith(prefix):
                        orphans.append(
                            {
                                "path": rel,
                                "line": str(i),
                                "key": key,
                                "reason": f"orphan-i18n-prefix:{prefix.rstrip('.')}",
                            }
                        )
                        break
    return orphans


def classify_member(
    rel: Path,
    kind: str,
    name: str,
    line: int,
    visibility: str,
    is_static: bool,
    src_no_comments: str,
    repo_names: Set[str],
    global_counts: Counter,
    zone: str,
) -> Candidate:
    path_s = rel.as_posix()

    if name in JVM_SPECIAL:
        return Candidate(path_s, kind, name, line, "deferred", "jvm-special", zone, visibility)
    if name in GENERIC_NAMES:
        return Candidate(path_s, kind, name, line, "deferred", "generic-name", zone, visibility)
    if looks_like_constructor(rel, name, kind):
        return Candidate(path_s, kind, name, line, "deferred", "constructor", zone, visibility)

    local = count_identifier_occurrences(src_no_comments, name)
    if local != 1:
        return Candidate(
            path_s, kind, name, line, "deferred", f"local-refs={local}", zone, visibility
        )

    if name in repo_names:
        return Candidate(
            path_s,
            kind,
            name,
            line,
            "deferred",
            "name-in-strings-or-config",
            zone,
            visibility,
        )

    global_refs = global_counts.get(name, 0)
    if visibility == "private":
        if len(name) < 8 and global_refs > 1:
            return Candidate(
                path_s,
                kind,
                name,
                line,
                "deferred",
                f"short-name-global-refs={global_refs}",
                zone,
                visibility,
            )
        return Candidate(
            path_s,
            kind,
            name,
            line,
            "candidate",
            "private-once-local-no-config",
            zone,
            visibility,
        )

    if global_refs != 1:
        return Candidate(
            path_s,
            kind,
            name,
            line,
            "deferred",
            f"global-refs={global_refs}",
            zone,
            visibility,
        )

    if kind == "type" and path_s.endswith(f"/{name}.java"):
        reason = "package-dead-top-type"
    elif visibility == "package" and not is_static and kind == "method":
        reason = "package-instance-once-global-no-override"
    elif visibility == "package" and not is_static and kind == "field":
        reason = "package-instance-field-once-global"
    else:
        reason = "package-once-global-no-config"

    return Candidate(path_s, kind, name, line, "candidate", reason, zone, visibility)


def scan(
    root: Path,
    visibility_filter: str = "all",
    include_imports: bool = False,
) -> List[Candidate]:
    repo_names = build_repo_name_index(root)
    global_counts = build_global_ident_counts(root)
    out: List[Candidate] = []
    for path in iter_java_files(root):
        rel = path.relative_to(root)
        excluded, zone = is_excluded_path(rel)
        if excluded:
            continue
        try:
            src = path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            continue
        src_no_comments = strip_comments_keep_strings(src)
        for kind, name, line, vis, is_static in parse_members(path, src):
            if visibility_filter == "private" and vis != "private":
                continue
            if visibility_filter == "package" and vis != "package":
                continue
            out.append(
                classify_member(
                    rel,
                    kind,
                    name,
                    line,
                    vis,
                    is_static,
                    src_no_comments,
                    repo_names,
                    global_counts,
                    zone,
                )
            )
        if include_imports:
            out.extend(find_unused_imports(rel, src, zone))
    return out


def build_deep_report(root: Path, results: List[Candidate]) -> Dict:
    candidates = [c for c in results if c.status == "candidate"]
    deferred = [c for c in results if c.status == "deferred"]
    by_zone: Dict[str, int] = Counter(c.zone for c in candidates)
    by_module: Dict[str, int] = Counter(module_of(Path(c.path)) for c in candidates)
    deferred_reasons: Dict[str, int] = Counter()
    for c in deferred:
        key = c.reason.split("=")[0].split(";")[0]
        deferred_reasons[key] += 1
    orphan_i18n = find_orphan_i18n_keys(root)
    # Cascade hints: top-level dead types and private methods that look like sole callers.
    cascade_hints = [
        asdict(c)
        for c in candidates
        if c.reason in {"package-dead-top-type"} or c.kind == "type"
    ]
    return {
        "root": str(root),
        "candidate_count": len(candidates),
        "deferred_count": len(deferred),
        "candidates_by_zone": dict(by_zone),
        "candidates_by_module": dict(sorted(by_module.items(), key=lambda x: (-x[1], x[0]))),
        "deferred_reason_counts": dict(
            sorted(deferred_reasons.items(), key=lambda x: (-x[1], x[0]))[:40]
        ),
        "cascade_hints": cascade_hints,
        "orphan_i18n": orphan_i18n,
        "candidates": [asdict(c) for c in sorted(candidates, key=lambda x: (x.path, x.line))],
    }


def write_markdown_report(report: Dict, path: Path) -> None:
    lines: List[str] = []
    lines.append("# Dead-code inventory report")
    lines.append("")
    lines.append(f"- Root: `{report['root']}`")
    lines.append(f"- Candidates: **{report['candidate_count']}**")
    lines.append(f"- Deferred scanned: **{report['deferred_count']}**")
    lines.append("")
    lines.append("## Candidates by zone")
    lines.append("")
    lines.append("| Zone | Count |")
    lines.append("|------|------:|")
    for z, n in sorted(report["candidates_by_zone"].items()):
        lines.append(f"| {z} | {n} |")
    lines.append("")
    lines.append("## Candidates by module")
    lines.append("")
    lines.append("| Module | Count |")
    lines.append("|--------|------:|")
    for m, n in report["candidates_by_module"].items():
        lines.append(f"| `{m}` | {n} |")
    lines.append("")
    lines.append("## Deferred reason counts (top)")
    lines.append("")
    lines.append("| Reason | Count |")
    lines.append("|--------|------:|")
    for r, n in report["deferred_reason_counts"].items():
        lines.append(f"| `{r}` | {n} |")
    lines.append("")
    lines.append("## Orphan i18n keys")
    lines.append("")
    if not report["orphan_i18n"]:
        lines.append("_None._")
    else:
        lines.append("| Path | Line | Key | Reason |")
        lines.append("|------|-----:|-----|--------|")
        for o in report["orphan_i18n"]:
            lines.append(f"| `{o['path']}` | {o['line']} | `{o['key']}` | {o['reason']} |")
    lines.append("")
    lines.append("## Candidates")
    lines.append("")
    lines.append("| Path | Line | Vis | Kind | Name | Reason | Zone |")
    lines.append("|------|-----:|-----|------|------|--------|------|")
    for c in report["candidates"]:
        lines.append(
            f"| `{c['path']}` | {c['line']} | {c['visibility']} | {c['kind']} | "
            f"`{c['name']}` | {c['reason']} | {c['zone']} |"
        )
    lines.append("")
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main(argv: Optional[Sequence[str]] = None) -> int:
    parser = argparse.ArgumentParser(
        description="Deep inventory of unreachable-looking non-public Java members (read-only)."
    )
    parser.add_argument("--root", type=Path, default=ROOT)
    parser.add_argument("--json", action="store_true")
    parser.add_argument("--candidates-only", action="store_true")
    parser.add_argument(
        "--visibility",
        choices=("private", "package", "all"),
        default="all",
    )
    parser.add_argument(
        "--imports",
        action="store_true",
        help="Also report unused imports in eligible modules.",
    )
    parser.add_argument(
        "--apply-report",
        type=Path,
        metavar="PATH",
        help="Write deep JSON report to PATH and a sibling .md markdown summary.",
    )
    args = parser.parse_args(argv)
    root = args.root.resolve()
    results = scan(root, visibility_filter=args.visibility, include_imports=args.imports)
    report = build_deep_report(root, results)

    if args.apply_report:
        out = args.apply_report
        if not out.is_absolute():
            out = root / out
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        md = out.with_suffix(".md") if out.suffix.lower() != ".md" else out.with_name(out.stem + "-report.md")
        if out.suffix.lower() == ".json":
            md = out.with_suffix(".md")
        write_markdown_report(report, md)
        print(f"wrote {out}", file=sys.stderr)
        print(f"wrote {md}", file=sys.stderr)

    candidates = [c for c in results if c.status == "candidate"]
    deferred = [c for c in results if c.status == "deferred"]

    if args.json and not args.apply_report:
        json.dump(report, sys.stdout, indent=2, ensure_ascii=False)
        sys.stdout.write("\n")
        return 0

    if args.candidates_only:
        for c in sorted(candidates, key=lambda x: (x.path, x.line)):
            print(
                f"{c.path}:{c.line}: {c.visibility} {c.kind} {c.name}  # {c.reason} [{c.zone}]"
            )
        print(f"# total candidates: {len(candidates)}", file=sys.stderr)
        return 0

    if not args.apply_report:
        print(f"root={root}")
        print(f"candidates={len(candidates)} deferred_scanned={len(deferred)}")
        print("--- candidates ---")
        for c in sorted(candidates, key=lambda x: (x.path, x.line)):
            print(
                f"{c.path}:{c.line}: {c.visibility} {c.kind} {c.name}  [{c.zone}] {c.reason}"
            )
    return 0


if __name__ == "__main__":
    sys.exit(main())
