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

public class StatsReportTest {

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
    @DisplayName("JSON — точное совпадение с эталоном")
    void jsonTest() throws IOException {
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
    @DisplayName("Markdown — точное совпадение с эталоном")
    void markdownTest() throws IOException {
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
        String normalizedExpected = expected.replaceAll("\\s+", " ").trim();
        String normalizedActual = actual.replaceAll("\\s+", " ").trim();
        assertEquals(normalizedExpected, normalizedActual);
    }

    @Test
    @DisplayName("AsciiDoc — точное совпадение с эталоном")
    void adocTest() throws IOException {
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
    @DisplayName("Сравнение всех форматов — с правильными расширениями")
    void formatComparisonTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path jsonFile = tempDir.resolve("report.json");
        Path mdFile = tempDir.resolve("report.md");
        Path adocFile = tempDir.resolve("report.ad");

        int jsonExit =
                commandLine.execute("--path", logFile.toString(), "--format", "json", "--output", jsonFile.toString());
        int mdExit = commandLine.execute(
                "--path", logFile.toString(), "--format", "markdown", "--output", mdFile.toString());
        int adocExit =
                commandLine.execute("--path", logFile.toString(), "--format", "adoc", "--output", adocFile.toString());

        assertEquals(0, jsonExit);
        assertEquals(0, mdExit);
        assertEquals(0, adocExit);

        assertTrue(Files.exists(jsonFile));
        assertTrue(Files.exists(mdFile));
        assertTrue(Files.exists(adocFile));
    }

    @Test
    @DisplayName("Автоматическое добавление расширений — и проверка на несоответствие")
    void fileExtensionValidationTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");

        Path wrongJson = tempDir.resolve("report.md");
        int exit2 =
                commandLine.execute("--path", logFile.toString(), "--format", "json", "--output", wrongJson.toString());
        assertEquals(2, exit2);

        Path wrongMd = tempDir.resolve("report.json");
        int exit3 = commandLine.execute(
                "--path", logFile.toString(), "--format", "markdown", "--output", wrongMd.toString());
        assertEquals(2, exit3);

        Path wrongAd = tempDir.resolve("report.json");
        int exit4 =
                commandLine.execute("--path", logFile.toString(), "--format", "adoc", "--output", wrongAd.toString());
        assertEquals(2, exit4);
    }
}
