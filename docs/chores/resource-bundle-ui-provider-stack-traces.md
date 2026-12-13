# `ResourceBundleUIProvider` prints stack traces for missing resources

## Current state

`ResourceBundleUIProvider` (`jutils-i18n`) catches `RuntimeException` in `getBundle`, `getString` and `getIcon` and calls
`printStackTrace()` before falling back (`null` bundle, the last part of the key, `null` icon). Every optional key that a
caller simply does not provide, such as the `.icon` keys of the wizard buttons (`de.dm.wizard.next.icon`, …), prints a
full stack trace to stderr. In JAuswertung stderr is redirected to the log, so the log fills with stack traces for
expected situations.

This breaks the rule in `AGENTS.md` (no `printStackTrace()`), but it does not change behaviour; the fallbacks work.

## Goal

- Missing optional resources (icons) are not reported at all; a missing text key may be logged once at a low level
  without a stack trace, if that is useful for finding untranslated keys.
- No `printStackTrace()` in the class; catch `MissingResourceException` instead of every `RuntimeException`.
- The fallbacks stay as they are.
