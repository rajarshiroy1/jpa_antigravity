package com.demo.javafeatures;

/**
 * Represents a learning flashcard for a Java feature.
 * Built using the Java 16 Record feature to eliminate boilerplate.
 */
public record Flashcard(
    String id,
    String title,
    String javaVersion,
    String question,
    String answer,
    String codeSnippet,
    Runnable demoAction
) {}
