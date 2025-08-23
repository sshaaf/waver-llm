package dev.shaaf.waver.llm.config;

/**
 * Exception thrown when required configuration is missing or invalid.
 * This is a runtime exception that indicates a fatal configuration error.
 */
public class MissingConfigurationException extends IllegalStateException {
    
    /**
     * Constructs a new MissingConfigurationException with the specified detail message.
     *
     * @param message the detail message describing the missing configuration
     */
    public MissingConfigurationException(String message) {
        super(message);
    }
}
