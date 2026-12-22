# PluginManager holds two monitors while waiting for the EDT

## Problem

`PluginManager.sendDataUpdateEventInternal` (`jutils-plugin`) takes `synchronized (this)`
for the loop over all plugins, and per plugin `synchronized (UPDATER)` (a static `DataUpdateRunnable`) around
`EDTUtils.executeOnEDT`, which is `invokeAndWait` when called off the EDT.

If a background thread sends an update event while the EDT sends one, the background thread holds `this` and waits for
the EDT, and the EDT waits for `this`: the UI freezes. Re-entrancy is detected by walking the current thread's stack
(`ThreadUtils.isRecursion`), which cannot see the other thread; `events.size()` is read without the lock.

JAuswertung has five senders off the EDT:

- `JImportWizard.finishImport`, `JSelectionWizard.finishSelection`, `JZulassungWizard.finishZulassung` and
  `MPointGuessingPlugin` send from a background thread, mostly while their own window blocks further input.
- `FilterPlugin.dataUpdated` starts a thread that resets the filter and sends an event. Nothing blocks the user
  meanwhile, so an edit at that moment can freeze the UI.

No freeze has been reported or reproduced. Found by the architecture review of 2026-12-18.

## Proposal

Queue events and drain the queue on the EDT only: on the EDT dispatch directly (re-entrant sends append to the queue),
off the EDT `invokeLater` the drain. No monitor is held while waiting for the EDT; the stack walk goes away. Log
listener failures instead of printing them.

## Acceptance criteria

- A test sends events from the EDT and from a second thread at once without blocking.
- Events still reach all plugins in order, and an event sent while dispatching is delivered after the current one.
