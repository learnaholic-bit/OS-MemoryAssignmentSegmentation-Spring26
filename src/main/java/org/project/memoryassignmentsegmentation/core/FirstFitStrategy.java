package org.project.memoryassignmentsegmentation.core;

import org.project.memoryassignmentsegmentation.model.Hole;
import org.project.memoryassignmentsegmentation.model.Segment;
import java.util.List;

public class FirstFitStrategy implements AllocationAlgorithm {
    @Override
    public Hole findFit(List<Hole> availableHoles, Segment segment) {
        for (Hole hole : availableHoles) {
            if (hole.getSize() >= segment.getSize()) {
                return hole; // Return the very first one that fits
            }
        }
        return null;
    }
}