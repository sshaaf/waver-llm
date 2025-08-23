package dev.shaaf.waver.llm.tutorial.task;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.shaaf.jgraphlet.PipelineContext;
import dev.shaaf.jgraphlet.Task;
import dev.shaaf.jgraphlet.TaskRunException;
import dev.shaaf.waver.llm.tutorial.model.Abstraction;
import dev.shaaf.waver.llm.tutorial.model.Chapter;
import dev.shaaf.waver.llm.tutorial.model.GenerationContext;
import dev.shaaf.waver.llm.tutorial.prompt.IntroChapter;
import dev.shaaf.waver.llm.tutorial.prompt.TutorialWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * JGraphlet pipeline task that generates final tutorial content as Markdown files.
 * This is typically the final task in the pipeline, creating individual chapter files
 * and an index file linking all content together.
 */
public class TechnicalWriterTask implements Task<GenerationContext, GenerationContext> {
    // Get a logger instance for this class
    private static final Logger logger = Logger.getLogger(TechnicalWriterTask.class.getName());

    private ChatModel chatModel;
    private Path outputDir;

    /**
     * Creates a new TechnicalWriterTask with the specified configuration.
     *
     * @param chatModel the LLM to use for generating chapter content
     * @param outputDir the directory where tutorial files will be written
     */
    public TechnicalWriterTask(ChatModel chatModel, Path outputDir){
        this.chatModel = chatModel;
        this.outputDir = outputDir;
    }

    @Override
    public CompletableFuture<GenerationContext> execute(GenerationContext generationContext, PipelineContext context) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Files.createDirectories(outputDir);
                TutorialWriter writer = AiServices.create(TutorialWriter.class, chatModel);
                IntroChapter introChapter = AiServices.create(IntroChapter.class, chatModel);

                StringBuilder introChapterContent = new StringBuilder();
                introChapterContent.append(introChapter.writeChapter(generationContext.abstractionsAsString(), generationContext.codeAsString()));
                introChapterContent.append("## Chapters\n\n");

                List<Chapter> chapters = generationContext.chapterList().chapterList();
                List<CompletableFuture<String>> chapterFutures = IntStream.range(0, chapters.size())
                        .mapToObj(index -> {
                            // Get the chapter corresponding to the current index
                            Chapter chapter = chapters.get(index);
                            // Pass both the chapter and the index to your async method
                            return writeChapterAsync(generationContext, writer, chapter, index);
                        })
                        .collect(Collectors.toList());

                CompletableFuture.allOf(chapterFutures.toArray(new CompletableFuture[0])).join();

                chapterFutures.forEach(future -> {
                    try {
                        introChapterContent.append(future.get());
                    } catch (Exception e) {
                        throw new TaskRunException("Failed to get chapter content from a future", e);
                    }
                });

                writeChapterToDisk(outputDir, "index.md", introChapterContent.toString());
                logger.info("✅ Tutorial generated at: " + outputDir.toAbsolutePath());

                return generationContext;
            } catch (Exception e) {
                throw new TaskRunException("Failed to write technical documentation", e);
            }
        });
    }

    private CompletableFuture<String> writeChapterAsync(GenerationContext generationContext, TutorialWriter writer, Chapter chapter, Integer index) {
        return CompletableFuture.supplyAsync(() -> {
            logger.info("     - Writing chapter: " + chapter.name());

            Abstraction currentAbstraction = generationContext.abstractions().abstractions().stream()
                    .filter(a -> a.name().equals(chapter.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Could not find abstraction for chapter: " + chapter.name()));

            String relevantCode = currentAbstraction.relevantFiles().stream()
                    .flatMap(filePath -> generationContext.codeFiles().stream().filter(cf -> cf.path().equals(filePath)))
                    .map(cf -> "--- File: " + cf.path() + " ---\n" + cf.content())
                    .collect(Collectors.joining("\n\n"));

            StringBuilder chapterContent = new StringBuilder();
            // counter should start at 1
            int chapterIndex = index + 1;
            String chapterFileName = getChapterFileName(chapter.name(), chapterIndex);
            chapterContent.append(getChapterFrontMatter(chapter.name(), chapterIndex));
            chapterContent.append(writer.writeChapter(generationContext.abstractionsAsString(), chapter.name(), relevantCode));

            writeChapterToDisk(outputDir, getChapterFileName(chapter.name(), chapterIndex), chapterContent.toString());
            return String.format("* [%s](./%s)\n", chapter.name(), getChapterFileName(chapter.name(), chapterIndex));
        });
    }

    private String getChapterFileName(String chapterName, int index) {
        return String.format("%d-%s.md", index, chapterName.replaceAll("\\s+", "-"));
    }

    /**
     * Generates YAML front matter for a chapter file.
     *
     * @param chapterName the name of the chapter
     * @param index the chapter number (1-based)
     * @return YAML front matter string
     */
    public String getChapterFrontMatter(String chapterName, int index) {
        return String.format("---\n" +
                "title: \"Chapter %d: %s\"\n" +
                "order: %d\n" +
                "---\n", index, chapterName, index);
    }

    private void writeChapterToDisk(Path outputDir, String fileName, String content) {
        try {
            logger.info("     - Writing file: " + fileName);
            Files.writeString(outputDir.resolve(fileName), content);
        } catch (IOException e) {
            throw new TaskRunException(e);
        }
    }


}
