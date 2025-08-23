package dev.shaaf.waver.llm.config;

/**
 * Represents supported Large Language Model providers for tutorial generation.
 * Each provider has specific configuration requirements and authentication methods.
 */
public enum LLMProvider {
    /** OpenAI GPT models (GPT-4, GPT-3.5-turbo, etc.) */
    OpenAI,
    /** Google Gemini models (Gemini-1.5-pro, Gemini-1.5-flash) */
    Gemini
}
