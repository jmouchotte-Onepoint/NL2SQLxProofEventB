package generic.project.app.ollama;

public enum OllamaEnum {

    USER("user"),
    SYSTEM("system"),
    TEMPERATURE("temperature"),
    NUM_PREDICT("num_predict");

    private final String value;

    OllamaEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
