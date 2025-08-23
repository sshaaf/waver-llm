package dev.shaaf.waver.llm.tutorial.model;

/**
 * Represents a source code file with its path and content.
 *
 * @param path the absolute or relative path to the file
 * @param content the text content of the file or an error message if reading failed
 */
public record CodeFile(String path, String content) {}
