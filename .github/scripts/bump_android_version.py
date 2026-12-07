"""Update the Android version for a release commit and emit GitHub step outputs."""

import os
import re
import sys
from pathlib import Path


# Map each release prefix to its position in major.minor.patch.
PREFIXES = {"bump_major:": 0, "bump_minor:": 1, "bump_patch:": 2}


def main(version_file: Path, subject: str, output_file: Path) -> None:
    # Read the commit subject to decide whether CI should publish APKs.
    bump = next((index for prefix, index in PREFIXES.items() if subject.startswith(prefix)), None)
    if bump is None:
        with output_file.open("a", encoding="utf-8") as output:
            output.write("release=false\n")
        return

    # Load and validate the version Gradle currently uses.
    properties = dict(line.split("=", 1) for line in version_file.read_text(encoding="utf-8").splitlines())
    version = properties["versionName"]
    version_code = int(properties["versionCode"])
    number = r"(?:0|[1-9][0-9]*)"
    if not re.fullmatch(rf"{number}\.{number}\.{number}", version):
        raise ValueError(f"Expected a stable semantic version, got {version!r}")
    if not 1 <= version_code < 2_100_000_000:
        raise ValueError("versionCode must be positive and below the Android publishing limit")

    # Bump the selected part, reset any lower parts, and increment the Android build number.
    parts = [int(part) for part in version.split(".")]
    parts[bump] += 1
    parts[bump + 1:] = [0] * (2 - bump)
    version = ".".join(map(str, parts))
    version_code += 1

    # Save the new values so both APKs build with the same version.
    version_file.write_text(
        f"versionName={version}\nversionCode={version_code}\n", encoding="utf-8", newline="\n"
    )
    # Pass the release flag and version to the workflow for committing and naming the APK artifact.
    with output_file.open("a", encoding="utf-8") as output:
        output.write(f"release=true\nversion={version}\nversion_code={version_code}\n")


# Read the version file and commit subject from the command line and use GitHub Actions step outputs.
if __name__ == "__main__":
    main(Path(sys.argv[1]), sys.argv[2], Path(os.environ["GITHUB_OUTPUT"]))
