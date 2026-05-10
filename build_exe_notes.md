# Build Commands to Package the Application into an EXE

To package this JavaFX application into a standalone Windows executable (`.exe`) that **does not require the user to have Java installed**, run the following commands sequentially from the project root directory in PowerShell:

### 1. Build the App and Custom Java Runtime Image
This command uses the `javafx-maven-plugin` to compile your code and use `jlink` to build a minimal Java runtime containing only the modules your app actually uses:
```powershell
.\mvnw.cmd clean javafx:jlink
```

### 2. Package into a Windows App Directory
This command uses the JDK's `jpackage` tool. It takes the output from the previous step (`target/app`) and generates a native Windows application structure (an `.exe` executable alongside its bundled runtime):
```powershell
jpackage --type app-image --name "MemorySegmentation" --dest target/jpackage --runtime-image target/app --module org.project.memoryassignmentsegmentation/org.project.memoryassignmentsegmentation.Main
```
*(The result will be located in `target\jpackage\MemorySegmentation\`)*

### 3. Compress for Distribution (Optional)
This command zips the whole application folder so you can easily send it to others. 
```powershell
Compress-Archive -Path target/jpackage/MemorySegmentation -DestinationPath target/MemorySegmentation-Windows-App.zip -Force
```

### Note:
Anyone receiving the `.zip` file can simply extract it and double-click `MemorySegmentation.exe` to run the app. All necessary Java runtime files are completely included inside the `runtime` subfolder.

