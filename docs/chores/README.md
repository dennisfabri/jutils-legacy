# Chores

Planned clean-ups of the code that are not bugs. Each chore is a self-contained file listed in the table below; once it
is done, delete its file and its row here (same rule as `docs/issues/`).

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = the current state loses data or user settings; Medium = it invites bugs (duplicated or
  inconsistent data); Low = only redundancy or inconsistency.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Chore | Severity | Size | Summary |
| --- | --- | --- | --- |
| [Properties files use \uXXXX escapes](properties-utf-8.md) | Low | S | Convert `jutils.properties` and `jutils_de.properties` to plain UTF-8 like `fontchooser_de.properties` |
