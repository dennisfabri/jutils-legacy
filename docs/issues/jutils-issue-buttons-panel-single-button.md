# `createButtonsPanel` fails with a single button

## Problem

`FormLayoutUtils.createButtonsPanel(JComponent... buttons)` (`jutils-swing`) always puts all button columns into one
column group:

```java
layout.setColumnGroups(new int[][] { group });
```

JGoodies Forms rejects a group with fewer than two columns. With one button the call throws
`IllegalArgumentException: Each indice group must contain at least two indices`, so the window that builds the panel
cannot be created at all.

Found in JAuswertung: `JBrokenTimelimitsFrame` calls `createButtonsPanel(close)` with only a close button and fails to
open (also on `main`). Found while taking screenshots for the window-scaling work.

## Proposal

Set the column group only when there are at least two buttons. A single button needs no group.

## Acceptance criteria

- `createButtonsPanel(oneButton)` returns a panel holding the button, without an exception (test).
- With two or more buttons, the buttons keep equal widths as today.
- JAuswertung's `JBrokenTimelimitsFrame` opens once the fixed jutils is installed.
