# 🌊 Waver LLM

**Transform your codebase into compelling tutorials with the power of AI**

Waver LLM is an intelligent library that automatically analyzes your Java projects and generates comprehensive, beginner-friendly tutorials. By leveraging large language models and sophisticated code analysis, it transforms complex codebases into structured learning materials that developers actually want to read.

[![MIT License](https://img.shields.io/badge/License-MIT-green.svg)](https://choosealicense.com/licenses/mit/)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Maven Central](https://img.shields.io/badge/Maven%20Central-0.1.0-blue.svg)](https://central.sonatype.com/)

## ✨ What Makes Waver LLM Special

- **🧠 Smart Code Analysis**: Automatically identifies abstractions, relationships, and key concepts in your codebase
- **📚 Tutorial Generation**: Creates structured, progressive tutorials that guide learners step-by-step  
- **🎯 Multiple Output Formats**: Generate Markdown, HTML, or PDF documentation
- **🤖 LLM Provider Flexibility**: Works with OpenAI, Google Gemini, and other LangChain4j-supported providers
- **⚡ Pipeline-Based Architecture**: Built on JGraphlet for efficient, concurrent processing

## 🚀 Quick Start

### Prerequisites

- Java 21 or higher
- Maven 3.6+
- API key for your preferred LLM provider (OpenAI, Google Gemini, etc.)

## 👨‍💻 Getting Started for Developers

### Add Waver LLM to Your Project

#### Maven

Add this dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>dev.shaaf.waver.llm</groupId>
    <artifactId>waver-llm</artifactId>
    <version>0.1.0</version>
</dependency>
```

#### Gradle

Add this to your `build.gradle`:

```gradle
implementation 'dev.shaaf.waver.llm:waver-llm:0.1.0'
```

#### Gradle (Kotlin DSL)

For `build.gradle.kts`:

```kotlin
implementation("dev.shaaf.waver.llm:waver-llm:0.1.0")
```

### Required Dependencies

Waver LLM requires [JGraphlet](https://github.com/sshaaf/jgraphlet) for pipeline processing. Add it to your project:

**Maven:**
```xml
<dependency>
    <groupId>dev.shaaf.jgraphlet</groupId>
    <artifactId>jgraphlet</artifactId>
    <version>1.0.0</version>
</dependency>
```

**Gradle:**
```gradle
implementation 'dev.shaaf.jgraphlet:jgraphlet:1.0.0'
```

### Basic Usage

```java
import dev.shaaf.waver.llm.config.AppConfig;
import dev.shaaf.waver.llm.config.LLMProvider;
import dev.shaaf.waver.llm.config.GenerationType;
import dev.shaaf.waver.llm.config.FormatConverter.OutputFormat;

// Configure your tutorial generation
AppConfig config = new AppConfig(
    "/path/to/your/source/code",          // Input path
    "/path/to/output/tutorials",          // Output path  
    LLMProvider.OPENAI,                   // LLM provider
    "your-api-key-here",                  // API key
    true,                                 // Verbose logging
    "My Awesome Project",                 // Project name
    OutputFormat.MARKDOWN,                // Output format
    GenerationType.TUTORIAL               // Generation type
);

// The magic happens here - create your tutorial pipeline
// (Integration with JGraphlet pipeline components)
```

### Configuration Examples

#### OpenAI Configuration

```java
import dev.shaaf.waver.llm.config.ProviderConfig;

// Using OpenAI GPT-4
ProviderConfig.OpenAI openAIConfig = new ProviderConfig.OpenAI("your-openai-api-key");
AppConfig config = new AppConfig(
    "src/main/java",                    // Source code path
    "docs/tutorials",                   // Output directory
    LLMProvider.OPENAI,                 // Provider
    openAIConfig.getApiKey(),           // API key
    true,                              // Verbose logging
    "Your Project Name",               // Project name
    OutputFormat.MARKDOWN,             // Output format
    GenerationType.TUTORIAL            // Type
);
```

#### Google Gemini Configuration

```java
// Using Google Gemini
ProviderConfig.Gemini geminiConfig = new ProviderConfig.Gemini("your-gemini-api-key");
AppConfig config = new AppConfig(
    "src/main/java",
    "docs/tutorials", 
    LLMProvider.GEMINI,
    geminiConfig.getApiKey(),
    true,
    "Your Project Name",
    OutputFormat.HTML,                 // Generate HTML output
    GenerationType.TUTORIAL
);
```

### Complete Integration Example

```java
import dev.shaaf.jgraphlet.*;
import dev.shaaf.waver.llm.config.*;
import dev.shaaf.waver.llm.tutorial.model.GenerationContext;
import dev.shaaf.waver.llm.tutorial.task.*;
import dev.langchain4j.model.chat.ChatLanguageModel;

public class TutorialGenerator {
    
    public static void generateTutorial(String projectPath, String outputPath) {
        // 1. Configure the application
        AppConfig config = new AppConfig(
            projectPath,
            outputPath,
            LLMProvider.OPENAI,
            System.getenv("OPENAI_API_KEY"),  // Use environment variable
            true,
            "My Java Project",
            OutputFormat.MARKDOWN,
            GenerationType.TUTORIAL
        );
        
        // 2. Create LLM model instance
        ChatLanguageModel chatModel = ModelProviderFactory
            .createChatModel(LLMProvider.OPENAI, config.apiKey());
        
        // 3. Build the processing pipeline
        Pipeline<GenerationContext> pipeline = PipelineBuilder
            .startsWith(new CodeCrawlerTask())
            .then(new IdentifyAbstractionsTask(chatModel))
            .then(new IdentifyRelationshipsTask(chatModel))
            .then(new ChapterOrganizerTask(chatModel))
            .then(new MetaInfoTask(chatModel))
            .finallyWith(new TechnicalWriterTask(chatModel, config))
            .build();
        
        // 4. Execute pipeline
        try {
            GenerationContext initialContext = new GenerationContext()
                .withConfig(config)
                .withProjectPath(projectPath);
                
            GenerationContext result = pipeline.execute(initialContext).join();
            
            System.out.println("Tutorial generated successfully!");
            System.out.println("Output location: " + result.getOutputPath());
            
        } catch (Exception e) {
            System.err.println("Tutorial generation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```

### Output Format Options

Generate tutorials in multiple formats:

```java
// Markdown (default)
AppConfig markdownConfig = new AppConfig(/* ... */, OutputFormat.MARKDOWN, /* ... */);

// HTML for web publishing
AppConfig htmlConfig = new AppConfig(/* ... */, OutputFormat.HTML, /* ... */);

// PDF for offline reading
AppConfig pdfConfig = new AppConfig(/* ... */, OutputFormat.PDF, /* ... */);

// Convert existing markdown to other formats
FormatConverter converter = new FormatConverter();
converter.convertFile(
    Paths.get("tutorial.md"), 
    Paths.get("tutorial.pdf"), 
    OutputFormat.PDF
);
```

### Environment Variables

For security, store API keys as environment variables:

```bash
# Set environment variables
export OPENAI_API_KEY="your-openai-api-key-here"
export GEMINI_API_KEY="your-gemini-api-key-here"
```

```java
// Use in your code
String apiKey = System.getenv("OPENAI_API_KEY");
if (apiKey == null) {
    throw new MissingConfigurationException("OPENAI_API_KEY environment variable not set");
}

### Best Practices

#### Error Handling

```java
try {
    GenerationContext result = pipeline.execute(initialContext).join();
    System.out.println("✅ Tutorial generated: " + result.getOutputPath());
} catch (MissingConfigurationException e) {
    System.err.println("❌ Configuration error: " + e.getMessage());
} catch (Exception e) {
    System.err.println("❌ Generation failed: " + e.getMessage());
    // Log full stack trace for debugging
    logger.severe("Pipeline execution failed", e);
}
```

#### Performance Tips

```java
// For large codebases, enable verbose logging to monitor progress
AppConfig config = new AppConfig(
    projectPath, outputPath, provider, apiKey,
    true,  // ← Enable verbose logging
    projectName, format, type
);

// Consider filtering files to process
CodeCrawlerTask crawler = new CodeCrawlerTask();
// Only process main source files, skip test files
GenerationContext context = new GenerationContext()
    .withIncludePatterns(List.of("**/*.java"))
    .withExcludePatterns(List.of("**/test/**", "**/*Test.java"));
```

#### API Rate Limiting

```java
// For OpenAI: Be mindful of rate limits
// Consider adding delays between API calls for large projects
ChatLanguageModel chatModel = OpenAiChatModel.builder()
    .apiKey(apiKey)
    .modelName("gpt-4")
    .timeout(Duration.ofSeconds(60))  // Increase timeout for complex analysis
    .build();
```

### Troubleshooting

| Issue | Solution |
|-------|----------|
| `MissingConfigurationException` | Ensure API key environment variable is set |
| Out of memory errors | Increase JVM heap size: `-Xmx4g` |
| API rate limit exceeded | Add delays between requests or use GPT-3.5 instead of GPT-4 |
| Empty tutorial output | Check if source path contains Java files and is accessible |
| PDF generation fails | Ensure `wkhtmltopdf` is installed and available in PATH |

### Need Help?

- 📖 Check the [JavaDoc documentation](https://central.sonatype.com/artifact/dev.shaaf.waver.llm/waver-llm/0.1.0)
- 🐛 Report issues on [GitHub Issues](https://github.com/sshaaf/waver-llm/issues)  
- 💬 Join discussions in [GitHub Discussions](https://github.com/sshaaf/waver-llm/discussions)

### Using JGraphlet Pipeline Tasks

Waver LLM is built on [JGraphlet](https://github.com/sshaaf/jgraphlet) for pipeline-based processing. Here's how you can chain the tutorial generation tasks:

```java
import dev.shaaf.jgraphlet.Pipeline;
import dev.shaaf.jgraphlet.PipelineBuilder;
import dev.shaaf.waver.llm.tutorial.task.*;

// Create a tutorial generation pipeline
Pipeline<GenerationContext> pipeline = PipelineBuilder
    .startsWith(new CodeCrawlerTask(config))
    .then(new IdentifyAbstractionsTask(chatModel))
    .then(new IdentifyRelationshipsTask(chatModel))
    .then(new ChapterOrganizerTask(chatModel))
    .then(new MetaInfoTask(chatModel))
    .finallyWith(new TechnicalWriterTask(chatModel, config))
    .build();

// Execute the pipeline
GenerationContext context = new GenerationContext(/* initial data */);
GenerationContext result = pipeline.execute(context).join();
```

## 🏗️ Architecture Overview

### Tutorial Generation Components

| Class | Purpose |
|-------|---------|
| **`TutorialWriter`** | Main tutorial generation orchestrator that creates chapter content using LLM |
| **`AbstractionAnalyzer`** | Identifies and categorizes code abstractions (classes, interfaces, patterns) |
| **`RelationshipAnalyzer`** | Analyzes dependencies and relationships between code components |
| **`ChapterOrderAnalyzer`** | Determines the optimal order for presenting tutorial chapters |
| **`MetaInfoAnalyzer`** | Deduces meta information about the tutorial being generated |

### Configuration System

| Class | Purpose |
|-------|---------|
| **`AppConfig`** | Main application configuration record containing all runtime parameters |
| **`LLMProvider`** | Enumeration of supported LLM providers (OpenAI, Gemini, etc.) |
| **`ModelProviderFactory`** | Factory pattern implementation for creating LLM provider instances |
| **`FormatConverter`** | Handles conversion between output formats (Markdown, HTML, PDF) |

### Task Pipeline Components

All classes in the `task` package extend JGraphlet's `Task` interface, enabling:
- **Concurrent execution** of independent analysis steps
- **Composable pipelines** for different tutorial generation workflows  
- **Error handling and recovery** at each pipeline stage
- **Progress tracking** and intermediate result inspection

## 📖 Tutorial Generation Process

1. **Code Discovery**: `CodeCrawlerTask` recursively scans your project structure
2. **Abstraction Identification**: `IdentifyAbstractionsTask` finds key concepts and patterns
3. **Relationship Mapping**: `IdentifyRelationshipsTask` analyzes how components interact
4. **Chapter Organization**: `ChapterOrganizerTask` determines optimal learning sequence
5. **Meta Information**: `MetaInfoTask` generates tutorial metadata and context
6. **Content Generation**: `TechnicalWriterTask` creates the final tutorial content

## 🛠️ Building Locally

### Clone and Build

```bash
# Clone the repository
git clone https://github.com/sshaaf/waver-llm.git
cd waver-llm

# Build with Maven
mvn clean compile

# Run tests
mvn test

# Create distribution JAR
mvn package
```

### Development Setup

```bash
# Install to local Maven repository
mvn install

# Generate JavaDoc
mvn javadoc:javadoc

# Run with verbose output
mvn exec:java -Dexec.mainClass="your.main.Class" -Dexec.args="--verbose"
```

## 🔗 Dependencies

Waver LLM leverages several powerful libraries:

- **[JGraphlet](https://github.com/sshaaf/jgraphlet)** - Pipeline processing framework
- **[LangChain4j](https://github.com/langchain4j/langchain4j)** - LLM integration and AI services
- **[JGit](https://www.eclipse.org/jgit/)** - Git repository operations
- **[Flexmark](https://github.com/vsch/flexmark-java)** - Markdown processing and PDF generation
- **[Jackson](https://github.com/FasterXML/jackson)** - JSON/YAML processing

## 📋 Requirements

- **Java 21+** - Takes advantage of modern Java features
- **Maven 3.6+** - For build and dependency management
- **LLM API Access** - OpenAI, Google Gemini, or other supported providers

## 🤝 Contributing

We welcome contributions! Whether you want to:
- Add support for new LLM providers
- Improve tutorial generation algorithms  
- Enhance output formatting options
- Fix bugs or improve documentation

Please feel free to open issues and submit pull requests.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🔗 Links

- **GitHub**: [https://github.com/sshaaf/waver-llm](https://github.com/sshaaf/waver-llm)
- **Issues**: [https://github.com/sshaaf/waver-llm/issues](https://github.com/sshaaf/waver-llm/issues)
- **Maven Central**: [https://central.sonatype.com/](https://central.sonatype.com/)
- **Author**: [Shaaf Syed](https://shaaf.dev)

---

_Built with ❤️ for the Java community_ • Transform code into knowledge*
