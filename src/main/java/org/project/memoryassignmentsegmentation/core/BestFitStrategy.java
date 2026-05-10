package org.project.memoryassignmentsegmentation.core;

import org.project.memoryassignmentsegmentation.model.Hole;
import org.project.memoryassignmentsegmentation.model.Segment;
import java.util.List;

public class BestFitStrategy implements AllocationAlgorithm {
    @Override
    public Hole findFit(List<Hole> availableHoles, Segment segment) {
        Hole bestHole = null;
        int minRemainingSpace = Integer.MAX_VALUE;

        for (Hole hole : availableHoles) {
            if (hole.getSize() >= segment.getSize()) {
                int remainingSpace = hole.getSize() - segment.getSize();
                if (remainingSpace < minRemainingSpace) {
                    minRemainingSpace = remainingSpace;
                    bestHole = hole;
                }
            }
        }
        return bestHole;
    }
}