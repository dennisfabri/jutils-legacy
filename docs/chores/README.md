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
| [Vendored third-party code is unowned](vendored-code.md) | Low | M | About 5.2k lines of copied SwingX, rabbithole, xswing, skt and easyprint code: behaviour tests, two unclear licences, own module |
| [Silent catch blocks](silent-catch-blocks.md) | Low | M | 34 `catch` blocks are empty or hold only a comment; handle, log or keep each with its reason |
| [PrintManager is global state with JAuswertung concepts](print-manager-global-state.md) | Low | L | 14 static fields and `setOrt`/`setDatum`/`registerAds` in a generic library |
| [jutils-legacy is not organised by concept](organise-by-concept.md) | Low | L | `jutils-swing` is 59 % of the code, packages split across modules; reclassify into platform, UI kit, standard library, dead code |
