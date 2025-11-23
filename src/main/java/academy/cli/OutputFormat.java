package academy.cli;

public enum OutputFormat {
    JSON,
    MARKDOWN,
    ADOC;

    public static OutputFormat fromString(String value) {
        if (value == null) return MARKDOWN;
        return switch (value.toLowerCase()) {
            case "json" -> JSON;
            case "markdown", "md" -> MARKDOWN;
            case "adoc", "asciidoc" -> ADOC;
            default -> throw new IllegalArgumentException("Unknown format: " + value);
        };
    }

    public String getFileExtension() {
        switch (this) {
            case JSON:
                return ".json";
            case MARKDOWN:
                return ".md";
            case ADOC:
                return ".ad";
            default:
                throw new IllegalStateException("Unknown format: " + this);
        }
    }
}
