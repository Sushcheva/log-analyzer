package academy.output;

import academy.stats.AnalysisResult;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JsonFormatter implements Formatter {

    private static final Logger logger = LogManager.getLogger(JsonFormatter.class);
    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.setDefaultPrettyPrinter(new CustomPrettyPrinter());
        return mapper;
    }

    private static class CustomPrettyPrinter extends DefaultPrettyPrinter {
        public CustomPrettyPrinter() {
            _objectIndenter = new DefaultIndenter("    ", "\n");
            _arrayIndenter = new DefaultIndenter("    ", "\n");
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
            return OBJECT_MAPPER.writeValueAsString(result);
        } catch (Exception e) {
            logger.error("Failed to format result as JSON: {}", e.getMessage(), e);
            throw new RuntimeException("JSON formatting failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(String content, String outputPath) {
        try {
            Path path = Path.of(outputPath);
            Path parentDir = path.getParent();

            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }

            Files.writeString(path, content);
            logger.debug("JSON report saved to: {}", outputPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save JSON report: " + e.getMessage(), e);
        }
    }
}
