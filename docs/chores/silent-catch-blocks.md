# Silent catch blocks

## Finding

36 `catch` blocks in the main sources are empty or hold only a comment, mostly "Nothing to do", so a failure there leaves
no trace:

| Module | File (below `src/main/java`) | Blocks |
| --- | --- | --- |
| `jutils-common` | `de/df/jutils/io/FileUtils.java` | 4 |
| `jutils-fontchooser` | `de/df/jutils/gui/fontchooser/JFontChooser.java` | 1 |
| `jutils-i18n` | `de/df/jutils/resourcebundle/MultipleResourceBundle.java` | 1 |
| `jutils-io` | `de/df/jutils/io/PdfOutput.java` | 1 |
| `jutils-plugin` | `de/df/jutils/plugin/PluginManager.java` | 3 |
| `jutils-plugin` | `de/df/jutils/plugin/io/FileLock.java` | 2 |
| `jutils-print` | `de/df/jutils/print/JPrintPreview.java` | 1 |
| `jutils-swing` | `com/blogspot/rabbithole/AbstractComponentDecorator.java` | 1 |
| `jutils-swing` | `de/df/jutils/gui/JDoubleField.java` | 1 |
| `jutils-swing` | `de/df/jutils/gui/JGlassPane.java` | 1 |
| `jutils-swing` | `de/df/jutils/gui/JIntSpinner.java` | 2 |
| `jutils-swing` | `de/df/jutils/gui/awt/ProgressSplashWindow.java` | 2 |
| `jutils-swing` | `de/df/jutils/gui/jtable/JTableUtils.java` | 1 |
| `jutils-swing` | `de/df/jutils/gui/renderer/AlignmentCellRenderer.java` | 3 |
| `jutils-swing` | `de/df/jutils/gui/util/DesignInit.java` | 4 |
| `jutils-swing` | `de/df/jutils/gui/window/JAboutDialog.java` | 2 |
| `jutils-swing` | `de/df/jutils/gui/window/JOptionsDialog.java` | 2 |
| `jutils-swing` | `de/df/jutils/gui/window/JOptionsFrame.java` | 2 |
| `jutils-swing` | `de/df/jutils/gui/window/JProgressDialog.java` | 1 |
| `jutils-swing` | `skt/swing/scroll/ScrollGlassPane.java` | 1 |

Two `printStackTrace(PrintWriter)` calls are left as well: `DemoFrame.createSafely` (`jutils-demo`) and
`TaskDialogs.stackTrace` (`jutils-swing`). Both turn the stack trace into text that is shown to the user.

Found by the architecture review of 2026-12-18; the catches in the print path that ended printouts early are fixed.

## Suggested approach

Look at each block and decide: handle the failure or pass it on, log it with SLF4J, or keep it with a comment that gives
the reason (e.g. a font directory that cannot be read). Check the two `printStackTrace` calls the same way. Vendored
code (`com.blogspot`, `skt`) only as far as it stays, see [vendored-code.md](vendored-code.md).

## Done when

No `catch` block in the main sources is empty or says only "Nothing to do".
