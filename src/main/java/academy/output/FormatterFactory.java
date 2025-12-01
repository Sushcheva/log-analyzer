package academy.output;

import academy.cli.OutputFormat;

public class FormatterFactory {

    public Formatter createFormatter(OutputFormat format) {
        return switch (format) {
            case JSON -> new JsonFormatter();
            case MARKDOWN -> new MarkdownFormatter();
            case ADOC -> new AdocFormatter();
        };
    }
}
