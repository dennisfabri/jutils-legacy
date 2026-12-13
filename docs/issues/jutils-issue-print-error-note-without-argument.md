# Print error notes show a literal {0} and drop the exception

## Problem

`de.dm.print.error.general.note` and `de.dm.print.error.io.note` in `jutils-common/src/main/resources/jutils.properties`
and `jutils_de.properties` contain a `{0}` placeholder for the error the operating system reported:

```
de.dm.print.error.general.note = The operating system reported the following error:\n\n{0}
```

`jutils-print/src/main/java/de/df/jutils/print/PrintExecutor.java` looks these keys up without an argument:

| Line | Situation | Call |
|---|---|---|
| 73–79 | `ExecutionException` while creating the printable | `JUtilsI18n.get("de.dm.print.error.general.note")` |
| 128–131 | `PrinterIOException` | `JUtilsI18n.get("de.dm.print.error.io.note")` |
| 133–136 | `PrinterAbortException` | `JUtilsI18n.get("de.dm.print.error.abort.note")` |
| 138–141 | `PrinterException` | `JUtilsI18n.get("de.dm.print.error.general.note")` |

`MessageFormat` leaves an unmatched `{0}` as it is, so the warning dialog ends with a literal "{0}" instead of the
error message. The exception itself only goes to `printStackTrace()` (lines 74, 131, 136, 141), which `AGENTS.md`
does not allow; the user never sees what went wrong.

`PrintQueue` (`jutils-print/src/main/java/de/df/jutils/print/PrintQueue.java`, lines 238–250) already passes
`e.getMessage()` for the same keys.

## Proposal

- Pass the exception's message as the argument for `{0}` in all `.note` lookups of `PrintExecutor`, as
  `PrintQueue` does (for the `ExecutionException`, the message of its cause).
- Replace the `printStackTrace()` calls with handling that does not swallow the exception (e.g. logging, or
  passing it on to the caller), following the rules in `AGENTS.md`.

## Acceptance criteria

- No print error dialog shows a literal "{0}"; it shows the reported error message instead.
- `PrintExecutor` no longer calls `printStackTrace()`.
