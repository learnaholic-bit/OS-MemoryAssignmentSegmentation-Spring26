package org.project.memoryassignmentsegmentation.core;

import org.project.memoryassignmentsegmentation.model.Hole;
import org.project.memoryassignmentsegmentation.model.Segment;
import java.util.List;

public interface AllocationAlgorithm {
    /**
     * Finds the most appropriate hole for a given segment.
     * @param availableHoles A list of currently free holes.
     * @param segment The segment that needs allocation.
     * @return The selected Hole, or null if no hole is large enough.
     */
    Hole findFit(List<Hole> availableHoles, Segment segment);
}