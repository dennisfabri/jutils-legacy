package de.df.jutils.print.blocks;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

/**
 * One line of labels, each followed by a line to write on. The lines share the width left over by the labels in
 * proportion to their weights; a line with a preset value is at least as wide as the value, which is centered on it.
 */
public final class SignatureLineBlock implements PrintBlock {

    public record Layout(List<PlacedText> texts, List<PlacedLine> lines) {
    }

    private record Field(String label, int weight, String value) {
    }

    private final Font font;
    private final int topGap;
    private final List<Field> fields = new ArrayList<>();

    public SignatureLineBlock(Font font, int topGapInDialogUnits) {
        this.font = font;
        this.topGap = topGapInDialogUnits;
    }

    public SignatureLineBlock addField(String label, int weight) {
        return addField(label, weight, null);
    }

    public SignatureLineBlock addField(String label, int weight, String value) {
        fields.add(new Field(label, weight, value));
        return this;
    }

    public Layout layout(FontMetrics metrics, double width) {
        double gap = DialogUnits.horizontal(metrics, 1);
        double fixed = 0;
        int weights = 0;
        for (Field field : fields) {
            fixed += metrics.stringWidth(field.label()) + valueWidth(metrics, field);
            weights += field.weight();
        }
        fixed += gap * Math.max(0, 2 * fields.size() - 1);
        double free = Math.max(0, width - fixed);

        double top = DialogUnits.vertical(metrics, topGap);
        double baseline = top + metrics.getAscent();
        double lineY = top + metrics.getHeight() - 1;

        List<PlacedText> texts = new ArrayList<>();
        List<PlacedLine> lines = new ArrayList<>();
        double x = 0;
        for (Field field : fields) {
            texts.add(new PlacedText(field.label(), x, baseline));
            x += metrics.stringWidth(field.label()) + gap;
            double length = valueWidth(metrics, field) + (weights == 0 ? 0 : free * field.weight() / weights);
            lines.add(new PlacedLine(x, x + length, lineY));
            if (field.value() != null) {
                texts.add(new PlacedText(field.value(), x + (length - valueWidth(metrics, field)) / 2, baseline));
            }
            x += length + gap;
        }
        return new Layout(texts, lines);
    }

    private static double valueWidth(FontMetrics metrics, Field field) {
        return field.value() == null ? 0 : metrics.stringWidth(field.value());
    }

    public double getHeight(FontMetrics metrics) {
        return DialogUnits.vertical(metrics, topGap) + metrics.getHeight();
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
        Layout layout = layout(g2.getFontMetrics(), width);
        for (PlacedText text : layout.texts()) {
            g2.drawString(text.text(), (float) text.x(), (float) text.baseline());
        }
        for (PlacedLine line : layout.lines()) {
            g2.draw(new Line2D.Double(line.x1(), line.y(), line.x2(), line.y()));
        }
        g2.dispose();
    }
}
