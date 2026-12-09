#!/usr/bin/env bash
# Calculate simple interest: principal * annual rate * years / 100.

set -euo pipefail

read -r -p "Enter the principal: " principal
read -r -p "Enter annual rate of interest (%): " rate
read -r -p "Enter time period in years: " time

number_pattern='^([0-9]+([.][0-9]*)?|[.][0-9]+)$'
for value in "$principal" "$rate" "$time"; do
  if [[ ! $value =~ $number_pattern ]]; then
    echo "Please enter non-negative numbers for principal, rate, and time." >&2
    exit 1
  fi
done

interest=$(awk -v p="$principal" -v r="$rate" -v t="$time" \
  'BEGIN { printf "%.2f", p * r * t / 100 }')
printf 'Simple interest: %s\n' "$interest"
