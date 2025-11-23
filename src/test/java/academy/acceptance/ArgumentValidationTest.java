package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import picocli.CommandLine;

public class ArgumentValidationTest {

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
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        String path = tempDir.resolve("missing.log").toString();

        int exitCode = commandLine.execute(
                "--path",
                path,
                "--format",
                "json",
                "--output",
                tempDir.resolve("out.json").toString());

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        int exitCode = commandLine.execute(
                "--path", "https://httpbin.org/status/404",
                "--format", "json");

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {".docx", ".pdf", ".xlsx", ".zip", ".jpg"})
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) throws IOException {
        Path file = tempDir.resolve("bad" + extension);
        Files.createFile(file);

        int exitCode = commandLine.execute(
                "--path", file.toString(),
                "--format", "json",
                "--output", tempDir.resolve("out.json").toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today", "2025-13-01", "2025-01-01T25:00:00", "yesterday"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String invalidDate) throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");

        int exitCode = commandLine.execute(
                "--path",
                logFile.toString(),
                "--format",
                "json",
                "--output",
                tempDir.resolve("out.json").toString(),
                "--from",
                invalidDate != null ? invalidDate : "",
                "--to",
                "2025-01-02T00:00:00");

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"txt", "html", "xml", "yaml", "csv", "toml"})
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", format,
                "--output", tempDir.resolve("out." + format).toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void test6(String format, String output) throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", format,
                "--output", tempDir.resolve(output).toString());

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("exists.json");
        Files.writeString(outputFile, "already here");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String missingParam) throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("out.json");

        int exitCode;
        if (missingParam.equals("--path") || missingParam.equals("-p")) {
            exitCode = commandLine.execute("--format", "json", "--output", outputFile.toString());
        } else if (missingParam.equals("--format") || missingParam.equals("-f")) {
            exitCode = commandLine.execute("--path", logFile.toString(), "--output", outputFile.toString());
        } else {
            exitCode = commandLine.execute("--path", logFile.toString(), "--format", "json");
        }

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter", "--verbose", "--config", "--debug"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("out.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(), "--format", "json", "--output", outputFile.toString(), argument, "value");

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() throws IOException {
        Path logFile = Path.of("src/test/resources/testdata/access.log");
        Path outputFile = tempDir.resolve("out.json");

        int exitCode = commandLine.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString(),
                "--from", "2025-01-02T00:00:00",
                "--to", "2025-01-01T00:00:00");

        assertEquals(2, exitCode);
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "results.txt"),
                Arguments.of("json", "results.md"),
                Arguments.of("adoc", "results.ad1"),
                Arguments.of("markdown", "report.json"),
                Arguments.of("json", "report.md"),
                Arguments.of("adoc", "report.txt"));
    }
}
