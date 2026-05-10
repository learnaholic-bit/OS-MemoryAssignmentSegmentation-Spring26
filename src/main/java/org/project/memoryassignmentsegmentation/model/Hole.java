package org.project.memoryassignmentsegmentation.model;

import javafx.scene.paint.Color;

public class Hole extends MemoryBlock {
    public Hole(int baseAddress, int size) {
        // Default color for Holes is Light Gray
        super(baseAddress, size, Color.LIGHTGRAY, "Hole");
    }
    public Hole(Hole source) {
        super(source.getBaseAddress(), source.getSize(), Color.LIGHTGRAY, "Hole");
    }
}