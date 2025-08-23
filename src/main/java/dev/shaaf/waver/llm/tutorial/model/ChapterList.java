package dev.shaaf.waver.llm.tutorial.model;

import java.util.List;

/**
 * A collection of tutorial chapters organized in order.
 *
 * @param chapterList the ordered list of chapters in the tutorial
 */
public record ChapterList (List<Chapter> chapterList){}
