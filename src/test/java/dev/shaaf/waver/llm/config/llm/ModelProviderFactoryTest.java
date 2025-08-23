package dev.shaaf.waver.llm.config.llm;


import dev.shaaf.waver.llm.config.MissingConfigurationException;
import dev.shaaf.waver.llm.config.ModelProviderFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelProviderFactoryTest {

    private static final String TEST_API_KEY = "test-api-key";

    @Test
    void buildChatModel_withNullProvider_throwsMissingConfigurationException() {
        // Execute and verify
        assertThrows(MissingConfigurationException.class, () ->
            ModelProviderFactory.buildChatModel(null, TEST_API_KEY)
        );
    }
}