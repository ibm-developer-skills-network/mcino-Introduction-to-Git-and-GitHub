#!/usr/bin/env bash
set -euo pipefail

read -r -p "Enter the principal: " principal
read -r -p "Enter rate of interest per year: " rate
read -r -p "Enter time period in years: " time

interest=$(awk -v p="$principal" -v r="$rate" -v t="$time" 'BEGIN { printf "%.2f\n", (p * r * t) / 100 }')
echo "Simple Interest: $interest"
