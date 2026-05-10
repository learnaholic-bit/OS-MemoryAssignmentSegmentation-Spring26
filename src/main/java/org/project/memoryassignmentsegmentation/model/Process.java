package org.project.memoryassignmentsegmentation.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.paint.Color;

public class Process {
    private final String name;
    private final Color processColor; // All segments in a process share the same color
    private final ObservableList<Segment> segments = FXCollections.observableArrayList();

    public Process(String name, Color color) {
        this.name = name;
        this.processColor = color;
    }

    public String getName() { return name; }
    public Color getProcessColor() { return processColor; }
    public ObservableList<Segment> getSegments() { return segments; }

    public void addSegment(String segmentName, int size) {
        segments.add(new Segment(segmentName, size, this.name, this.processColor));
    }

    /**
     * Resets segment addresses.
     * Useful if an allocation fails or after deallocation.
     */
    public void resetAllocation() {
        for (Segment s : segments) {
            s.setBaseAddress(-1);
        }
    }

    public boolean isAllocated() {
        return !segments.isEmpty() && segments.get(0).isAllocated();
    }

    public int getTotalSize() {
        return segments.stream().mapToInt(Segment::getSize).sum();
    }
}