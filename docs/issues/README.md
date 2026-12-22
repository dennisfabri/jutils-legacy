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
| [PluginManager holds two monitors while waiting for the EDT](plugin-manager-deadlock.md) | Medium | M | Update events sent from the EDT and another thread at once freeze the UI; JAuswertung has five senders off the EDT |
| [A window that was closed maximized gets lower with every start](restored-window-loses-height.md) | Medium | M | On GNOME with Wayland the restored height shrinks by one title bar per start |
| [The status bar may keep showing a print job that has ended](print-job-added-after-end.md) | Low | S | `jobAdded` can reach a listener after the last `jobFinished` |
