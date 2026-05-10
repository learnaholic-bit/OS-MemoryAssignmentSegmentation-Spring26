package org.project.memoryassignmentsegmentation.core;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.project.memoryassignmentsegmentation.model.Hole;
import org.project.memoryassignmentsegmentation.model.MemoryBlock;
import org.project.memoryassignmentsegmentation.model.Process;
import org.project.memoryassignmentsegmentation.model.Segment;

import java.util.*;
import java.util.stream.Collectors;

public class MemoryManager {
    private final ObservableList<MemoryBlock> physicalMemory;
    private final Map<String, Process> processRegistry;
    private int totalMemorySize;

    public MemoryManager() {
        this.physicalMemory = FXCollections.observableArrayList();
        this.processRegistry = new HashMap<>();
    }

    public ObservableList<MemoryBlock> getPhysicalMemory() {
        return physicalMemory;
    }

    /**
     * Initializes the memory with user-defined holes.
     * Explicitly fills gaps between holes with "Reserved" segments
     * so the UI Canvas has a continuous memory block to draw.
     */
    public void setupInitialMemory(int totalMemorySize, List<Hole> initialHoles) {
        this.totalMemorySize = totalMemorySize;
        this.physicalMemory.clear();
        this.processRegistry.clear();

        // Sort user inputs to ensure we process them linearly
        initialHoles.sort(Comparator.comparingInt(MemoryBlock::getBaseAddress));

        int currentAddress = 0;

        for (Hole hole : initialHoles) {
            // If there is a gap before this hole, fill it with a "Reserved" segment
            if (hole.getBaseAddress() > currentAddress) {
                int gapSize = hole.getBaseAddress() - currentAddress;
                Segment reserved = new Segment("Reserved", gapSize, "OS", javafx.scene.paint.Color.DARKGRAY);
                reserved.setBaseAddress(currentAddress);
                this.physicalMemory.add(reserved);
            }

            // Add the hole itself
            this.physicalMemory.add(hole);
            currentAddress = hole.getLimit(); // Move pointer to the end of the hole
        }

        // If there is leftover memory after the last hole, fill it
        if (currentAddress < totalMemorySize) {
            int remainingSize = totalMemorySize - currentAddress;
            Segment reserved = new Segment("Reserved", remainingSize, "OS", javafx.scene.paint.Color.DARKGRAY);
            reserved.setBaseAddress(currentAddress);
            this.physicalMemory.add(reserved);
        }
    }

    /**
     * Attempts to allocate a process.
     * Throws an exception if the process cannot fit, ensuring no partial allocation.
     */
    public void allocateProcess(Process process, AllocationAlgorithm algorithm) throws Exception {
        if (processRegistry.containsKey(process.getName())) {
            throw new Exception("Process " + process.getName() + " is already in memory.");
        }

        // STEP 1: The Dry Run (Simulation)
        // We simulate the allocation to ensure ALL segments fit before committing.
        List<Hole> simulatedHoles = getAvailableHoles().stream()
                .map(Hole::new) // Clone holes
                .collect(Collectors.toList());

        for (Segment segment : process.getSegments()) {
            Hole selectedHole = algorithm.findFit(simulatedHoles, segment);
            if (selectedHole == null) {
                throw new Exception("This process does not fit in memory.");
            }

            // Adjust the simulated hole to reflect the taken space
            selectedHole.setBaseAddress(selectedHole.getBaseAddress() + segment.getSize());
            selectedHole.setSize(selectedHole.getSize() - segment.getSize());

            if (selectedHole.getSize() == 0) {
                simulatedHoles.remove(selectedHole);
            }
        }

        // STEP 2: The Commit (Actual Allocation)
        for (Segment segment : process.getSegments()) {
            Hole targetHole = algorithm.findFit(getAvailableHoles(), segment); // Find the real hole

            // Assign segment its base address
            segment.setBaseAddress(targetHole.getBaseAddress());

            // Insert the segment into physical memory right before the hole
            int holeIndex = physicalMemory.indexOf(targetHole);
            physicalMemory.add(holeIndex, segment);

            // Shrink the hole
            targetHole.setBaseAddress(targetHole.getBaseAddress() + segment.getSize());
            targetHole.setSize(targetHole.getSize() - segment.getSize());

            // If the hole is fully consumed, remove it entirely
            if (targetHole.getSize() == 0) {
                physicalMemory.remove(targetHole);
            }
        }

        processRegistry.put(process.getName(), process);
        sortMemory(); // Ensure memory remains strictly ordered
    }

    /**
     * Deallocates a process by name and merges resulting neighboring holes.
     */
    public void deallocateProcess(String processName) throws Exception {
        Process process = processRegistry.get(processName);
        if (process == null) {
            throw new Exception("Process not found in memory.");
        }

        // Convert segments back into holes
        for (Segment segment : process.getSegments()) {
            int index = physicalMemory.indexOf(segment);
            if (index != -1) {
                Hole newHole = new Hole(segment.getBaseAddress(), segment.getSize());
                physicalMemory.set(index, newHole); // Replace segment with hole
                segment.setBaseAddress(-1); // Mark segment as unallocated
            }
        }

        processRegistry.remove(processName);
        coalesceHoles(); // Merge adjacent holes
    }

    /**
     * Merges physically adjacent holes into single, larger holes.
     */
    private void coalesceHoles() {
        sortMemory();
        for (int i = 0; i < physicalMemory.size() - 1; i++) {
            MemoryBlock current = physicalMemory.get(i);
            MemoryBlock next = physicalMemory.get(i + 1);

            // If both are Holes AND they physically touch each other
            if (current instanceof Hole && next instanceof Hole) {
                if (current.getLimit() == next.getBaseAddress()) {
                    // Merge 'next' into 'current'
                    current.setSize(current.getSize() + next.getSize());
                    physicalMemory.remove(i + 1);
                    i--; // Decrement to re-check the newly expanded hole with the next block
                }
            }
        }
    }

    private List<Hole> getAvailableHoles() {
        return physicalMemory.stream()
                .filter(b -> b instanceof Hole)
                .map(b -> (Hole) b)
                .collect(Collectors.toList());
    }

    private void sortMemory() {
        physicalMemory.sort(Comparator.comparingInt(MemoryBlock::getBaseAddress));
    }
}