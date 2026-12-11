package com.blogspot.rabbithole;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Rectangle;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.DefaultListCellRenderer;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import de.df.jutils.gui.jlist.ModifiableListModel;

class JSmoothListTest {

    @Test
    void dragAnimationRendersCellsOnlyOnTheEventDispatchThread() throws Exception {
        Set<String> foreignThreads = ConcurrentHashMap.newKeySet();
        ModifiableListModel<String> model = new ModifiableListModel<>(new String[] { "A", "B", "C", "D" });
        JSmoothList<String>[] list = new JSmoothList[1];

        SwingUtilities.invokeAndWait(() -> {
            list[0] = new JSmoothList<>(model);
            list[0].setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    if (!SwingUtilities.isEventDispatchThread()) {
                        foreignThreads.add(Thread.currentThread().getName());
                    }
                    return super.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
                }
            });
            list[0].setSize(100, 200);
            list[0].setSelectedIndex(1);
            drag(list[0], 1);
        });

        for (int x = 0; x < 20; x++) {
            int index = x;
            SwingUtilities.invokeAndWait(() -> model.setValueAt(index % 4, "Name " + index));
            Thread.sleep(25);
        }

        assertEquals(Set.of(), foreignThreads);
    }

    private static void drag(JSmoothList<String> list, int index) {
        Rectangle cell = list.getCellBounds(index, index);
        int x = cell.x + 5;
        int y = cell.y + cell.height / 2;
        JSmoothList.Listener<?> listener = Arrays.stream(list.getMouseMotionListeners())
                .filter(JSmoothList.Listener.class::isInstance)
                .map(JSmoothList.Listener.class::cast)
                .findFirst()
                .orElseThrow();
        listener.mousePressed(mouseEvent(list, MouseEvent.MOUSE_PRESSED, x, y));
        listener.mouseDragged(mouseEvent(list, MouseEvent.MOUSE_DRAGGED, x, y + 1));
        listener.mouseReleased(mouseEvent(list, MouseEvent.MOUSE_RELEASED, x, y + 1));
    }

    private static MouseEvent mouseEvent(JSmoothList<String> list, int id, int x, int y) {
        return new MouseEvent(list, id, System.currentTimeMillis(), InputEvent.BUTTON1_DOWN_MASK, x, y, x, y, 1,
                false, MouseEvent.NOBUTTON);
    }
}
