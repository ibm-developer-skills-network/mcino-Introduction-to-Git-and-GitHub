
#!/bin/bash

# Simple Interest Calculator
# Author: darshankrlo

echo "Enter the principal:"
read p

echo "Enter rate of interest per year:"
read r

echo "Enter time period in years:"
read t

s=$(awk "BEGIN {printf \"%.2f\", ($p * $r * $t) / 100}")

echo "The simple interest is: $s"
