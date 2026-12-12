# Introduction to Git and GitHub

## Simple Interest Calculator

### Name
Simple Interest Calculator (`simple-interest.sh`)

### Description
A small Bash command-line tool that calculates the simple interest earned on a
principal amount, given an annual rate of interest and a time period in years.
It also shows the total amount (principal + interest) at the end of the period.

### Purpose
This repository is used for the IBM *Introduction to Git and GitHub* final
project. The calculator is a simple, easy-to-read program that shows how a
project is organised on GitHub with a README, a license, a code of conduct,
contributing guidelines, branches and pull requests.

### Features
- Prompts for the principal, the annual rate of interest and the time period
- Checks that each input is a number and is not negative
- Prints the simple interest and the total amount to two decimal places
- Runs in any Bash shell (Linux, macOS, Git Bash on Windows, Cloud IDE)
- No dependencies beyond `bash` and `awk`

### Inputs
| Input | Meaning | Example |
|-------|---------|---------|
| `P` | Principal amount | `1000` |
| `R` | Annual rate of interest, in percent | `5` |
| `T` | Time period, in years | `2` |

### Formula

```
SI = (P × R × T) / 100
Total Amount = P + SI
```

### How to run

```bash
git clone https://github.com/Enkland/mcino-Introduction-to-Git-and-GitHub.git
cd mcino-Introduction-to-Git-and-GitHub
chmod +x simple-interest.sh   # only needed if the execute bit was lost
./simple-interest.sh
```

Then answer the three prompts.

### Example

With P = 1000, R = 5 and T = 2:

```
SI = (1000 × 5 × 2) / 100 = 100
```

```
$ ./simple-interest.sh
Enter the principal:
1000
Enter rate of interest per year:
5
Enter time period in years:
2
Simple Interest: 100.00
Total Amount: 1100.00
```

### License
Licensed under the Apache License 2.0. See [LICENSE](LICENSE).

### Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT).

_© 2022 XYZ, Inc._
