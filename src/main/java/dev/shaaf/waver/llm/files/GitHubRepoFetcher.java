package dev.shaaf.waver.llm.files;

import dev.shaaf.waver.llm.config.AppConfig;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.api.errors.JGitInternalException;
import org.eclipse.jgit.lib.PersonIdent;
import org.eclipse.jgit.revwalk.RevCommit;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Utilities for working with GitHub repositories (clone, parse URL, and inspect contributors).
 */
public class GitHubRepoFetcher {

    private static final Logger logger = Logger.getLogger(GitHubRepoFetcher.class.getName());

    /**
     * Clone a remote git repository to a deterministic temp directory and return the absolute path.
     *
     * @param gitRemoteUrl URL ending in .git
     * @return absolute path to the cloned repository
     * @throws IOException if the local path cannot be created
     */
    public static String getAndCloneRepo(String gitRemoteUrl) throws IOException {

        Path tempDir = Path.of(AppConfig.DEFAULT_GITHUB_CLONE_PATH + getNameFromRemoteURL(gitRemoteUrl));
        Logger.getLogger(GitHubRepoFetcher.class.getName()).info("Cloning repository to " + tempDir.toAbsolutePath());

        // The try-with-resources block ensures the Git object is properly closed.
        try (Git git = Git.cloneRepository()
                .setURI(gitRemoteUrl)
                .setDirectory(tempDir.toFile())
                .setCloneAllBranches(false) // You can configure the clone
                .call()) {

            logger.info("Repository cloned successfully!");
            logger.info("Current branch: " + git.getRepository().getBranch());

        } catch (JGitInternalException e) {
            logger.severe("Error while cloning repository: " + e.getMessage());
        } catch (GitAPIException e) {
            throw new RuntimeException(e);
        }

        return tempDir.toAbsolutePath().toString();
    }

    /**
     * Extract "owner/repo" from an HTTPS .git URL.
     *
     * @param urlString full remote URL
     * @return owner/repo string
     * @throws RuntimeException if the URL cannot be parsed
     */
    public static String getNameFromRemoteURL(String urlString) {
        Pattern REPO_PATTERN = Pattern.compile("^https?://[^/]+/(.*?)\\.git$");
        Matcher matcher = REPO_PATTERN.matcher(urlString);

        if (matcher.find()) {
            // Group 1 contains our desired string
            return matcher.group(1);
        }

        throw new RuntimeException("Unable to parse URL to create local copy: " + urlString);
    }

    /**
     * Return the unique set of contributors (name and email) found in the repository's commit history.
     *
     * @param repoPath path to local git repository
     * @return set of formatted contributor strings
     */
    public Set<String> getContributors(Path repoPath) throws IOException, GitAPIException {
        Set<PersonIdent> contributors = new HashSet<>();

        // Use try-with-resources to ensure the Git object is closed
        try (Git git = Git.open(repoPath.toFile())) {
            // Fetch all commits from the log
            Iterable<RevCommit> commits = git.log().all().call();

            // Iterate through commits and add unique authors
            for (RevCommit commit : commits) {
                contributors.add(commit.getAuthorIdent());
            }
        }

        // Format the output for readability
        return contributors.stream()
                .map(person -> String.format("%s <%s>", person.getName(), person.getEmailAddress()))
                .collect(Collectors.toSet());
    }

    /**
     * Extract the repository owner from a URL like https://github.com/owner/repo.git or git@github.com:owner/repo.git.
     *
     * @param repoUrl repository remote URL
     * @return owner if present, otherwise empty
     */
    public static Optional<String> getOwnerFromUrl(String repoUrl) {
        Pattern OWNER_REPO_PATTERN = Pattern.compile("[:/]([^/]+/[^/]+?)(\\.git)?$");
        Matcher matcher = OWNER_REPO_PATTERN.matcher(repoUrl);

        if (matcher.find()) {
            String ownerAndRepo = matcher.group(1); // e.g., "sshaaf/keycloak-mcp-server"
            String[] parts = ownerAndRepo.split("/");
            if (parts.length == 2) {
                return Optional.of(parts[0]); // The owner is the first part
            }
        }
        return Optional.empty();
    }

}