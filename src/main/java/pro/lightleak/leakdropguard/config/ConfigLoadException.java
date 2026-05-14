package pro.lightleak.leakdropguard.config;

import java.util.List;

public final class ConfigLoadException extends Exception {
    private final List<String> errors;

    public ConfigLoadException(List<String> errors) {
        super(String.join(System.lineSeparator(), errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
