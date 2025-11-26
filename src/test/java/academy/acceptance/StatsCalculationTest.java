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

public class StatsCalculationTest {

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
    @DisplayName("Точный расчёт статистики — сравнение с эталоном")
    void calculationAccuracyTest() throws IOException {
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
    @DisplayName("Фильтрация по датам — только записи за 2 января 2024")
    void dateFilteringCalculationTest() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/multi-date.log");
        Path outputFile = tempDir.resolve("filtered.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString(),
                "--from", "2024-01-02T00:00:00",
                "--to", "2024-01-02T23:59:59");

        assertEquals(0, exitCode);
        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"totalRequestsCount\" : 2"));
    }

    @Test
    @DisplayName("Пустой лог-файл — отчёт с нулями")
    void emptyFileTest() throws IOException {
        Path emptyFile = tempDir.resolve("empty.log");
        Files.createFile(emptyFile);
        Path output = tempDir.resolve("report.json");

        int exitCode = commandLine.execute(
                "--path", emptyFile.toString(),
                "--format", "json",
                "--output", output.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(output));

        String content = Files.readString(output);
        assertTrue(content.contains("\"totalRequestsCount\" : 0"));
    }
}
