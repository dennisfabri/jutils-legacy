# EDT and print helpers swallow failures

## Problem

- `EDTUtils.PrintRunnable.run` (`jutils-swing`, `EDTUtils.java:340`) catches `PrinterException` with
  "Nothing to do" and leaves its result at `NO_SUCH_PAGE`. `EDTUtils.print` is used by `JTablePrintable.print`
  (`jutils-print`, line 83), so a page that fails to render ends the print job as if the document were shorter: a
  result list can come out truncated without any error.
- `EDTUtils.executeOnEDT` returns `false` on `InterruptedException` or `InvocationTargetException`; callers ignore it.
- In main sources: 68 "Nothing to do" catches, 47 `printStackTrace` calls and 64 generic catches, mostly in
  jutils-swing and jutils-print. `docs/chores/resource-bundle-ui-provider-stack-traces.md` covers one of them.

Found by the architecture review of 2026-12-18.

## Proposal

Rethrow `PrinterException` from `EDTUtils.print` (`PrintExecutor` already reports print failures); let
`executeOnEDT` propagate failures. Then go through the remaining catches per module with SLF4J.

## Acceptance criteria

- A printable that throws on page 2 makes the print job fail instead of printing one page (test).
