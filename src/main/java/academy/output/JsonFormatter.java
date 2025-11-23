package academy.output;

import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JsonFormatter implements Formatter {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(JsonFormatter.class);
    private final ObjectMapper objectMapper;

    public JsonFormatter() {
        this.objectMapper = createObjectMapper();
    }

    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.setDefaultPrettyPrinter(new CustomPrettyPrinter());

        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    private static class CustomPrettyPrinter extends DefaultPrettyPrinter {
        public CustomPrettyPrinter() {
            _objectIndenter = new DefaultIndenter("    ", "\n"); // 4 пробела
            _arrayIndenter = new DefaultIndenter("    ", "\n"); // 4 пробела
        }

        @Override
        public DefaultPrettyPrinter createInstance() {
            return new CustomPrettyPrinter();
        }
    }

    @Override
    public String format(AnalysisResult result) {
        try {
            logger.debug("Formatting analysis result as JSON");
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            logger.error("Failed to format result as JSON: {}", e.getMessage(), e);
            throw new RuntimeException("JSON formatting failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(String content, String outputPath) {
        try {
            Path path = Paths.get(outputPath);
            Files.createDirectories(path.getParent());
            Files.deleteIfExists(path);
            Files.writeString(path, content);
            logger.debug("JSON report saved to: {}", outputPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save JSON report: " + e.getMessage(), e);
        }
    }
}
