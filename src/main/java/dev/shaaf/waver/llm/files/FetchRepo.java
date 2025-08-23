package dev.shaaf.waver.llm.files;

import dev.shaaf.waver.llm.tutorial.model.CodeFile;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility for crawling a local directory and returning file contents as CodeFile instances.
 */
public class FetchRepo {

    /**
     * Crawl a directory for Java source files.
     *
     * @param rootDirectory absolute or relative path to start crawling
     * @return list of CodeFile objects read from disk
     * @throws IOException if walking the file tree fails
     */
    public static List<CodeFile> crawl(String rootDirectory) throws IOException {
        return crawl(rootDirectory, List.of(".java"), new ArrayList<>());
    }

    /**
     * Crawl a directory with include and exclude extension filters.
     *
     * @param rootDirectory base path to traverse
     * @param fileIncludeExtensions list of file suffixes to include (e.g., .java); empty or null means include all
     * @param fileExtensionsExclude list of file suffixes to exclude; empty or null means exclude none
     * @return list of CodeFile objects for matching files
     * @throws IOException if an I/O error occurs
     */
    public static List<CodeFile> crawl(String rootDirectory, List<String> fileIncludeExtensions, List<String> fileExtensionsExclude) throws IOException {
        List<Path> files = new ArrayList<>();

        // Handle null lists gracefully by treating them as empty.
        final List<String> includes = (fileIncludeExtensions == null) ? Collections.emptyList() : fileIncludeExtensions;
        final List<String> excludes = (fileExtensionsExclude == null) ? Collections.emptyList() : fileExtensionsExclude;

        Files.walkFileTree(Paths.get(rootDirectory), new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (!Files.isDirectory(file)) {
                    String fileName = file.toString();

                    // Check for exclusion first, as it has higher priority.
                    boolean isExcluded = excludes.stream().anyMatch(fileName::endsWith);

                    if (!isExcluded) {
                        // If the include list is empty, include all files not excluded.
                        // Otherwise, check if the file matches any include extension.
                        boolean isIncluded = includes.isEmpty() || includes.stream().anyMatch(fileName::endsWith);

                        if (isIncluded) {
                            files.add(file);
                        }
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });

        // Map paths to CodeFile instances, capturing read errors as content messages.
        return files.stream().map(path -> {
            try {
                return new CodeFile(path.toString(), Files.readString(path));
            } catch (IOException e) {
                return new CodeFile(path.toString(), "Error reading file: " + e.getMessage());
            }
        }).collect(Collectors.toList());
    }
}