package dev.shaaf.waver.llm.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.util.Arrays;
import java.util.HashMap;

/**
 * Factory for constructing ChatModel instances for supported LLM providers.
 */
public class ModelProviderFactory {

    static HashMap<LLMProvider, ModelType> providerModelMap = new HashMap<LLMProvider, ModelType>() {{
        put(LLMProvider.OpenAI, ModelType.OPENAI_GPT_4_MINI);
        put(LLMProvider.Gemini, ModelType.GEMINI_1_5_PRO);
    }};

    /**
     * Builds a ChatModel for the given provider using the provided API key.
     *
     * @param llmProvider the LLM provider (e.g., OpenAI, Gemini)
     * @param apiKey the API key for authentication
     * @return a configured ChatModel
     * @throws MissingConfigurationException if the provider is null or unsupported
     */
    public static ChatModel buildChatModel(LLMProvider llmProvider, String apiKey) {

        return switch (llmProvider) {
            case OpenAI -> buildOpenAIChatModel(apiKey);
            case Gemini -> buildGeminiChatModel(apiKey);
            case null, default -> {
                throw new MissingConfigurationException(
                        "Unsupported or missing LLM provider. Valid options are: " + Arrays.toString(LLMProvider.values())
                );
            }
        };
    }

    private static ChatModel buildOpenAIChatModel(String apiKey) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(providerModelMap.get(LLMProvider.OpenAI).getModelName())
                .build();
    }

    private static ChatModel buildGeminiChatModel(String apiKey) {
        return GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName(providerModelMap.get(LLMProvider.Gemini).getModelName())
                .build();
    }
}