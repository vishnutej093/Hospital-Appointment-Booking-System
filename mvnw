#!/usr/bin/env sh
set -eu
if command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
fi
VERSION=3.9.12
BASE="${HOME}/.m2/wrapper/dists/apache-maven-${VERSION}"
HOME_DIR="${BASE}/apache-maven-${VERSION}"
if [ ! -x "${HOME_DIR}/bin/mvn" ]; then
  mkdir -p "$BASE"
  ARCHIVE="${BASE}/apache-maven-${VERSION}-bin.tar.gz"
  URL="https://archive.apache.org/dist/maven/maven-3/${VERSION}/binaries/apache-maven-${VERSION}-bin.tar.gz"
  echo "Maven not found; downloading Apache Maven ${VERSION}..."
  if command -v curl >/dev/null 2>&1; then curl -fL "$URL" -o "$ARCHIVE"
  elif command -v wget >/dev/null 2>&1; then wget -O "$ARCHIVE" "$URL"
  else echo "Install curl or wget, or install Maven manually." >&2; exit 1; fi
  tar -xzf "$ARCHIVE" -C "$BASE"
  rm -f "$ARCHIVE"
fi
exec "${HOME_DIR}/bin/mvn" "$@"
