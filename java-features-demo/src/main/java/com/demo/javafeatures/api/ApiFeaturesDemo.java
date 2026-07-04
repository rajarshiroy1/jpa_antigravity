package com.demo.javafeatures.api;

import com.demo.javafeatures.Flashcard;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Demonstrates Modern Java Standard API Enhancements (HTTP Client, String, Files, Optional, Process).
 */
public class ApiFeaturesDemo {

    public static List<Flashcard> getFlashcards() {
        List<Flashcard> cards = new ArrayList<>();

        cards.add(new Flashcard(
            "API-1",
            "HTTP Client API",
            "Java 11",
            "What are the benefits of the HTTP Client API introduced in Java 11 over HttpURLConnection?",
            "Introduced standard in Java 11, the HttpClient API is a modern, clean HTTP client.\n\n" +
            "Key Features:\n" +
            "  - Replaces the legacy, clunky HttpURLConnection API.\n" +
            "  - Fully supports HTTP/1.1, HTTP/2, and WebSockets.\n" +
            "  - Supports both synchronous (blocking) and asynchronous (non-blocking using CompletableFuture) requests.\n" +
            "  - Integrates nicely with Flow API (Reactive Streams) and standard input/output bodies.",
            """
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
                
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.google.com"))
                .GET()
                .build();
                
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode());
            """,
            () -> {
                System.out.println("Sending a synchronous HTTP request to www.google.com...");
                HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
                    
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.google.com"))
                    .GET()
                    .build();
                try {
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    System.out.println("HTTP Status Code: " + response.statusCode());
                    System.out.println("HTTP Protocol: " + response.version());
                    System.out.println("Response body length: " + response.body().length() + " characters");
                } catch (IOException | InterruptedException e) {
                    System.out.println("   [Error] Could not fetch URL (network might be offline/restricted): " + e.getMessage());
                }
            }
        ));

        cards.add(new Flashcard(
            "API-2",
            "String & Files API Additions",
            "Java 11",
            "What utility methods were added to String and Files in Java 11?",
            "Java 11 added simple, highly-requested utilities to simplify common operations:\n\n" +
            "String API:\n" +
            "  - 'isBlank()': Checks if a string is empty or contains only whitespace.\n" +
            "  - 'strip()': Unicode-aware whitespace removal (better than 'trim()' which only handles ASCII).\n" +
            "  - 'repeat(n)': Repeats the string n times.\n" +
            "  - 'lines()': Returns a Stream of lines from the string.\n\n" +
            "Files API:\n" +
            "  - 'Files.writeString(path, content)': Directly writes a String to a file.\n" +
            "  - 'Files.readString(path)': Directly reads file contents into a String.",
            """
            // String additions
            String text = "  Hello   ";
            System.out.println(text.strip());     // "Hello"
            System.out.println("abc".repeat(3));  // "abcabcabc"
            System.out.println(" ".isBlank());    // true
            
            // Files additions
            Path tempFile = Files.createTempFile("demo", ".txt");
            Files.writeString(tempFile, "Java 11 Files API!");
            String content = Files.readString(tempFile);
            """,
            () -> {
                String text = "  \u2005Hello World\u2005  "; // unicode spacing
                System.out.println("String.strip() (unicode-aware): '" + text.strip() + "'");
                System.out.println("String.trim() (fails unicode space): '" + text.trim() + "'");
                System.out.println("String.repeat(3): " + "Java ".repeat(3));
                System.out.println("String.isBlank() on spaces: " + "   ".isBlank());
                
                System.out.println("\nDemoing Files.writeString/readString...");
                try {
                    Path tempFile = Files.createTempFile("java_features_demo_", ".txt");
                    Files.writeString(tempFile, "Java 11 Files API write and read works flawlessly!");
                    String content = Files.readString(tempFile);
                    System.out.println("Read from temp file: " + content);
                    Files.deleteIfExists(tempFile);
                } catch (IOException e) {
                    System.out.println("   [Error] Temp file operation failed: " + e.getMessage());
                }
            }
        ));

        cards.add(new Flashcard(
            "API-3",
            "Optional API Additions",
            "Java 9",
            "What methods were added to Optional in Java 9 to improve functional flows?",
            "Java 9 added three key methods to Optional to facilitate cleaner functional chaining:\n\n" +
            "  - 'ifPresentOrElse(action, emptyAction)': Performs the action if value is present, else executes the empty action.\n" +
            "  - 'or(supplier)': Returns the current Optional if present, otherwise returns an Optional provided by the supplier.\n" +
            "  - 'stream()': Converts an Optional into a Stream of either 0 or 1 element, making it easy to filter/map in stream pipelines.",
            """
            Optional<String> optional = Optional.ofNullable(null);
            
            // ifPresentOrElse
            optional.ifPresentOrElse(
                val -> System.out.println("Found: " + val),
                () -> System.out.println("Nothing found")
            );
            
            // or
            Optional<String> fallback = optional.or(() -> Optional.of("Fallback Value"));
            """,
            () -> {
                Optional<String> emptyOpt = Optional.empty();
                
                System.out.print("ifPresentOrElse on empty Optional: ");
                emptyOpt.ifPresentOrElse(
                    val -> System.out.println("Found: " + val),
                    () -> System.out.println("Executed fallback runnable!")
                );
                
                Optional<String> fallback = emptyOpt.or(() -> Optional.of("Alternative Value"));
                System.out.println("Optional.or fallback result: " + fallback.orElse(""));
                
                long count = Stream.of(Optional.of("A"), Optional.empty(), Optional.of("B"))
                    .flatMap(Optional::stream)
                    .count();
                System.out.println("Processed Optional::stream in pipeline. Count of present optionals: " + count);
            }
        ));

        cards.add(new Flashcard(
            "API-4",
            "Process API Enhancements",
            "Java 9",
            "What is the Process API and how do you retrieve details about the current OS process?",
            "Introduced in Java 9, the enhanced Process API provides direct native process control and inspection.\n\n" +
            "Key Features:\n" +
            "  - 'ProcessHandle' class provides native process information.\n" +
            "  - Obtain current JVM PID, parent processes, start time, CPU usage, user owner, and other operating system details without launching bash/cmd commands.",
            """
            ProcessHandle currentProcess = ProcessHandle.current();
            System.out.println("Current PID: " + currentProcess.pid());
            System.out.println("Owner: " + currentProcess.info().user().orElse("Unknown"));
            """,
            () -> {
                ProcessHandle currentProcess = ProcessHandle.current();
                System.out.println("Current Java OS PID: " + currentProcess.pid());
                System.out.println("User: " + currentProcess.info().user().orElse("Unknown"));
                System.out.println("Start Instant: " + currentProcess.info().startInstant().orElse(null));
                System.out.println("Command Line: " + currentProcess.info().command().orElse("Unknown"));
            }
        ));

        return cards;
    }
}
