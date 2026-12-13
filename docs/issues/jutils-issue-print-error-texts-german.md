# Print error texts in the English bundle are German

## Problem

`jutils-common/src/main/resources/jutils.properties` is the English (default) bundle, but its six
`de.dm.print.error.*` keys carry the German texts, identical to `jutils_de.properties`:

| Key | Text in `jutils.properties` |
|---|---|
| `de.dm.print.error.abort.text` | Der Druckauftrag wurde abgerochen. |
| `de.dm.print.error.abort.note` | *(empty)* |
| `de.dm.print.error.general.text` | Der Druckauftrag ist fehlgeschlagen. |
| `de.dm.print.error.general.note` | Folgender Fehler wurde vom Betriebsystem übermittelt:\n\n{0} |
| `de.dm.print.error.io.text` | Die Kommunikation mit dem Drucker ist fehlgeschlagen. |
| `de.dm.print.error.io.note` | Folgender Fehler wurde vom Betriebsystem übermittelt:\n\n{0} |

Users with a non-German locale therefore see German messages when printing fails or is cancelled.

The German texts also contain two typos, in both files: "abgerochen" (should be "abgebrochen") and "Betriebsystem"
(should be "Betriebssystem").

## Proposal

- Translate the six texts in `jutils.properties` into English, e.g. "The print job was cancelled.", "The print job
  failed.", "Communication with the printer failed.", "The operating system reported the following error:\n\n{0}".
- Fix "abgerochen" and "Betriebsystem" in `jutils_de.properties`.

## Acceptance criteria

- `jutils.properties` contains no German text.
- The German texts in `jutils_de.properties` read "abgebrochen" and "Betriebssystem".
