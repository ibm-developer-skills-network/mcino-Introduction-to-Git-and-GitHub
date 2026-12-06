#!/bin/bash
# This script calculates simple interest given principal, annual rate of interest and time period in years.
# Do not use this in production. Sample purpose only.

# Author: Upkar Lidder (IBM)
# Additional Authors:
# Enkland

# Input:
# p, principal amount
# r, annual rate of interest (percent)
# t, time period in years

# Output:
# simple interest = (p * r * t) / 100
# total amount    = p + simple interest

# is_valid_number: succeeds only for a non-negative number such as 1000, 5 or 2.5
is_valid_number() {
  [[ "$1" =~ ^[0-9]+([.][0-9]+)?$ ]]
}

# Read the three inputs from the user
echo "Enter the principal:"
read -r p
echo "Enter rate of interest per year:"
read -r r
echo "Enter time period in years:"
read -r t

# Validate each input; stop with an error message if one is not a non-negative number
for pair in "principal:$p" "rate:$r" "time:$t"; do
  name="${pair%%:*}"
  value="${pair#*:}"
  if ! is_valid_number "$value"; then
    echo "Error: $name must be a non-negative number (got '$value')." >&2
    exit 1
  fi
done

# Calculate simple interest and total amount with awk (handles decimals)
si=$(awk -v p="$p" -v r="$r" -v t="$t" 'BEGIN { printf "%.2f", (p * r * t) / 100 }')
total=$(awk -v p="$p" -v si="$si" 'BEGIN { printf "%.2f", p + si }')

# Print the results to two decimal places
echo "Simple Interest: $si"
echo "Total Amount: $total"
