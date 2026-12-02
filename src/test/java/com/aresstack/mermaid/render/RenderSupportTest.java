package com.aresstack.mermaid.render;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RenderSupportTest {

    private static final String MINIMAL_SVG =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                    + "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>";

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
}