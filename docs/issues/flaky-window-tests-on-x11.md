# Two window tests fail intermittently on a real X11/XWayland desktop

## Problem

On GNOME with XWayland, these tests in `jutils-swing` fail in some runs and pass in others, without any code change:

- `WindowUtilsPackWhenOpenedTest.openedDialogIsPackedAgain`: the dialog is 37 px higher than its preferred size, e.g.
  expected 42×34, actual 42×71. 37 px is the height guessed by AWT for the title bar on Mutter.
- `WindowPositionMemoryTest.positionOfTheShownDialogIsStoredWhenItMoves`: the stored position is missing (`-1`).

`WindowPositionMemoryTest.withoutStoredPositionTheDialogIsCenteredOnItsParent` fails as well, but rarely: in 2 of 130
runs of the module on `main` (expected 277 or 259, actual 240). It is still enabled.

The first two tests are disabled with `@Disabled` because a failure breaks `mvn verify`, which is required before a branch is
finished.

## Likely cause

Both tests check the window after a fixed event (`windowOpened`, one flushed EDT event), while the window manager reports
the insets and the position asynchronously. The first one may also show a real gap in `WindowUtils.packWhenOpened`: it
packs once when the window is opened, which can be before the real insets are known.

## Acceptance criteria

- Both tests are enabled again and pass in 50 consecutive runs on a GNOME/XWayland desktop.
- It is clarified whether `packWhenOpened` has to react to insets that arrive after `windowOpened`.
