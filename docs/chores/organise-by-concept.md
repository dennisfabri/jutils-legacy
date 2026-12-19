# jutils-legacy is not organised by concept

## Finding

The modules are sliced by technology and hold a mix: `jutils-swing` has 141 of 277 files (59 % of the code), including
vendored third-party code ([vendored-code.md](vendored-code.md)); `de.df.jutils.io` is split over two modules and
`de.df.jutils.gui` over three; `jutils-io` depends on `jutils-swing`. JAuswertung imports 168 distinct jutils
classes of 226 outside the demo; the README calls the project "Unsortierte Sammlung von Java-Klassen". The "generic
library" rule is already broken where it matters ([print-manager-global-state.md](print-manager-global-state.md)).
Nobody can say what `jutils-swing` is for, so nothing in it can be deleted or replaced with a bounded blast radius.

Found by the overall architecture review of 2026-12-19 (S6); see
`JAuswertung-Project/docs/architecture/README.md`.

## Suggested approach

After the modules have moved into JAuswertung's reactor (`JAuswertung-Project/docs/architecture/merge-jutils-into-jauswertung.md`),
reclassify the code into four parts:

- **Application platform** (plugin framework, wizard, print pipeline): owned by JAuswertung, free to use its terms.
- **UI kit**: the classes AlphaTiming also needs (`alphatimer/docs/chores/ui-depends-on-jutils-swing.md`).
- **Standard-library candidates**: CSV to a maintained library, `StringTools` and functional helpers to the JDK or
  commons-lang3.
- **Dead code**: whatever no project references.

## Done when

Every remaining class belongs to one of the parts, and unused classes are deleted.
