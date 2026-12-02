package com.aresstack.mermaid.render;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

class DiagramRenderContractTest {

    @Test
    @Timeout(value = 180, unit = TimeUnit.SECONDS)
    @DisplayName("flowchart-smoke renders and rasterizes")
    void flowchartSmoke() {
        RenderSupport.assertRendersAndRasterizes("flowchart-smoke", "graph TD; A-->B;");
    }
}