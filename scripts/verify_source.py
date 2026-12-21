"""Lightweight structure checks, not a Kotlin/Android compiler."""
from pathlib import Path
import re
import tomllib
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
catalog = tomllib.loads((ROOT / "gradle/libs.versions.toml").read_text())
settings = (ROOT / "settings.gradle.kts").read_text()
modules = set(re.findall(r'include\("(:[^"]+)"\)', settings))
assert len(modules) == 17, modules
for module in modules:
    folder = ROOT / module.strip(":").replace(":", "/")
    assert (folder / "build.gradle.kts").is_file(), folder

aliases = {k.replace("-", ".") for k in catalog["libraries"]}
plugins = {k.replace("-", ".") for k in catalog["plugins"]}
versions = set(catalog["versions"])
for file in ROOT.rglob("*.gradle.kts"):
    text = file.read_text()
    for dependency in re.findall(r'project\("(:[^"]+)"\)', text):
        assert dependency in modules, (file, dependency)
    for alias in re.findall(r'libs\.plugins\.([a-zA-Z0-9.]+)', text):
        assert alias in plugins, (file, alias)
    for alias in re.findall(r'libs\.versions\.([a-zA-Z0-9]+)', text):
        # settings files also reference the TOML filename literally.
        assert alias in versions or alias == "toml", (file, alias)
    for alias in re.findall(r'libs\.(?!plugins\.|versions\.)([a-zA-Z0-9.]+)', text):
        assert alias in aliases, (file, alias)
for file in ROOT.rglob("*.xml"):
    ET.parse(file)
for file in ROOT.rglob("*.kt"):
    text = file.read_text()
    assert re.search(r'^package\s+com\.fleaudie\.focusai', text, re.M), file
    assert "\x00" not in text, file
for excluded in ["local.properties", ".env", "key.properties", "keystore.properties"]:
    assert not (ROOT / excluded).exists(), excluded
assert (ROOT / "gradle/wrapper/gradle-wrapper.jar").is_file()
print(f"Source structure OK: {len(modules)} modules, {len(list(ROOT.rglob('*.kt')))} Kotlin files.")
