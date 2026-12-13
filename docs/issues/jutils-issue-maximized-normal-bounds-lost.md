# Normal bounds of a maximized frame are lost

## Problem

`WindowStateMemory` (`jutils-swing`) writes the window state only when the window is closed or hidden (`store()`).
For a frame that is maximized at that moment it writes only the maximized flag and the screen; `x`, `y`, `width` and
`height` keep the values stored earlier, on the assumption that the frame was maximized directly after opening.

That assumption fails when the user changes the normal bounds in between:

1. The frame opens maximized (stored state from the last session).
2. The user un-maximizes it, then moves and resizes it.
3. The user maximizes it again and closes it.

The moved and resized bounds are never written. On the next start the frame opens maximized, and un-maximizing returns
it to the bounds of an older session instead of the ones the user chose last.

## Proposal

Track the normal bounds while the frame is not maximized: on `componentMoved`/`componentResized` (or on
`windowStateChanged`) remember the bounds whenever `getExtendedState() == Frame.NORMAL`, and write these remembered
bounds together with the maximized flag on close. Restoring stays as it is.

## Acceptance criteria

- Scenario above: after maximizing again and closing, the stored bounds are the ones set while the frame was not
  maximized (test).
- A frame maximized for its whole lifetime keeps the previously stored normal bounds, as today.
- A frame closed while not maximized stores its current bounds, as today.
