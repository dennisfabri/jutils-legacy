# Print error title keys are missing from both bundles

## Problem

`jutils-print/src/main/java/de/df/jutils/print/PrintQueue.java` builds the title of a failed print job from three keys:

| Line | Key |
|---|---|
| 238 | `de.dm.print.error.io.title` |
| 243 | `de.dm.print.error.abort.title` |
| 248 | `de.dm.print.error.general.title` |

None of them exists in `jutils-common/src/main/resources/jutils.properties` or `jutils_de.properties`; only the
`.text` and `.note` keys do. `JUtilsI18n.get` falls back to the key itself, so listeners notified through
`notifyJobError` receive the raw key, e.g. "de.dm.print.error.io.title", as the title shown to the user.

## Proposal

Add the three `.title` keys to both bundles, e.g.:

| Key | English | German |
|---|---|---|
| `de.dm.print.error.io.title` | Printer communication error | Kommunikationsfehler mit dem Drucker |
| `de.dm.print.error.abort.title` | Print job cancelled | Druckauftrag abgebrochen |
| `de.dm.print.error.general.title` | Print error | Druckfehler |

## Acceptance criteria

- All three `.title` keys exist in `jutils.properties` (English) and `jutils_de.properties` (German).
- A failed print job reported by `PrintQueue` carries a readable title in both languages.
