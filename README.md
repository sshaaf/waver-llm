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

### Add to Your Project

```xml
<dependency>
    <groupId>dev.shaaf.waver.llm</groupId>
    <artifactId>waver-llm</artifactId>
    <version>0.1.0</version>
</dependency>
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
