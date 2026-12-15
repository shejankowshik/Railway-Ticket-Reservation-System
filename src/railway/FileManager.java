package railway;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Reads and writes simple pipe-delimited TXT files in the local data folder. */
public class FileManager {
    private final Path folder;

    public FileManager() {
        this(defaultDataFolder());
    }

    private static Path defaultDataFolder() {
        Path workingDirectory = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        Path projectRoot = findProjectRoot(workingDirectory);
        if (projectRoot != null) return projectRoot.resolve("data");

        // IntelliJ normally compiles classes below the project root. This fallback
        // still locates the project when its run configuration uses another folder.
        try {
            Path codeLocation = Paths.get(FileManager.class.getProtectionDomain().getCodeSource()
                    .getLocation().toURI()).toAbsolutePath().normalize();
            Path searchStart = Files.isDirectory(codeLocation) ? codeLocation : codeLocation.getParent();
            projectRoot = findProjectRoot(searchStart);
            if (projectRoot != null) return projectRoot.resolve("data");
            if (searchStart != null) return searchStart.resolve("data");
        } catch (Exception ignored) {
            // Fall back to the process directory if the runtime hides the code location.
        }
        return workingDirectory.resolve("data");
    }

    private static Path findProjectRoot(Path start) {
        for (Path candidate = start; candidate != null; candidate = candidate.getParent())
            if (Files.isDirectory(candidate.resolve("src").resolve("railway"))) return candidate;
        return null;
    }

    public FileManager(Path folder) {
        this.folder = folder;
        try {
            Files.createDirectories(folder);
            createIfMissing("trains.txt");
            createIfMissing("passengers.txt");
            createIfMissing("schedules.txt");
            createIfMissing("reservations.txt");
        } catch (IOException e) {
            throw new IllegalStateException("Could not create the data folder: " + e.getMessage(), e);
        }
    }

    private void createIfMissing(String name) throws IOException {
        Path p = folder.resolve(name);
        if (!Files.exists(p)) Files.createFile(p);
    }

    public List<String> readLines(String fileName) throws IOException {
        Path p = folder.resolve(fileName);
        if (!Files.exists(p)) return new ArrayList<>();
        return Files.readAllLines(p, StandardCharsets.UTF_8);
    }

    public void writeLines(String fileName, List<String> lines) throws IOException {
        Path target = folder.resolve(fileName);
        Path temp = folder.resolve(fileName + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public Path getFolder() { return folder; }
}
