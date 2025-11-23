package academy;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class ApplicationTest {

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
    @DisplayName("Базовая проверка — JSON-отчёт совпадает с эталоном")
    void happyPathTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("report.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        assertEquals(
                Files.readString(Path.of("src/test/resources/testdata/expected-report.json"))
                        .trim(),
                Files.readString(outputFile).trim(),
                "JSON должен совпадать по содержимому (игнорируя пробелы и переносы)");
    }

    @Test
    @DisplayName("Markdown — точное содержимое")
    void markdownFormatTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("report.md");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "markdown",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String actual = Files.readString(outputFile).trim();
        String expected = Files.readString(Path.of("src/test/resources/testdata/expected-report.md"))
                .trim();
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("AsciiDoc — точное содержимое")
    void asciiDocFormatTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("report.ad");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "adoc",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String actual = Files.readString(outputFile).trim();
        String expected = Files.readString(Path.of("src/test/resources/testdata/expected-report.ad"))
                .trim();
        String normalizedExpected = expected.replaceAll("\\s+", " ").trim();
        String normalizedActual = actual.replaceAll("\\s+", " ").trim();
        assertEquals(normalizedExpected, normalizedActual);
    }

    @Test
    @DisplayName("Фильтрация по датам — корректный отчёт")
    void dateFilteringTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/multi-date.log");
        Path outputFile = tempDir.resolve("filtered.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString(),
                "--from", "2024-01-01T10:00:00",
                "--to", "2024-01-02T09:15:45");

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"totalRequestsCount\" : 2"));
    }

    @Test
    @DisplayName("Несколько файлов через запятую")
    void multipleFilesWithCommaTest() throws IOException {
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
        assertTrue(content.contains("\"totalRequestsCount\" : 10")); // 8 + 2
    }

    @Test
    @DisplayName("Создание директорий для выходного файла")
    void createOutputDirectoryTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputDir = tempDir.resolve("nested/dir");
        Path outputFile = outputDir.resolve("report.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
    }

    @Test
    @DisplayName("Файл с битыми строками — отчёт только по валидным")
    void fileWithErrorsTest() throws IOException {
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
    @DisplayName("Команда --help")
    void helpTest() {
        int exitCode = commandLine.execute("--help");
        assertEquals(0, exitCode);
    }

    @Test
    @DisplayName("Команда --version")
    void versionTest() {
        int exitCode = commandLine.execute("--version");
        assertEquals(0, exitCode);
    }
}
