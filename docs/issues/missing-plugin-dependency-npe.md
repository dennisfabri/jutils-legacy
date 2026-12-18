# A missing plugin dependency ends in an unrelated NPE

## Problem

`PluginContainer.checkAndCleanDependencies()` (`jutils-plugin`) logs a missing mandatory dependency and returns
`false`, but the caller ignores the result and goes on: `nodes.get(...)` returns `null` and `Node.addEdge(null)`
throws a `NullPointerException` in `removeEdge` (`n.toString()`). A plugin whose constructor fails is dropped with
`System.err` output while its dependents stay loaded and fail later in `getFeature`. Plugin discovery is relative to
`user.dir`. A mistake in a descriptor therefore shows up as an NPE or a half-working application.

Found by the architecture review of 2026-12-18.

## Proposal

Throw a specific exception that names the plugin and the missing dependency (or failing constructor), so the
application can show it at startup.

## Acceptance criteria

- A descriptor with a missing mandatory dependency fails with that exception, naming both ids (test).
