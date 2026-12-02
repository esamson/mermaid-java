package com.aresstack.mermaid.render;

import com.aresstack.Mermaid;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.image.BufferedImage;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

public final class RenderSupport {

    private static final String SVG_NAMESPACE = "http://www.w3.org/2000/svg";

    private static final int MIN_IMAGE_DIMENSION = 1;
    private static final int MAX_IMAGE_DIMENSION = 8000;
    private static final int MIN_CONTENT_PIXELS = 50;

    private static final DocumentBuilder SVG_DOCUMENT_BUILDER = createSvgDocumentBuilder();

    private RenderSupport() {}

    public static void assertRendersAndRasterizes(String id, String source) {
        String svg = Mermaid.render(source);
        assertNotNull(svg, id + ": render returned null");
        BufferedImage image = Mermaid.renderToImage(source);
        assertNotNull(image, id + ": renderToImage returned null");
        assertRendered(id, svg, image);
    }

    static void assertSvgDocument(String id, String svg) {
        if (svg == null) {
            fail(id + ": SVG is null");
        }
        try {
            Document document = SVG_DOCUMENT_BUILDER.parse(new InputSource(new StringReader(svg)));
            Element root = document.getDocumentElement();
            if (root == null) {
                fail(id + ": no document element");
            }
            if (!"svg".equals(root.getLocalName()) || !SVG_NAMESPACE.equals(root.getNamespaceURI())) {
                fail(id + ": document element must be svg in " + SVG_NAMESPACE);
            }
        } catch (Exception e) {
            fail(id + ": invalid XML: " + e.getMessage());
        }
    }

    /** Content pixels use the same rule as {@link com.aresstack.Mermaid#autoCrop}. */
    static void assertContentImage(String id, BufferedImage image) {
        if (image == null) {
            fail(id + ": image is null");
        }
        int width = image.getWidth();
        int height = image.getHeight();
        if (width < MIN_IMAGE_DIMENSION
                || width > MAX_IMAGE_DIMENSION
                || height < MIN_IMAGE_DIMENSION
                || height > MAX_IMAGE_DIMENSION) {
            fail(id + ": image dimensions out of range: " + width + "x" + height);
        }
        int contentPixels = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (isContentPixel(image.getRGB(x, y))) {
                    contentPixels++;
                }
            }
        }
        if (contentPixels < MIN_CONTENT_PIXELS) {
            fail(id + ": too few content pixels: " + contentPixels);
        }
    }

    static void assertRendered(String id, String svg, BufferedImage image) {
        if (svg == null) {
            fail(id + ": render returned null");
        }
        assertSvgDocument(id, svg);
        if (image == null) {
            fail(id + ": renderToImage returned null");
        }
        assertContentImage(id, image);
    }

    /**
     * Same rule as private {@code isContentPixel} in {@link com.aresstack.Mermaid} used by
     * {@link com.aresstack.Mermaid#autoCrop}.
     */
    private static boolean isContentPixel(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 10) {
            return false;
        }
        int red = (argb >> 16) & 0xFF;
        int green = (argb >> 8) & 0xFF;
        int blue = argb & 0xFF;
        return red < 250 || green < 250 || blue < 250;
    }

    private static DocumentBuilder createSvgDocumentBuilder() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            return factory.newDocumentBuilder();
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
}