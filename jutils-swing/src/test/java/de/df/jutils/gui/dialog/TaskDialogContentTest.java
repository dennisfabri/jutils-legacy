package de.df.jutils.gui.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JTextArea;

import org.junit.jupiter.api.Test;

class TaskDialogContentTest {

    private final List<TaskDialogButton> pressed = new ArrayList<>();
    private int detailsToggled;

    private final TaskDialogContent content = new TaskDialogContent(pressed::add, () -> detailsToggled++);

    @Test
    void lineBreaksBecomeHtmlBreaks() {
        assertEquals("<html>first<br>second</html>", TaskDialogContent.toHtml("first\nsecond"));
    }

    @Test
    void htmlIsNotWrappedTwice() {
        assertEquals("<html><b>bold</b></html>", TaskDialogContent.toHtml("<html><b>bold</b></html>"));
    }

    @Test
    void blankTextHidesItsLabel() {
        content.setText("text");
        content.setText("  ");

        assertFalse(content.getTextLabel().isVisible());
    }

    @Test
    void instructionIsShownAsHtml() {
        content.setInstruction("question?");

        assertTrue(content.getInstructionLabel().isVisible());
        assertEquals("<html>question?</html>", content.getInstructionLabel().getText());
    }

    @Test
    void iconLabelIsHiddenWithoutIcon() {
        content.setIcon(null);

        assertFalse(content.getIconLabel().isVisible());
    }

    @Test
    void buttonsReportTheirValue() {
        content.setButtons(List.of(TaskDialogButton.YES, TaskDialogButton.NO));

        content.getButton(TaskDialogButton.NO).doClick();
        content.getButton(TaskDialogButton.YES).doClick();

        assertEquals(List.of(TaskDialogButton.NO, TaskDialogButton.YES), pressed);
    }

    @Test
    void replacedButtonsAreGone() {
        content.setButtons(List.of(TaskDialogButton.YES, TaskDialogButton.NO));
        content.setButtons(List.of(TaskDialogButton.CLOSE));

        assertNull(content.getButton(TaskDialogButton.YES));
    }

    @Test
    void detailsToggleIsHiddenWithoutDetails() {
        content.setDetails(null);

        assertFalse(content.getDetailsToggle().isVisible());
        assertFalse(content.isDetailsExpanded());
    }

    @Test
    void detailsAreCollapsedUntilToggled() {
        JTextArea details = new JTextArea();
        content.setDetails(details);

        assertTrue(content.getDetailsToggle().isVisible());
        assertFalse(content.isDetailsExpanded());

        content.getDetailsToggle().doClick();

        assertTrue(content.isDetailsExpanded());
        assertEquals(1, detailsToggled);
    }

    @Test
    void detailsToggleTextFollowsState() {
        content.setDetails(new JTextArea());
        String collapsed = content.getDetailsToggle().getText();

        content.setDetailsExpanded(true);

        assertFalse(collapsed.equals(content.getDetailsToggle().getText()));
    }
}
