package com.eit.easyprint;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.print.Book;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.io.StringReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.text.Document;
import javax.swing.text.EditorKit;
import javax.swing.text.StyledEditorKit;

import de.df.jutils.gui.util.EDTUtils;

public class TextPrintable implements Printable {
    private static final Logger log = LoggerFactory.getLogger(TextPrintable.class);

    private final String text;
    private final Font font;
    private Book pages;

    public TextPrintable(String text, Font f) {
        this.text = text;
        this.font = f;
    }

    @Override
    public int print(Graphics g, PageFormat pf, int index) throws PrinterException {
        PrinterException[] error = new PrinterException[1];
        int result = EDTUtils.executeOnEDTwithReturn(() -> {
            try {
                return printOnEdt(g, pf, index);
            } catch (PrinterException e) {
                error[0] = e;
                return NO_SUCH_PAGE;
            }
        });
        EDTUtils.sleep();
        if (error[0] != null) {
            throw error[0];
        }
        return result;
    }

    private int printOnEdt(Graphics g, PageFormat pf, int index) throws PrinterException {
        if (pages == null) {
            pages = createPlainPageable(text, pf, font);
        }
        try {
            return pages.getPrintable(index).print(g, pf, 0);
        } catch (RuntimeException re) {
            return NO_SUCH_PAGE;
        }
    }

    /**
     * Print the plain text given as String parameter.
     * 
     * @param content html code that should be printed
     * @param pf      format of the page
     */
    private static Book createPlainPageable(String content, PageFormat pf, Font font) {
        // create the TextPane and install the printable editor kit
        PrintableTextPane component = new PrintableTextPane();
        if (font != null) {
            component.setFont(font);
        }
        EditorKit editorKit = new StyledEditorKit();
        component.setEditorKit(editorKit);

        // read in the text given as parameter
        Document doc = editorKit.createDefaultDocument();
        try {
            editorKit.read(new StringReader(content), doc, 0);
        } catch (Exception e) {
            log.error("Could not read text for printing", e);
        }
        component.setDocument(doc);

        // now perform the printing
        return new PageFactory(component, pf).getPages();
    }

}
