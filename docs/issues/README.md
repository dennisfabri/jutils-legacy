# Issues

Open findings from code work: defects and risks in the current code. Each issue is a self-contained file listed in the
table below; once it is fixed and verified, delete its file and its row here — the commit that fixes it is the record.

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = data or settings are lost, or a function cannot be used; Medium = wrong behaviour that users notice
  or that has a workaround; Low = cosmetic or only a risk for future changes.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Issue | Severity | Size | Summary |
| --- | --- | --- | --- |
| [`createButtonsPanel` fails with a single button](jutils-issue-buttons-panel-single-button.md) | High | S | A column group with one column throws, so windows with a single button cannot open (JAuswertung `JBrokenTimelimitsFrame`). |
| [Normal bounds of a maximized frame are lost](jutils-issue-maximized-normal-bounds-lost.md) | Medium | S | `WindowStateMemory` writes bounds only on close; bounds changed while un-maximized are lost if the frame is maximized again before closing. |
| [PluginManager holds two monitors while waiting for the EDT](plugin-manager-deadlock.md) | Medium | M | Update events sent from the EDT and another thread at once freeze the UI; latent, no off-EDT sender found |
| [EDT and print helpers swallow failures](print-helpers-swallow-failures.md) | Medium | M | A `PrinterException` becomes `NO_SUCH_PAGE`, so printouts end early without error; `executeOnEDT` failures are ignored |
| [FileLock is not a lock on Linux and macOS](file-lock-not-a-lock-on-unix.md) | Medium | M | The lock file is deleted and reopened, so a second instance always gets the lock outside Windows |
| [A missing plugin dependency ends in an unrelated NPE](missing-plugin-dependency-npe.md) | Low | S | `checkAndCleanDependencies` reports `false`, the caller goes on and `Node.addEdge(null)` throws |
