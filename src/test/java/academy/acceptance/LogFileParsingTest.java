package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class LogFileParsingTest {

    @TempDir
    Path tempDir;

    private Application app;
    private CommandLine commandLine;

    @BeforeEach
    void setUp() {
        app = new Application();
        commandLine = new CommandLine(app);
    }

    @Test
    @DisplayName("Валидный локальный лог — полный отчёт")
    void localFileProcessingTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("report.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"totalRequestsCount\" : 8"));
    }

    @Test
    @DisplayName("Валидный удалённый лог")
    void remoteFileProcessingTest() throws IOException {
        Path outputFile = tempDir.resolve("report.json");
        String remoteLog =
                "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";

        int exitCode = commandLine.execute("--path", remoteLog, "--format", "json", "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
    }

    @Test
    @DisplayName("Фильтрация по датам — локальный лог")
    void localFileProcessingAndFilteringTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/multi-date.log");
        Path outputFile = tempDir.resolve("filtered.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString(),
                "--from", "2024-01-02T00:00:00",
                "--to", "2024-01-02T23:59:59");

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"totalRequestsCount\" : 2"));
    }

    @Test
    @DisplayName("Лог с битыми строками — парсятся только валидные")
    void damagedLocalFileProcessingTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/damaged.log");
        Path outputFile = tempDir.resolve("report.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"totalRequestsCount\" : 2"));
    }

    @Test
    @DisplayName("Несколько локальных логов")
    void multipleFilesProcessingTest() throws IOException {
        Path logFile1 = Path.of("src/test/resources/testdata/access.log");
        Path logFile2 = Path.of("src/test/resources/testdata/additional.log");
        Path outputFile = tempDir.resolve("multi.json");

        int exitCode = commandLine.execute(
                "--path",
                logFile1.toString() + "," + logFile2.toString(),
                "--format",
                "json",
                "--output",
                outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"totalRequestsCount\" : 10"));
    }
}
