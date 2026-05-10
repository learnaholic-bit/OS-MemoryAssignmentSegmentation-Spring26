package org.project.memoryassignmentsegmentation.ui;

import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.beans.property.SimpleStringProperty;

import org.project.memoryassignmentsegmentation.core.BestFitStrategy;
import org.project.memoryassignmentsegmentation.core.FirstFitStrategy;
import org.project.memoryassignmentsegmentation.core.MemoryManager;
import org.project.memoryassignmentsegmentation.model.*;
import org.project.memoryassignmentsegmentation.model.Process; // Explicit import to avoid confusion with java.lang.Process

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainController {

    // --- Core Logic ---
    private final MemoryManager memoryManager = new MemoryManager();
    private int currentTotalMemory = 0;
    private final Random random = new Random();

    // --- FXML UI Injections ---
    @FXML private MemoryCanvas memoryCanvas;

    // Inputs
    @FXML private TextField totalMemoryInput;
    @FXML private TextField processNameInput;
    @FXML private Label segCountLabel;
    @FXML private Button addSegmentBtn;
    @FXML private ComboBox<String> algorithmSelector;
    @FXML private TextField deallocateProcessInput;

    // Hole Table
    @FXML private TableView<MemoryBlock> holeTable;
    @FXML private TableColumn<MemoryBlock, String> holeNameCol;
    @FXML private TableColumn<MemoryBlock, Number> holeBaseCol;
    @FXML private TableColumn<MemoryBlock, Number> holeSizeCol;

    // Segment Table (flat, color-coded by process)
    @FXML private TableView<MemoryBlock> segmentTable;
    @FXML private TableColumn<MemoryBlock, String> segProcessCol;
    @FXML private TableColumn<MemoryBlock, String> segNameCol;
    @FXML private TableColumn<MemoryBlock, Number> segBaseCol;
    @FXML private TableColumn<MemoryBlock, Number> segLimitCol;
    @FXML private TableColumn<MemoryBlock, Number> segSizeCol;

    @FXML private TextField processFilterInput;

    // Hole Input UI
    @FXML private TextField holeBaseInput;
    @FXML private TextField holeSizeInput;
    @FXML private ListView<String> pendingHolesList;
    private final List<Hole> pendingHoles = new ArrayList<>();

    // Segment Input UI
    @FXML private TextField segNameInput;
    @FXML private TextField segSizeInput;
    @FXML private ListView<String> pendingSegmentsList;

    // A temporary list to hold segments before the user clicks "Allocate"
    private final List<SegmentInput> pendingSegments = new ArrayList<>();

    @FXML private ScrollPane canvasScrollPane;

    /**
     * Called automatically after the FXML is loaded.
     * Sets up the tables to automatically read from the MemoryManager.
     */
    @FXML
    public void initialize() {
        setupTableColumns();
        setupColorCodedRowFactory();

        // 1. Create filtered views of the physical memory
        FilteredList<MemoryBlock> holesOnly = new FilteredList<>(
                memoryManager.getPhysicalMemory(),
                block -> block instanceof Hole
        );

        FilteredList<MemoryBlock> segmentsOnly = new FilteredList<>(
                memoryManager.getPhysicalMemory(),
                block -> block instanceof Segment && !((Segment) block).getParentProcessName().equals("OS")
        );

        if (processFilterInput != null) {
            processFilterInput.textProperty().addListener((obs, oldVal, newVal) -> {
                segmentsOnly.setPredicate(block -> {
                    if (!(block instanceof Segment)) return false;
                    Segment seg = (Segment) block;
                    if (seg.getParentProcessName().equals("OS")) return false;
                    if (newVal == null || newVal.trim().isEmpty()) return true;
                    return seg.getParentProcessName().toLowerCase().contains(newVal.toLowerCase().trim());
                });
            });
        }

        // 2. Bind the tables to these filtered lists
        holeTable.setItems(holesOnly);
        segmentTable.setItems(segmentsOnly);

        // 3. Add a listener to redraw the canvas automatically whenever memory changes
        memoryManager.getPhysicalMemory().addListener((ListChangeListener<MemoryBlock>) c -> redrawCanvas());
    }

    /**
     * Binds the TableColumns to the JavaFX Properties inside MemoryBlock and Segment.
     */
    private void setupTableColumns() {
        // Hole Table Columns
        holeNameCol.setCellValueFactory(data -> new SimpleStringProperty("Hole"));
        holeBaseCol.setCellValueFactory(data -> data.getValue().baseAddressProperty());
        holeSizeCol.setCellValueFactory(data -> data.getValue().sizeProperty());

        // Segment Table Columns — includes Process column
        segProcessCol.setCellValueFactory(data -> {
            Segment segment = (Segment) data.getValue();
            return new SimpleStringProperty(segment.getParentProcessName());
        });
        segNameCol.setCellValueFactory(data -> {
            Segment segment = (Segment) data.getValue();
            return new SimpleStringProperty(segment.getName());
        });
        segBaseCol.setCellValueFactory(data -> data.getValue().baseAddressProperty());
        if (segLimitCol != null) {
            segLimitCol.setCellValueFactory(data -> data.getValue().sizeProperty());
        }
        segSizeCol.setCellValueFactory(data -> data.getValue().sizeProperty());
    }

    /**
     * Sets up a custom row factory that color-codes each row in the allocated
     * partitions table based on the parent process color, giving immediate
     * visual distinction between processes in a flat table.
     */
    private void setupColorCodedRowFactory() {
        segmentTable.setRowFactory(tv -> new TableRow<MemoryBlock>() {
            @Override
            protected void updateItem(MemoryBlock item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || !(item instanceof Segment)) {
                    setStyle("");
                } else {
                    Color c = item.getColor();
                    String rgba = String.format("rgba(%d,%d,%d,0.30)",
                            (int) (c.getRed() * 255),
                            (int) (c.getGreen() * 255),
                            (int) (c.getBlue() * 255));
                    setStyle("-fx-background-color: " + rgba + ";");
                }
            }
        });
    }

    /**
     * Triggered by the "Initialize Memory" button.
     * Uses the user-defined list of holes.
     */
    @FXML
    public void handleSetupMemory() {
        try {
            int total = Integer.parseInt(totalMemoryInput.getText());
            if (total <= 0) throw new NumberFormatException();

            if (pendingHoles.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Input Error", "Please add at least one hole to the memory layout.");
                return;
            }

            // Use the user-defined holes
            this.currentTotalMemory = total;
            memoryManager.setupInitialMemory(total, new ArrayList<>(pendingHoles));

            showAlert(Alert.AlertType.INFORMATION, "Setup Complete", "Memory initialized with " + total + " units and " + pendingHoles.size() + " holes.");

            // Clear the staging area for the next setup
            handleClearPendingHoles();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter a valid positive integer for Total Memory.");
        }
    }

    /**
     * Triggered by the "Random Setup" button.
     * Initializes total memory to 1000 and creates 3 random holes.
     */
    @FXML
    public void handleRandomSetupAction() {
        // Read total memory from input or default to 1000 if invalid/empty
        int total;
        try {
            total = Integer.parseInt(totalMemoryInput.getText().trim());
            if (total <= 0) total = 1000;
        } catch (NumberFormatException e) {
            total = 1000;
        }

        // Reset any existing memory layout fully before generating new random layout
        this.currentTotalMemory = 0;
        memoryManager.setupInitialMemory(0, new ArrayList<>());

        this.currentTotalMemory = total;
        totalMemoryInput.setText(String.valueOf(total));

        pendingHoles.clear();
        pendingHolesList.getItems().clear();

        // Generate 3 true random non-overlapping holes
        int holeSize = total / 6; // each hole is about 1/6th of total memory
        int currentBase = 0;

        for (int i = 0; i < 3; i++) {
            // Pick a random gap before the next hole
            int gap = random.nextInt(holeSize) + 50;
            currentBase += gap;

            // Randomize the hole size slightly
            int actualHoleSize = holeSize - random.nextInt(holeSize / 3);

            if (currentBase + actualHoleSize >= total) {
                break; // Stop if we exceed total memory
            }

            pendingHoles.add(new Hole(currentBase, actualHoleSize));
            currentBase += actualHoleSize;
        }

        memoryManager.setupInitialMemory(total, new ArrayList<>(pendingHoles));
        showAlert(Alert.AlertType.INFORMATION, "Random Setup",
            "Memory randomly initialized to " + total + " units with " + pendingHoles.size() + " calculated holes.");
        handleClearPendingHoles();
    }

    // --- HOLE STAGING AREA ---

    /**
     * Triggered by the "+" button for holes. Adds a hole to the staging area.
     */
    @FXML
    public void handleAddPendingHole() {
        String baseStr = holeBaseInput.getText().trim();
        String sizeStr = holeSizeInput.getText().trim();

        if (baseStr.isEmpty() || sizeStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please enter both hole base address and size.");
            return;
        }

        try {
            int base = Integer.parseInt(baseStr);
            int size = Integer.parseInt(sizeStr);
            if (size <= 0 || base < 0) throw new NumberFormatException();

            try {
                int totalMem = Integer.parseInt(totalMemoryInput.getText().trim());
                if (base + size > totalMem) {
                    showAlert(Alert.AlertType.WARNING, "Input Error", "Hole goes beyond total memory (" + totalMem + ").");
                    return;
                }
            } catch (NumberFormatException e) {
                // Ignore if total memory is not set or invalid
            }

            for (Hole h : pendingHoles) {
                int hStart = h.getBaseAddress();
                int hEnd = hStart + h.getSize();
                int newEnd = base + size;
                if (base < hEnd && newEnd > hStart) {
                    showAlert(Alert.AlertType.WARNING, "Input Error", "Hole overlaps with an existing pending hole.");
                    return;
                }
            }

            // Store the data object
            pendingHoles.add(new Hole(base, size));

            // Add a visual representation to the ListView
            pendingHolesList.getItems().add("Hole at " + base + " (Size: " + size + ")");

            // Clear the inputs for the next hole
            holeBaseInput.clear();
            holeSizeInput.clear();
            holeBaseInput.requestFocus();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Base and size must be positive integers.");
        }
    }

    /**
     * Clears the pending holes staging area.
     */
    @FXML
    public void handleClearPendingHoles() {
        pendingHoles.clear();
        pendingHolesList.getItems().clear();
    }


    // --- SEGMENT STAGING AREA ---

    /**
     * Updates the segment count label to show current progress: "(Count: X)"
     */
    private void updateSegCountLabel() {
        segCountLabel.setText("(Count: " + pendingSegments.size() + ")");
    }

    /**
     * Triggered by the "+" button. Adds a segment to the staging area.
     */
    @FXML
    public void handleAddPendingSegment() {
        String name = segNameInput.getText().trim();
        String sizeStr = segSizeInput.getText().trim();

        if (name.isEmpty() || sizeStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please enter both segment name and size.");
            return;
        }

        try {
            int size = Integer.parseInt(sizeStr);
            if (size <= 0) throw new NumberFormatException();

            // Store the data object
            pendingSegments.add(new SegmentInput(name, size));

            // Add a visual representation to the ListView
            pendingSegmentsList.getItems().add(name + " = " + size);

            // Clear the inputs for the next segment
            segNameInput.clear();
            segSizeInput.clear();
            segNameInput.requestFocus();

            // Update the count label
            updateSegCountLabel();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Segment size must be a positive integer.");
        }
    }

    /**
     * Clears the staging area.
     */
    @FXML
    public void handleClearPendingSegments() {
        pendingSegments.clear();
        pendingSegmentsList.getItems().clear();
        updateSegCountLabel();
    }

    /**
     * Triggered by the "Allocate Process" button.
     * Takes the staging area and sends it to the MemoryManager.
     */
    @FXML
    public void handleAllocateProcessAction() {
        if (currentTotalMemory == 0) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please setup memory first!");
            return;
        }

        String processName = processNameInput.getText().trim();
        if (processName.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please enter a process name.");
            return;
        }

        if (pendingSegments.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please add at least one segment.");
            return;
        }

        boolean allocated = handleAllocateProcess(processName, new ArrayList<>(pendingSegments), algorithmSelector.getValue());
        if (allocated) {
            scrollToProcess(processName);
            handleClearPendingSegments();
            processNameInput.clear();
            updateSegCountLabel();
        }
    }

    /**
     * The internal logic router for allocation.
     */
    private boolean handleAllocateProcess(String processName, List<SegmentInput> segmentInputs, String algorithm) {
        try {
            // Generate a distinct, bright color for the visualization
            Color processColor = Color.color(random.nextDouble(), random.nextDouble(), random.nextDouble()).brighter();

            Process process = new Process(processName, processColor);
            for (SegmentInput input : segmentInputs) {
                process.addSegment(input.name, input.size);
            }

            // Execute the chosen strategy
            if ("First-Fit".equals(algorithm)) {
                memoryManager.allocateProcess(process, new FirstFitStrategy());
            } else {
                memoryManager.allocateProcess(process, new BestFitStrategy());
            }

            showAlert(Alert.AlertType.INFORMATION, "Success", "Process " + processName + " allocated successfully using " + algorithm + ".");
            return true;

        } catch (Exception e) {
            // This catches the "This process does not fit" exception from the MemoryManager
            showAlert(Alert.AlertType.ERROR, "Allocation Failed", e.getMessage());
            return false;
        }
    }

    /**
     * Scrolls the memory canvas to the base address of the first segment of a given process.
     * @param processName The name of the process to scroll to.
     */
    private void scrollToProcess(String processName) {
        // Find the first segment belonging to the newly allocated process
        memoryManager.getPhysicalMemory().stream()
                .filter(block -> block instanceof Segment)
                .map(block -> (Segment) block)
                .filter(segment -> processName.equals(segment.getParentProcessName()))
                .findFirst()
                .ifPresent(firstSegment -> {
                    double canvasHeight = memoryCanvas.getHeight();
                    double totalMemory = currentTotalMemory;
                    if (totalMemory > 0 && canvasHeight > 0) {
                        // Calculate the relative Y position (0.0 to 1.0)
                        double yPos = (double) firstSegment.getBaseAddress() / totalMemory;
                        // Set the vertical scroll value
                        canvasScrollPane.setVvalue(yPos);
                    }
                });
    }

    /**
     * Triggered by the "Deallocate" button.
     */
    @FXML
    public void handleDeallocateProcessAction() {
        String processName = deallocateProcessInput.getText().trim();
        if (processName.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please enter a process name to deallocate.");
            return;
        }

        try {
            memoryManager.deallocateProcess(processName);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Process " + processName + " deallocated successfully.");
            deallocateProcessInput.clear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Deallocation Failed", e.getMessage());
        }
    }

    /**
     * Triggered by the "Reset All" button.
     * Clears all inputs, tables, memory, and canvas.
     */
    @FXML
    public void handleResetAllAction() {
        // Clear Memory
        this.currentTotalMemory = 0;
        memoryManager.setupInitialMemory(0, new ArrayList<>());

        // Clear Inputs
        totalMemoryInput.clear();
        processNameInput.clear();
        deallocateProcessInput.clear();
        holeBaseInput.clear();
        holeSizeInput.clear();
        segNameInput.clear();
        segSizeInput.clear();

        // Clear Pending Lists
        handleClearPendingHoles();
        handleClearPendingSegments();

        // Reset scroll position
        if (canvasScrollPane != null) {
            canvasScrollPane.setVvalue(0);
        }

        showAlert(Alert.AlertType.INFORMATION, "Reset", "System has been reset.");
    }

    /**
     * Redraws the visual canvas. Called automatically via the observable list listener.
     */
    private void redrawCanvas() {
        if (memoryCanvas != null) {
            if (currentTotalMemory > 0) {
                memoryCanvas.draw(memoryManager.getPhysicalMemory(), currentTotalMemory);
            } else {
                // Clear the canvas
                memoryCanvas.getGraphicsContext2D().clearRect(0, 0, memoryCanvas.getWidth(), memoryCanvas.getHeight());
            }
        }
    }

    /**
     * Reusable UI utility for popups.
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Helper DTO class to temporarily hold segment data from the UI before creating Process models.
     */
    private static class SegmentInput {
        String name;
        int size;

        public SegmentInput(String name, int size) {
            this.name = name;
            this.size = size;
        }
    }

}
