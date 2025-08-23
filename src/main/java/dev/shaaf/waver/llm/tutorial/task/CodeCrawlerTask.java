package dev.shaaf.waver.llm.tutorial.task;

import java.util.concurrent.CompletableFuture;
import dev.shaaf.jgraphlet.PipelineContext;
import dev.shaaf.jgraphlet.Task;
import dev.shaaf.jgraphlet.TaskRunException;
import dev.shaaf.waver.llm.files.FetchRepo;
import dev.shaaf.waver.llm.files.GitHubRepoFetcher;
import dev.shaaf.waver.llm.tutorial.model.GenerationContext;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

/**
 * JGraphlet pipeline task that crawls source code from local directories or Git repositories.
 * This is typically the first task in the tutorial generation pipeline, converting input paths
 * or URLs into structured CodeFile objects for analysis.
 */
public class CodeCrawlerTask implements Task<String, GenerationContext> {

    private static final Logger logger = Logger.getLogger(CodeCrawlerTask.class.getName());

    @Override
    public CompletableFuture<GenerationContext> execute(String inputString, PipelineContext context) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                InputType inputType = checkInputType(inputString);
                logger.info("Input type: " + inputType);

                if(inputType == InputType.GIT_URL){
                    return new GenerationContext(FetchRepo.crawl(GitHubRepoFetcher.getAndCloneRepo(inputString)), null, null, null,null);
                }
                else if(inputType == InputType.LOCAL_DIRECTORY){
                    return new GenerationContext(FetchRepo.crawl(inputString), null, null, null, null);
                }
                else
                    throw new RuntimeException("Invalid input type "+inputString);
            } catch (Exception e) {
                throw new TaskRunException("Failed to crawl code", e);
            }
        });
    }

    /**
     * Enumeration of supported input types for code crawling.
     */
    public enum InputType {
        /** Git repository URL ending in .git */
        GIT_URL,
        /** Local filesystem directory path */
        LOCAL_DIRECTORY,
        /** Invalid or unsupported input format */
        INVALID
    }


    static InputType checkInputType(String inputString) throws InvalidPathException {

        if (inputString == null || inputString.isBlank()) {
            throw new InvalidPathException(inputString, "Invalid path");
        }

        if((inputString.startsWith("https://") || inputString.startsWith("http://") || inputString.startsWith("git@"))
                && inputString.endsWith(".git")){
            URI.create(inputString);
            return InputType.GIT_URL;
        }

        Path path = Paths.get(inputString);
        if (Files.isDirectory(path))
            return InputType.LOCAL_DIRECTORY;

        throw new InvalidPathException(inputString, "Invalid path");
    }



}
