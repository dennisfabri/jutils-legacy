# The status bar may keep showing a print job that has ended

## Problem

`PrintQueue.print(PrinterJob)` (`jutils-print`) adds the job under the lock and calls `notifyJobAdded` after releasing
it, because callbacks may wait for the EDT. The printer thread can take, print and finish the job in between, so a
listener may receive `jobAdded` after the last `jobFinished`.

JAuswertung's `PrintQueueStatus` shows the text for `jobAdded` and clears it in `jobFinished`. In that order the status
bar keeps "printing" until the next job ends. The window is short and needs a job that ends or fails at once. Found by
reading in the code review of 2026-12-21, not reproduced.

## Proposal

Deliver all callbacks in the order of the queue's state changes, without holding the queue's lock: put the
notifications into a queue of their own that one thread at a time drains, or let the printer thread send `jobAdded` too.

## Acceptance criteria

- A test in which the added job ends before `print` returns receives no `jobAdded` after the last `jobFinished`.
- Callbacks may still wait for the EDT while the EDT adds a job (`PrintQueueTest`).
