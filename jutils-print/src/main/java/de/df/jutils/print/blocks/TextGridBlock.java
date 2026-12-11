package de.df.jutils.print.blocks;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Lines of text in left-aligned columns. Each column is as wide as its widest cell; columns are separated by one
 * dialog unit. A centered row spans all columns.
 */
public final class TextGridBlock implements PrintBlock {

    private sealed interface Row permits Cells, Centered, Gap {
    }

    private record Cells(List<String> texts) implements Row {
    }

    private record Centered(String text) implements Row {
    }

    private record Gap(int dialogUnits) implements Row {
    }

    private final Font font;
    private final List<Row> rows = new ArrayList<>();

    public TextGridBlock(Font font) {
        this.font = font;
    }

    public TextGridBlock addRow(String... cells) {
        rows.add(new Cells(List.of(cells)));
        return this;
    }

    public TextGridBlock addCenteredRow(String text) {
        rows.add(new Centered(text));
        return this;
    }

    public TextGridBlock addGap(int dialogUnits) {
        rows.add(new Gap(dialogUnits));
        return this;
    }

    public List<PlacedText> layout(FontMetrics metrics, double width) {
        double[] columnX = columnPositions(metrics);
        List<PlacedText> placed = new ArrayList<>();
        double top = 0;
        for (Row row : rows) {
            switch (row) {
            case Cells cells -> {
                for (int x = 0; x < cells.texts().size(); x++) {
                    placed.add(new PlacedText(cells.texts().get(x), columnX[x], top + metrics.getAscent()));
                }
                top += metrics.getHeight();
            }
            case Centered centered -> {
                double x = (width - metrics.stringWidth(centered.text())) / 2;
                placed.add(new PlacedText(centered.text(), x, top + metrics.getAscent()));
                top += metrics.getHeight();
            }
            case Gap gap -> top += DialogUnits.vertical(metrics, gap.dialogUnits());
            }
        }
        return placed;
    }

    private double[] columnPositions(FontMetrics metrics) {
        int columns = rows.stream().filter(Cells.class::isInstance).mapToInt(r -> ((Cells) r).texts().size()).max()
                .orElse(0);
        double[] widths = new double[columns];
        for (Row row : rows) {
            if (row instanceof Cells cells) {
                for (int x = 0; x < cells.texts().size(); x++) {
                    widths[x] = Math.max(widths[x], metrics.stringWidth(cells.texts().get(x)));
                }
            }
        }
        double[] positions = new double[columns];
        double gap = DialogUnits.horizontal(metrics, 1);
        for (int x = 1; x < columns; x++) {
            positions[x] = positions[x - 1] + widths[x - 1] + gap;
        }
        return positions;
    }

    public double getHeight(FontMetrics metrics) {
        double height = 0;
        for (Row row : rows) {
            height += row instanceof Gap gap ? DialogUnits.vertical(metrics, gap.dialogUnits()) : metrics.getHeight();
        }
        return height;
    }

    private Font fontFor(Graphics2D g) {
        return font != null ? font : g.getFont();
    }

    @Override
    public double getHeight(Graphics2D g, double width) {
        return getHeight(g.getFontMetrics(fontFor(g)));
    }

    @Override
    public void paint(Graphics2D g, double width) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setFont(fontFor(g2));
        g2.setColor(Color.BLACK);
        for (PlacedText text : layout(g2.getFontMetrics(), width)) {
            g2.drawString(text.text(), (float) text.x(), (float) text.baseline());
        }
        g2.dispose();
    }
}
