# FileLock is not a lock on Linux and macOS

## Problem

`FileLock.lock()` (`jutils-plugin`, `de.df.jutils.plugin.io.FileLock`) deletes an existing lock file in
`java.io.tmpdir` and opens a new one. Deleting fails only on Windows while another process holds the file open; on
Linux and macOS it succeeds, so a second instance always gets the "lock". The lock is keyed on the name string the caller
passes, so two spellings of the same path give two locks. JAuswertung uses it to prevent opening the same competition
twice (`CorePlugin.getLock`) and for the "ForceSingleInstance" preference; outside Windows both do nothing, and the
last save wins.

Found by the architecture review of 2026-12-18.

## Proposal

`FileChannel.tryLock` on the lock file, keyed on the canonical path, and never delete a lock file someone may hold;
alphatimer's `LockFile` is a working model.

## Acceptance criteria

- A second `FileLock` on the same file fails while the first is held, on Linux too (test).
- After `unlock()` or the end of the holding process the lock can be taken again.
