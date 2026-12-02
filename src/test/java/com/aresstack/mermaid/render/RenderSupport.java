package com.aresstack.mermaid.render;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.fail;

final class RenderSupport {

    private static final String SVG_NAMESPACE = "http://www.w3.org/2000/svg";

    private static final DocumentBuilder SVG_DOCUMENT_BUILDER = createSvgDocumentBuilder();

    private RenderSupport() {}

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