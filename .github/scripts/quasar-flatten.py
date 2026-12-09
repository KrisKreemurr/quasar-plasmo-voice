"""Quasar MC: turn the preprocessed 26.3-neoforge client sources into the client's only, plain source set.

Copies every file of client/src from the preprocessed output (same relative path), strips the
preprocessor directives and inactive branches (//#if … //#endif lines, //$$ lines), makes
26.3-neoforge the main and only client version, and deletes the other version folders.
"""
import json, os, re, shutil, sys

root = sys.argv[1]
pre = os.path.join(root, "client/26.3-neoforge/build/preprocessed")
src = os.path.join(root, "client/src")

# preprocessed layout: <pre>/main/<java|kotlin|resources>/... (search to be safe)
def find_base(kind):
    for dirpath, dirnames, _ in os.walk(pre):
        if os.path.basename(dirpath) == kind and os.path.basename(os.path.dirname(dirpath)) == "main":
            return dirpath
    return None

DIRECTIVE = re.compile(r"^\s*//#(if|ifdef|ifndef|elseif|else|endif)\b")
INACTIVE = re.compile(r"^\s*//\$\$")
TEXT = (".java", ".kt", ".fsh", ".vsh", ".json5")

copied = missing = stripped = 0
for kind in ("java", "kotlin", "resources"):
    base = find_base(kind)
    sdir = os.path.join(src, "main", kind)
    if not os.path.isdir(sdir):
        continue
    if base is None:
        print(f"no preprocessed {kind} folder", file=sys.stderr); sys.exit(1)
    for dirpath, _, files in os.walk(sdir):
        for f in files:
            rel = os.path.relpath(os.path.join(dirpath, f), sdir)
            p = os.path.join(base, rel)
            if not os.path.exists(p):
                missing += 1; print("missing in preprocessed output:", kind, rel); continue
            dst = os.path.join(sdir, rel)
            if f.endswith(TEXT):
                with open(p, encoding="utf-8") as fh:
                    lines = fh.read().split("\n")
                keep = [l for l in lines if not DIRECTIVE.match(l) and not INACTIVE.match(l)]
                stripped += len(lines) - len(keep)
                with open(dst, "w", encoding="utf-8") as fh:
                    fh.write("\n".join(keep))
            else:
                shutil.copyfile(p, dst)
            copied += 1
print(f"copied {copied}, missing {missing}, stripped {stripped} directive/inactive lines")
if missing:
    sys.exit(1)

# leftover directives anywhere = something the regexes didn't understand
left = []
for dirpath, _, files in os.walk(src):
    for f in files:
        if f.endswith(TEXT):
            with open(os.path.join(dirpath, f), encoding="utf-8") as fh:
                for i, l in enumerate(fh, 1):
                    if "//#" in l or "//$$" in l:
                        left.append(f"{os.path.join(dirpath, f)}:{i}: {l.strip()}")
if left:
    print("\n".join(left[:50])); sys.exit(1)

# 26.3-neoforge becomes the main and only client version
cdir = os.path.join(root, "client")
with open(os.path.join(cdir, "mainProject"), "w") as fh:
    fh.write("26.3-neoforge\n")
with open(os.path.join(cdir, "versions.json"), "w") as fh:
    json.dump([{"project": "26.3-neoforge", "mcVersion": 260300, "mappings": None, "parent": None}], fh, indent=2)
    fh.write("\n")
for name in os.listdir(cdir):
    path = os.path.join(cdir, name)
    if name.endswith(".txt") and re.match(r"^[\d.]+-[\d.]+\.txt$", name):
        os.remove(path)
    elif os.path.isdir(path) and re.match(r"^\d[\d.]*-(fabric|neoforge|forge)$", name) and name != "26.3-neoforge":
        shutil.rmtree(path)
print("client versions now:", sorted(n for n in os.listdir(cdir) if os.path.isdir(os.path.join(cdir, n))))
