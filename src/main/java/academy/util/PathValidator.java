package academy.util;

import academy.cli.OutputFormat;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PathValidator {
    private static final Logger logger = LogManager.getLogger(PathValidator.class);

    public static void validateInputFiles(List<String> filePaths) {
        if (filePaths == null || filePaths.isEmpty()) {
            throw new IllegalArgumentException("No file paths provided");
        }

        try (HttpClientManager httpClient = new HttpClientManager()) {
            for (String filePath : filePaths) {
                validateInputFile(filePath, httpClient);
            }

            logger.debug("Validated {} input files", filePaths.size());
        }
    }

    private static void validateInputFile(String filePath, HttpClientManager httpClient) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        if (isRemoteFile(filePath)) {
            validateRemoteFile(filePath, httpClient);
        } else {
            validateLocalFile(filePath);
        }
    }

    private static void validateRemoteFile(String filePath, HttpClientManager httpClient) {

        try {
            httpClient.validateRemoteFile(filePath);
            logger.debug("Successfully validated remote file: {}", filePath);
        } catch (Exception e) {
            throw new IllegalArgumentException("Remote file validation failed: " + e.getMessage());
        }
    }

    private static void validateLocalFile(String filePath) {
        Path path = Path.of(filePath);

        if (!Files.exists(path)) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }

        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Path is not a file: " + filePath);
        }

        if (!isValidLogFile(filePath)) {
            throw new IllegalArgumentException(
                    "Unsupported file format: " + filePath + ". Supported formats: .log, .txt");
        }

        if (!Files.isReadable(path)) {
            throw new IllegalArgumentException("File is not readable: " + filePath);
        }

        logger.debug("Validated local file: {}", filePath);
    }

    public static List<String> parseFilePaths(String pathArg) {
        if (pathArg == null || pathArg.trim().isEmpty()) {
            throw new IllegalArgumentException("Path parameter cannot be empty");
        }

        String[] parts = pathArg.split(",");
        List<String> result = new ArrayList<>();

        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;

            if (isRemoteFile(trimmed)) {
                result.add(trimmed);
                continue;
            }

            if (trimmed.contains("*") || trimmed.contains("?")) {
                expandGlob(trimmed, result);
            } else {
                result.add(Path.of(trimmed).toAbsolutePath().toString());
            }
        }

        if (result.isEmpty()) {
            throw new IllegalArgumentException("No valid file paths found in: " + pathArg);
        }

        logger.debug("Expanded paths: {}", result);
        return result;
    }

    private static void expandGlob(String globPattern, List<String> result) {
        Path path = Path.of(globPattern);
        Path parent = path.getParent();
        if (parent == null) {
            parent = Path.of(".");
        }
        Path fileNamePath = path.getFileName();

        String pattern = (fileNamePath != null) ? fileNamePath.toString() : "*";

        if (fileNamePath == null) {
            pattern = "*";
        }
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(parent)) {
            for (Path entry : stream) {
                if (matcher.matches(entry.getFileName()) && Files.isRegularFile(entry)) {
                    String fileName = entry.toAbsolutePath().toString();
                    if (isValidLogFile(fileName)) {
                        result.add(fileName);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to expand glob pattern: " + globPattern, e);
        }

        if (result.isEmpty() && !globPattern.contains("*") && !globPattern.contains("?")) {

            Path single = path.toAbsolutePath();
            if (Files.exists(single) && isValidLogFile(single.toString())) {
                result.add(single.toString());
            }
        }

        if (result.isEmpty()) {
            throw new IllegalArgumentException("No files found matching pattern: " + globPattern);
        }
    }

    public static void validateOutputPath(String outputPath, OutputFormat format) {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Output path cannot be null or empty");
        }

        Path path = Path.of(outputPath);

        if (Files.exists(path)) {
            throw new IllegalArgumentException("Output file already exists: " + outputPath);
        }

        Path fileNamePath = path.getFileName();
        if (fileNamePath == null) {
            throw new IllegalArgumentException("Output path must include file name: " + outputPath);
        }

        String fileName = fileNamePath.toString();
        String expectedExt = format.getFileExtension();
        if (!fileName.endsWith(expectedExt)) {
            throw new IllegalArgumentException(
                    "File extension mismatch. Expected: " + expectedExt + ", but got: " + fileName);
        }

        validateDirectoryWritable(path);
    }

    public static boolean isRemoteFile(String filePath) {
        return filePath != null && (filePath.startsWith("http://") || filePath.startsWith("https://"));
    }

    public static boolean isValidLogFile(String filePath) {
        if (filePath == null) return false;
        String lowerCasePath = filePath.toLowerCase();
        return lowerCasePath.endsWith(".log") || lowerCasePath.endsWith(".txt");
    }

    private static void validateDirectoryWritable(Path path) {
        Path parentDir = path.getParent();

        Path dirToCheck = (parentDir != null) ? parentDir : path.getRoot();

        if (dirToCheck == null) {
            dirToCheck = Path.of(".");
        }

        if (!Files.exists(dirToCheck)) {
            try {
                Files.createDirectories(dirToCheck);
                logger.debug("Created directories: {}", dirToCheck);
            } catch (IOException e) {
                throw new IllegalArgumentException("Cannot create directory: " + dirToCheck, e);
            }
        }

        if (!Files.isWritable(dirToCheck)) {
            throw new IllegalArgumentException("Directory is not writable: " + dirToCheck);
        }
    }
}
