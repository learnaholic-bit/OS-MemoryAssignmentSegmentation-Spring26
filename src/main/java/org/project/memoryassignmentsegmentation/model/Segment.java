package org.project.memoryassignmentsegmentation.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.paint.Color;

public class Segment extends MemoryBlock {
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty parentProcessName = new SimpleStringProperty();

    public Segment(String name, int size, String parentProcessName, Color color) {
        // baseAddress is initialized to -1 until the Manager allocates it
        super(-1, size, color, "Segment");
        this.name.set(name);
        this.parentProcessName.set(parentProcessName);
    }

    public String getName() { return name.get(); }
    public String getParentProcessName() { return parentProcessName.get(); }

    // UI Label: "P1: Code"
    public String getFullName() {
        return getParentProcessName() + ": " + getName();
    }

    public boolean isAllocated() {
        return getBaseAddress() != -1;
    }
}