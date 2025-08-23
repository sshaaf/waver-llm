package dev.shaaf.waver.llm.config;

/**
 * Provider-specific configuration interface using sealed pattern with records.
 * This sealed interface ensures type safety and exhaustiveness checking for LLM provider configurations.
 */
public sealed interface ProviderConfig {
    
    /**
     * Gets the API key for the LLM provider.
     *
     * @return the API key string
     */
    String getApiKey();

    /**
     * Configuration record for OpenAI API.
     *
     * @param apiKey the OpenAI API key
     */
    record OpenAI(String apiKey) implements ProviderConfig {
        @Override
        public String getApiKey() {
            return apiKey;
        }
    }

    /**
     * Configuration record for Google Gemini API.
     *
     * @param apiKey the Google AI API key
     */
    record Gemini(String apiKey) implements ProviderConfig {
        @Override
        public String getApiKey() {
            return apiKey;
        }
    }
}