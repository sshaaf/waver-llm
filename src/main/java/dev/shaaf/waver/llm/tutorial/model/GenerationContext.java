package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Immutable context object that holds all data needed during tutorial generation.
 * This record is passed through the pipeline stages and updated using with* methods.
 *
 * @param codeFiles the source code files from the analyzed project
 * @param abstractions the identified code abstractions and concepts
 * @param relationshipAnalysis analysis of how abstractions relate to each other
 * @param chapterList the organized chapter structure for the tutorial
 * @param metadata the tutorial metadata like title, description, etc.
 */
public record GenerationContext(
        List<CodeFile> codeFiles,
        AbstractionList abstractions,
        RelationshipAnalysis relationshipAnalysis,
        ChapterList chapterList,
        TutorialMetadata metadata
) {


    /**
     * Creates a new GenerationContext with updated code files.
     *
     * @param codeFiles the new code files to use
     * @return a new GenerationContext with the updated code files
     */
    public GenerationContext withCodeFiles(List<CodeFile> codeFiles) {
        return new GenerationContext(codeFiles, this.abstractions, this.relationshipAnalysis, this.chapterList, this.metadata);
    }

    /**
     * Creates a new GenerationContext with updated tutorial metadata.
     *
     * @param metadata the new tutorial metadata to use
     * @return a new GenerationContext with the updated metadata
     */
    public GenerationContext withTutorialMetadata(TutorialMetadata metadata) {
        return new GenerationContext(this.codeFiles, this.abstractions, this.relationshipAnalysis, this.chapterList, metadata);
    }

    /**
     * Creates a new GenerationContext with updated abstractions.
     *
     * @param abstractions the new abstractions to use
     * @return a new GenerationContext with the updated abstractions
     */
    public GenerationContext withAbstractions(AbstractionList abstractions) {
        return new GenerationContext(this.codeFiles, abstractions, this.relationshipAnalysis, this.chapterList, this.metadata);
    }

    /**
     * Creates a new GenerationContext with updated relationship analysis.
     *
     * @param relationshipAnalysis the new relationship analysis to use
     * @return a new GenerationContext with the updated relationship analysis
     */
    public GenerationContext withRelationshipAnalysis(RelationshipAnalysis relationshipAnalysis) {
        return new GenerationContext(this.codeFiles, this.abstractions, relationshipAnalysis, this.chapterList, this.metadata);
    }

    /**
     * Creates a new GenerationContext with updated chapter list.
     *
     * @param chapterList the new chapter list to use
     * @return a new GenerationContext with the updated chapter list
     */
    public GenerationContext withChapterList(ChapterList chapterList) {
        return new GenerationContext(this.codeFiles, this.abstractions, this.relationshipAnalysis, chapterList, this.metadata);
    }


    /**
     * Converts all code files into a single formatted string for LLM processing.
     *
     * @return formatted string containing all code files with path headers
     */
    public String codeAsString() {
        return codeFiles.stream()
                .map(file -> "--- File: " + file.path() + " ---\n" + file.content())
                .collect(Collectors.joining("\n\n"));
    }

    /**
     * Converts all abstraction names into a comma-separated string.
     *
     * @return comma-separated list of abstraction names
     */
    public String abstractionsAsString() {
        return abstractions.abstractions().stream()
                .map(Abstraction::name)
                .collect(Collectors.joining(", "));
    }

}