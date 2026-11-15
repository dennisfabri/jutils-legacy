# Properties files use \uXXXX escapes

`jutils-common/src/main/resources/jutils_de.properties` (14) and `jutils.properties` (2) write non-ASCII characters as
`\uXXXX` escapes, while `jutils-fontchooser`'s `fontchooser_de.properties` is already plain UTF-8, as `AGENTS.md` asks.

Since Java 9, `ResourceBundle.getBundle` reads properties files as UTF-8 (`PropertyResourceBundle`), and `JUtilsI18n`
and `ResourceBundleUIProvider` load them that way. A file that is not valid UTF-8 silently falls back to ISO-8859-1, so
a wrong encoding shows up as garbled umlauts, not as an error.

Convert both files to UTF-8 without escapes and add a test that a known German text with `ä`/`ß` comes back correctly.

## Done when

No properties file in the project contains `\uXXXX` escapes and the texts show correctly in JAuswertung.
