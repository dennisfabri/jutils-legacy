# PrintManager is global state with JAuswertung concepts

## Finding

`PrintManager` (`jutils-print`, lines 25-61) has 14 mutable static fields: header and footer formats, font,
competition name, location, date and ad banners. Its API carries JAuswertung vocabulary (`setOrt`, `setDatum`,
`registerAds`, DLRG font names in `defaultFontNames`), against this project's "no JAuswertung domain concepts" rule.
`PageSetup` has 4 static fields, `PrintQueue` is a manual singleton. Print tests cannot be isolated, and AlphaServer
inherits all of it although it only uses a handful of utilities.

Found by the architecture review of 2026-12-18.

## Suggested approach

A `PrintContext` value (texts, font, banners) passed to `getFinalPrintable`; the static façade delegates to a default
context during the transition.

## Done when

`PrintManager` holds no static mutable state and no JAuswertung terms.
