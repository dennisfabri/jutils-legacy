# Vendored third-party code is unowned

## Finding

About 5.2k of 32k lines are copied third-party code: SwingX autocomplete with its helpers (2.1k), rabbithole and xswing
(2.2k), `skt` (0.5k) in `jutils-swing/src/main/java/{org,com,skt}`, easyprint (0.45k) in
`jutils-print/src/main/java/com/eit`. It is excluded from doclint and mostly untested, so JDK or FlatLaf changes break
it unpredictably. Every vendored package has a user in JAuswertung, so nothing else can be deleted.

- **Behaviour:** `DemoTabsTest` only builds the components. Nothing tests the completion in the combo box
  (`JCompletingComboBox`), the cell tooltip (`DataTipManager`), the scroll gesture (`ScrollGestureRecognizer`) or the
  EDT check (`CheckThreadViolationRepaintManager`).
- **Licences:** rabbithole (`AbstractComponentDecorator`) says "All Rights Reserved", `skt` names no licence at all.

Found by the architecture review of 2026-12-18.

## Suggested approach

Add a behaviour test for each of the four components above. Clarify the two licences; replace the code where that is not
possible.

Then move SwingX (`org.jdesktop`), xswing and `skt` into a module `jutils-vendored` below `jutils-swing`. The rest
stays:

- rabbithole in `jutils-swing`: `JSmoothList` needs `ModifiableListModel`, a Swing class that must not move to
  `jutils-common`.
- easyprint in `jutils-print`: `TextPrintable` needs `EDTUtils`.

## Done when

The four components have behaviour tests, the licence of all vendored code is clear, and `jutils-vendored` holds SwingX,
xswing and `skt`.
