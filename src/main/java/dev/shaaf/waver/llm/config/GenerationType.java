package dev.shaaf.waver.llm.config;

/**
 * Type of content to generate with Waver LLM.
 */
public enum GenerationType {
    /** Generate a step-by-step tutorial. */
    TUTORIAL,
    /** Generate rules or guidelines extracted from the codebase. */
    RULES,
    /** Generate API or project documentation. */
    DOCUMENTATION,
    /** Generate blog-style explanatory content. */
    BLOG
}
