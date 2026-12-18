# Vendored third-party code is unowned

## Finding

About 5.6k of 32k lines are copied third-party code: SwingX autocomplete (2.5k), rabbithole and xswing (2.2k), `skt`
(0.5k) in `jutils-swing/src/main/java/{org,com,skt}`, easyprint (0.45k) in `jutils-print/src/main/java/com/eit`. It is
excluded from doclint and mostly untested, so JDK or FlatLaf changes break it unpredictably.

Found by the architecture review of 2026-12-18.

## Suggested approach

List the vendored classes JAuswertung actually reaches and delete the rest; extend `DemoTabsTest` as a smoke test for
what stays.

## Done when

Only vendored classes with a known user remain, each covered by at least a smoke test.
