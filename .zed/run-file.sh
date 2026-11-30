#!/bin/sh
# Runs the top-level main() of a Kotlin file via Gradle.
# Usage: .zed/run-file.sh path/to/File.kt
set -e
file="$1"
stem=$(basename "$file" .kt)

# Kotlin file facade class name: capitalise, replace invalid chars with _,
# prefix _ if it starts with a digit, append Kt. (2025_01.kt -> _2025_01Kt)
cls=$(printf '%s' "$stem" | awk '{
  s = toupper(substr($0, 1, 1)) substr($0, 2)
  gsub(/[^A-Za-z0-9_$]/, "_", s)
  if (s ~ /^[0-9]/) s = "_" s
  print s "Kt"
}')

jvm=$(sed -n 's/^@file:JvmName("\([^"]*\)").*/\1/p' "$file" | head -1)
[ -n "$jvm" ] && cls="$jvm"

pkg=$(sed -n 's/^[[:space:]]*package[[:space:]][[:space:]]*\([A-Za-z0-9_.]*\).*/\1/p' "$file" | head -1)
[ -n "$pkg" ] && cls="$pkg.$cls"

exec ./gradlew runFile -PmainClass="$cls" --console=plain
