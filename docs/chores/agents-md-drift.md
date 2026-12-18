# AGENTS.md is out of date

## Finding

- The module table says `jutils-demo` is "currently without sources or POM"; it has a POM, 15 sources and a test and is
  listed in `<modules>`.
- `de.df.jutils.io` and `de.df.jutils.io.csv` exist in both `jutils-common` and `jutils-io`; the guide mentions
  split packages only for `de.df.jutils.gui`.

Found by the architecture review of 2026-12-18.

## Done when

The module table and the split-package note match the code.
