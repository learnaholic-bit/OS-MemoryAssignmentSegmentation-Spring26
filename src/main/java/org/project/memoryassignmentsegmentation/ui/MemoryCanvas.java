package org.project.memoryassignmentsegmentation.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.project.memoryassignmentsegmentation.model.MemoryBlock;
import org.project.memoryassignmentsegmentation.model.Segment;

import java.util.List;

public class MemoryCanvas extends Canvas {

    public MemoryCanvas() {
        super();
    }

    public MemoryCanvas(double width, double height) {
        super(width, height);
    }

    /**
     * Redraws the entire memory layout.
     * Call this every time an allocation or deallocation occurs.
     */
    public void draw(List<MemoryBlock> memoryLayout, int totalMemorySize) {
        GraphicsContext gc = getGraphicsContext2D();

        // Clear previous drawing
        gc.clearRect(0, 0, getWidth(), getHeight());

        if (totalMemorySize <= 0 || memoryLayout == null || memoryLayout.isEmpty()) {
            return;
        }

        // Scale: How many pixels represent 1 unit of memory?
        double scaleY = getHeight() / totalMemorySize;

        gc.setFont(new Font("Arial", 12));

        for (MemoryBlock block : memoryLayout) {
            double startY = block.getBaseAddress() * scaleY;
            double blockHeight = block.getSize() * scaleY;

            // 1. Draw the Rectangle
            gc.setFill(block.getColor());
            gc.fillRect(0, startY, getWidth(), blockHeight);

            // Draw a border around the block
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(1.5);
            gc.strokeRect(0, startY, getWidth(), blockHeight);

            // 2. Draw the Labels (Only if the block is large enough to fit text visually)
            if (blockHeight > 15) {
                gc.setFill(Color.BLACK);

                // Draw Base Address
                gc.fillText(String.valueOf(block.getBaseAddress()), 5, startY + 12);

                // Draw Block Name (Centered-ish)
                String label = block instanceof Segment ? ((Segment) block).getFullName() : "Hole";
                gc.fillText(label + " (" + block.getSize() + ")", 50, startY + (blockHeight / 2) + 5);
            }
        }

        // Draw the final limit address at the very bottom
        gc.fillText(String.valueOf(totalMemorySize), 5, getHeight() - 5);
    }
}