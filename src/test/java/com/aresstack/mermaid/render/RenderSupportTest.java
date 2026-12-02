package com.aresstack.mermaid.render;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RenderSupportTest {

    private static final String MINIMAL_SVG =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                    + "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>";

    /** Opaque black; counts as content under the same rule as {@link com.aresstack.Mermaid#autoCrop}. */
    private static final int CONTENT_PIXEL = 0xFF000000;

    private static BufferedImage imageWithContentPixels(int width, int height, int contentPixelCount) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int placed = 0;
        outer:
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (placed >= contentPixelCount) {
                    break outer;
                }
                image.setRGB(x, y, CONTENT_PIXEL);
                placed++;
            }
        }
        return image;
    }

    @Test
    @DisplayName("valid minimal SVG in SVG namespace passes")
    void validMinimalSvgPasses() {
        assertDoesNotThrow(() -> RenderSupport.assertSvgDocument("minimal-ok", MINIMAL_SVG));
    }

    @Test
    @DisplayName("null SVG fails with id-prefixed message")
    void nullSvgFails() {
        String id = "fixture-null";
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertSvgDocument(id, null));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("malformed XML fails with id-prefixed message")
    void malformedXmlFails() {
        String id = "fixture-bad-xml";
        AssertionFailedError error = assertThrows(
                AssertionFailedError.class,
                () -> RenderSupport.assertSvgDocument(id, "<svg xmlns=\"http://www.w3.org/2000/svg\"><unclosed"));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("non-svg root fails with id-prefixed message")
    void nonSvgRootFails() {
        String id = "fixture-not-svg";
        AssertionFailedError error = assertThrows(
                AssertionFailedError.class,
                () -> RenderSupport.assertSvgDocument(
                        id, "<?xml version=\"1.0\"?><html xmlns=\"http://www.w3.org/1999/xhtml\"></html>"));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("svg root outside SVG namespace fails with id-prefixed message")
    void svgOutsideNamespaceFails() {
        String id = "fixture-svg-no-ns";
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertSvgDocument(id, "<svg></svg>"));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("parser does not require external DTD fetch")
    void svgWithDoctypeParsesWithoutNetwork() {
        String id = "fixture-doctype";
        String svg = "<?xml version=\"1.0\"?>"
                + "<!DOCTYPE svg PUBLIC \"-//W3C//DTD SVG 1.1//EN\""
                + " \"http://www.w3.org/Graphics/SVG/1.1/DTD/svg11.dtd\">"
                + "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>";
        assertDoesNotThrow(() -> RenderSupport.assertSvgDocument(id, svg));
    }

    @Test
    @DisplayName("exactly 50 content pixels passes")
    void fiftyContentPixelsPasses() {
        BufferedImage image = imageWithContentPixels(10, 10, 50);
        assertDoesNotThrow(() -> RenderSupport.assertContentImage("fifty-ok", image));
    }

    @Test
    @DisplayName("49 content pixels fails with id-prefixed message")
    void fortyNineContentPixelsFails() {
        String id = "forty-nine";
        BufferedImage image = imageWithContentPixels(10, 10, 49);
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertContentImage(id, image));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("1x8000 strip with enough content passes")
    void oneByEightThousandPasses() {
        BufferedImage image = imageWithContentPixels(1, 8000, 50);
        assertDoesNotThrow(() -> RenderSupport.assertContentImage("strip-8000", image));
    }

    @Test
    @DisplayName("1x8001 strip fails with id-prefixed message")
    void oneByEightThousandOneFails() {
        String id = "strip-8001";
        BufferedImage image = imageWithContentPixels(1, 8001, 50);
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertContentImage(id, image));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("null image fails with id-prefixed message")
    void nullImageFails() {
        String id = "null-image";
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertContentImage(id, null));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("fully transparent image fails with id-prefixed message")
    void fullyTransparentImageFails() {
        String id = "transparent";
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertContentImage(id, image));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("near-white image fails with id-prefixed message")
    void nearWhiteImageFails() {
        String id = "near-white";
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        int nearWhite = 0xFFFEFEFE;
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                image.setRGB(x, y, nearWhite);
            }
        }
        AssertionFailedError error =
                assertThrows(AssertionFailedError.class, () -> RenderSupport.assertContentImage(id, image));
        assertTrue(error.getMessage().startsWith(id + ":"), error.getMessage());
    }

    @Test
    @DisplayName("assertRendered null SVG uses render returned null message")
    void assertRenderedNullSvgFails() {
        String id = "null-svg-rendered";
        AssertionFailedError error = assertThrows(
                AssertionFailedError.class,
                () -> RenderSupport.assertRendered(id, null, imageWithContentPixels(10, 10, 50)));
        assertTrue(error.getMessage().startsWith(id + ": render returned null"), error.getMessage());
    }

    @Test
    @DisplayName("assertRendered null image uses renderToImage returned null message")
    void assertRenderedNullImageFails() {
        String id = "null-image-rendered";
        AssertionFailedError error = assertThrows(
                AssertionFailedError.class, () -> RenderSupport.assertRendered(id, MINIMAL_SVG, null));
        assertTrue(error.getMessage().startsWith(id + ": renderToImage returned null"), error.getMessage());
    }

    @Test
    @DisplayName("assertRendered valid svg and image passes")
    void assertRenderedPasses() {
        assertDoesNotThrow(
                () -> RenderSupport.assertRendered("rendered-ok", MINIMAL_SVG, imageWithContentPixels(10, 10, 50)));
    }
}