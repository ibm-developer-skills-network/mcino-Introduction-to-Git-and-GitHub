# Contributing to the Simple Interest Calculator

All contributions, bug reports, bug fixes, documentation improvements, enhancements, and ideas are welcome.

Please read and follow our [Code of Conduct](CODE_OF_CONDUCT) in all project spaces.

## Reporting bugs

1. Search the existing [issues](../../issues) first, so the same bug is not reported twice.
2. Open a new issue using the **Bug report** template.
3. Include:
   - the exact inputs you entered (principal, rate, time),
   - the output you expected and the output you got,
   - your operating system and Bash version (`bash --version`).

## Suggesting enhancements

1. Open an issue using the **Feature request** template.
2. Describe the problem the enhancement solves and how you would like it to work.
3. Keep each issue to a single idea so it can be discussed and tracked on its own.

## Working on a change

1. Fork the repository and clone your fork.
2. Create a branch from `main` with a short, descriptive name:
   - `bug-fix-<short-description>` for bug fixes (for example `bug-fix-typo`)
   - `feature-<short-description>` for enhancements
   - `docs-<short-description>` for documentation changes
3. Make small, focused commits with clear messages in the imperative mood,
   for example `Fix typo in script header`.
4. Test the script with valid and invalid inputs before you push.

## Pull requests

1. Push your branch to your fork and open a pull request against `main`.
2. Give the pull request a clear title and explain **what** changed and **why**.
3. Link any related issue (for example `Fixes #12`).
4. Keep pull requests small: one bug fix or one feature per pull request.
5. Be ready to update your branch after review comments.

## Style guide

- Bash scripts start with `#!/bin/bash` and a comment block describing the
  script, its author(s), its inputs and its output.
- Use two-space or four-space indentation consistently within a file.
- Quote variables (`"$var"`) and validate all user input.
- Add a comment above each logical step of a script.
- Markdown files use ATX headings (`#`, `##`) and fenced code blocks.
- Use Unix (LF) line endings.
