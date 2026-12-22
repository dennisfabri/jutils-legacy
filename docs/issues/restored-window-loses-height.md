# A window that was closed maximized gets lower with every start

## Problem

On GNOME with Wayland (the programs run through XWayland), a window that opens maximized is restored with the right
position and width, but its height is 37 px too small. That is the height of one title bar. The loss adds up, because the reduced bounds
are stored again: 723 → 686 px and 776 → 739 px after one start each, 665 px after two more. Restoring within one session
is exact, so only the bounds taken over from the previous start are affected.

The bounds are stored and restored by `WindowStateMemory` (`jutils-swing`). Found in the UI test run of 2026-12-21 with
JAuswertung, reproduced on every start. X11 and Windows were not tested. Whether the fault existed before
`WindowStateMemory` has not been checked.

## Proposal

Find out first where the height gets lost. The assumption is that `restore` sets the bounds including the title bar
before the window has its decoration, and the frame is maximized before the insets are known. In that case, set or
correct the normal bounds once the insets are known, or store them without the insets.

The fault needs a window manager; it does not show on a bare X server.

## Acceptance criteria

- On GNOME with Wayland, a window that is closed maximized and restored after the next start has its earlier height, also
  after several starts.
- Position, width and the screen of a maximized window are still remembered (`WindowStateMemoryTest`).
