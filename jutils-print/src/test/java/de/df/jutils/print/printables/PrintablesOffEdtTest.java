package de.df.jutils.print.printables;

import static de.df.jutils.print.printables.SwingThreadRecorder.a4;
import static de.df.jutils.print.printables.SwingThreadRecorder.graphics;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jutils.print.PageMode;

class PrintablesOffEdtTest {

    private SwingThreadRecorder recorder;

    @BeforeEach
    void installRecorder() throws Exception {
        recorder = new SwingThreadRecorder();
    }

    @AfterEach
    void removeRecorder() throws Exception {
        recorder.close();
    }

    @Test
    void componentPagePrintableLaysOutAndPaintsOnTheEdt() throws Exception {
        JPanel panel = recorder.panel();

        new ComponentPagePrintable(true, panel).print(graphics(), a4(), 0);

        assertEquals(List.of(), recorder.violations());
    }

    @Test
    void componentPackingPrintableLaysOutAndPaintsOnTheEdt() throws Exception {
        JPanel first = recorder.panel();
        JPanel second = recorder.panel();

        new ComponentPackingPrintable(first, second).print(graphics(), a4(), 0);

        assertEquals(List.of(), recorder.violations());
    }

    @Test
    void multiOnPagePrintableBuildsItsPanelsOnTheEdt() throws Exception {
        AComponentMultiOnPagePrintable printable = new AComponentMultiOnPagePrintable(PageMode.FOUR_PER_PAGE) {
            @Override
            public JComponent getPanel(int page, int offset) {
                recorder.record("getPanel");
                return offset == 0 ? new JPanel() : null;
            }

            @Override
            public boolean pageExists(int page) {
                return page == 0;
            }
        };

        printable.print(graphics(), a4(), 0);

        assertEquals(List.of(), recorder.violations());
    }

    @Test
    void textTablePrintableReadsAndPaintsTheTableOnTheEdt() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        JTable[] table = new JTable[1];
        SwingUtilities.invokeAndWait(() -> table[0] = new RecordingTable());
        TextTablePrintable printable = new TextTablePrintable(table[0], null);

        printable.print(graphics(), a4(), 0);

        assertEquals(List.of(), recorder.violations());
    }

    private final class RecordingTable extends JTable {

        RecordingTable() {
            super(new DefaultTableModel(new Object[][] { { "Name:", "Wert" }, { "Ort:", "Halle" } },
                    new Object[] { "", "" }));
        }

        @Override
        public TableColumnModel getColumnModel() {
            recorder.record("getColumnModel");
            return super.getColumnModel();
        }

        @Override
        protected JTableHeader createDefaultTableHeader() {
            return new JTableHeader(columnModel) {
                @Override
                public void paint(Graphics g) {
                    recorder.record("header.paint");
                    super.paint(g);
                }
            };
        }
    }
}
