# A plugin whose constructor fails is dropped, its dependents stay

## Problem

`PluginManager.loadPlugins()` (`jutils-plugin`) removes a plugin from the load list when `loadPlugIn()` cannot create
it (the constructor throws, or the class is missing) and only logs the failure. Plugins that depend on it were already
sorted after it and are still created; they fail later, when they look up the missing plugin with `getFeature`, far
away from the cause. The user gets a half-working application instead of a clear message at startup.

The missing-dependency case of the same finding is fixed: a missing mandatory dependency in a descriptor throws
`MissingPluginDependencyException`.

Found by the architecture review of 2026-12-18 (`missing-plugin-dependency-npe.md`), split off on 2026-12-19.

## Proposal

Throw a specific exception that names the plugin whose constructor failed and carries the cause, as for a missing
dependency, so the application can show it at startup.

## Acceptance criteria

- A plugin whose constructor throws makes loading fail with that exception, naming the plugin id (test).
