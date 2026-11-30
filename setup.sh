#!/bin/bash

# This script will setup all files for a new day
# Usage: ./setup.sh <year> <day>
# Session key: AoD_SESSION_KEY from the environment, otherwise from .env (gitignored).

# Run from the project root regardless of where the script is called from
cd "$(dirname "$0")" || exit 1

# Read AoD_SESSION_KEY from .env without executing the file
if [ -z "$AoD_SESSION_KEY" ] && [ -f .env ]; then
  while IFS='=' read -r key value || [ -n "$key" ]; do
    key="${key#export }"
    key="${key//[[:space:]]/}"
    [[ -z "$key" || "$key" == \#* ]] && continue
    value="${value%$'\r'}"
    value="${value#"${value%%[![:space:]]*}"}"
    value="${value%"${value##*[![:space:]]}"}"
    value="${value#\"}"; value="${value%\"}"
    value="${value#\'}"; value="${value%\'}"
    [ "$key" = "AoD_SESSION_KEY" ] && AoD_SESSION_KEY="$value"
  done < .env
fi

SESSION_KEY=$AoD_SESSION_KEY

YEAR=$1
DAY=$2

if [ -z "$SESSION_KEY" ];
then
    echo "Set AoD_SESSION_KEY in .env (see .env.example) or export it in your shell"
    exit 1
fi

if [ -z "$YEAR" ];
then
    echo "Provide year as a first argument"
    exit 1
fi

if [ -z "$DAY" ];
then
    echo "Provide day as a second argument"
    exit 1
fi

echo "Downloading day $DAY for year $YEAR..."

if ! TEXT_DATA=$(curl "https://adventofcode.com/$YEAR/day/$DAY/input" --compressed -sf \
  -H "cookie: session=$SESSION_KEY;"
); then
    echo "Download failed: the session key may have expired, or day $DAY of $YEAR isn't unlocked yet." >&2
    exit 1
fi

echo "Creating files..."
mkdir -p "src/$YEAR"

# Add leading zero for days 1 - 9
printf -v DAY_FORMATTED "%02d" $DAY


# Create new solution file
SAMPLE_FILE=$(cat src/sample.kt)
# Apply year
SAMPLE_FILE="${SAMPLE_FILE//<year>/$YEAR}"
# Apply day
SAMPLE_FILE="${SAMPLE_FILE//<day>/$DAY_FORMATTED}"

if [ ! -f "src/$YEAR/${YEAR}_$DAY_FORMATTED.kt" ]
then
echo -e "$SAMPLE_FILE" > "src/$YEAR/${YEAR}_$DAY_FORMATTED.kt"
fi

# Save personal test case
echo -e "$TEXT_DATA" > "src/$YEAR/${YEAR}_$DAY_FORMATTED.txt"
truncate -s -1 "src/$YEAR/${YEAR}_$DAY_FORMATTED.txt"

# Create empty file for sample test data
echo "" > "src/$YEAR/${YEAR}_$(echo $DAY_FORMATTED)_test.txt"




