package org.project.memoryassignmentsegmentation.model;

import javafx.beans.property.*;
import javafx.scene.paint.Color;

public abstract class MemoryBlock implements Comparable<MemoryBlock>{
    private final IntegerProperty baseAddress = new SimpleIntegerProperty();
    private final IntegerProperty size = new SimpleIntegerProperty();
    private final ObjectProperty<Color> color = new SimpleObjectProperty<>();
    private final StringProperty blockType = new SimpleStringProperty(); // "Hole" or "Segment"

    public MemoryBlock(int baseAddress, int size, Color color, String blockType) {
        this.baseAddress.set(baseAddress);
        this.size.set(size);
        this.color.set(color);
        this.blockType.set(blockType);
    }

    // Properties for JavaFX UI Binding
    public IntegerProperty baseAddressProperty() { return baseAddress; }
    public IntegerProperty sizeProperty() { return size; }
    public ObjectProperty<Color> colorProperty() { return color; }
    public StringProperty blockTypeProperty() { return blockType; }

    // Getters and Setters
    public int getBaseAddress() { return baseAddress.get(); }
    public void setBaseAddress(int baseAddress) { this.baseAddress.set(baseAddress); }

    public int getSize() { return size.get(); }
    public void setSize(int size) { this.size.set(size); }

    public int getLimit() {
        return getBaseAddress() + getSize();
    }

    public Color getColor() { return color.get(); }
    public void setColor(Color color) { this.color.set(color); }

    public String getBlockType() { return blockType.get(); }

    @Override
    public int compareTo(MemoryBlock other) {
        return Integer.compare(this.getBaseAddress(), other.getBaseAddress());
    }

}