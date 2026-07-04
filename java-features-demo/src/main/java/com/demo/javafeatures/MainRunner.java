package com.demo.javafeatures;

import com.demo.javafeatures.syntax.SyntaxFeaturesDemo;
import com.demo.javafeatures.oop.OopFeaturesDemo;
import com.demo.javafeatures.collections.CollectionsFeaturesDemo;
import com.demo.javafeatures.collections.StreamsDeepDiveDemo;
import com.demo.javafeatures.concurrency.ConcurrencyFeaturesDemo;
import com.demo.javafeatures.api.ApiFeaturesDemo;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive Console-based Flashcard and Interview Practice App for Java 9-21.
 */
public class MainRunner {

    // ANSI Escape codes for beautiful console formatting
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String PURPLE = "\u001B[35m";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMainMenu();
            System.out.print(BOLD + "Select a category [0-6]: " + RESET);
            String input = scanner.nextLine().trim();
            if ("0".equals(input)) {
                System.out.println(GREEN + "\nHappy studying and good luck with your interviews! Goodbye!\n" + RESET);
                break;
            }

            List<Flashcard> selectedCards = switch (input) {
                case "1" -> SyntaxFeaturesDemo.getFlashcards();
                case "2" -> OopFeaturesDemo.getFlashcards();
                case "3" -> CollectionsFeaturesDemo.getFlashcards();
                case "4" -> ConcurrencyFeaturesDemo.getFlashcards();
                case "5" -> ApiFeaturesDemo.getFlashcards();
                case "6" -> StreamsDeepDiveDemo.getFlashcards();
                default -> null;
            };

            if (selectedCards == null) {
                System.out.println(RED + "\n[!] Invalid selection. Please enter a number between 0 and 6.\n" + RESET);
                continue;
            }

            runSubMenu(scanner, selectedCards);
        }
        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println(CYAN + BOLD + "\n==================================================" + RESET);
        System.out.println(CYAN + BOLD + "    JAVA 9 to 21 INTERVIEW PREP & FLASHCARDS      " + RESET);
        System.out.println(CYAN + BOLD + "==================================================" + RESET);
        System.out.println("  1. " + BOLD + "Syntax & Language Enhancements" + RESET + " (var, switch, text blocks...)");
        System.out.println("  2. " + BOLD + "Object-Oriented Programming" + RESET + " (Records, Sealed, Pattern Matching...)");
        System.out.println("  3. " + BOLD + "Collections & Streams" + RESET + " (Factories, Sequenced, Stream API...)");
        System.out.println("  4. " + BOLD + "Concurrency" + RESET + " (Virtual Threads)");
        System.out.println("  5. " + BOLD + "Standard APIs & Process Management" + RESET + " (HTTP Client, String/Files, Process API...)");
        System.out.println("  6. " + BOLD + "Streams & Collectors Deep Dive" + RESET + " (groupingBy, partitioningBy...)");
        System.out.println("  0. " + RED + "Exit" + RESET);
        System.out.println(CYAN + "--------------------------------------------------" + RESET);
    }

    private static void runSubMenu(Scanner scanner, List<Flashcard> cards) {
        while (true) {
            System.out.println(PURPLE + BOLD + "\n==============================================" + RESET);
            System.out.println(PURPLE + BOLD + "               SELECT A FEATURE               " + RESET);
            System.out.println(PURPLE + BOLD + "==============================================" + RESET);
            for (int i = 0; i < cards.size(); i++) {
                Flashcard card = cards.get(i);
                System.out.printf("  %d. [%s] %s %s(%s)%s%n", 
                    (i + 1), card.id(), BOLD + card.title() + RESET, YELLOW, card.javaVersion(), RESET);
            }
            System.out.println("  0. " + RED + "Back to Main Menu" + RESET);
            System.out.println(PURPLE + "----------------------------------------------" + RESET);
            System.out.print(BOLD + "Select option: " + RESET);
            
            String choiceInput = scanner.nextLine().trim();
            if ("0".equals(choiceInput)) {
                break;
            }

            int index;
            try {
                index = Integer.parseInt(choiceInput) - 1;
            } catch (NumberFormatException e) {
                index = -1;
            }

            if (index < 0 || index >= cards.size()) {
                System.out.println(RED + "[!] Invalid selection." + RESET);
                continue;
            }

            presentFlashcard(scanner, cards.get(index));
        }
    }

    private static void presentFlashcard(Scanner scanner, Flashcard card) {
        // Step 1: Print Question
        System.out.println("\n" + CYAN + BOLD + "┌────────────────────────────────────────────────────────────────────────────" + RESET);
        System.out.printf("%s│ FLASHCARD: %s [%s] (%s)%s%n", CYAN + BOLD, card.title(), card.id(), card.javaVersion(), RESET);
        System.out.println(CYAN + BOLD + "├────────────────────────────────────────────────────────────────────────────" + RESET);
        System.out.println("│ " + BOLD + "Q: " + card.question() + RESET);
        System.out.println(CYAN + BOLD + "└────────────────────────────────────────────────────────────────────────────" + RESET);
        
        System.out.print("\nPress " + GREEN + "Enter" + RESET + " to reveal the concept & code snippet...");
        scanner.nextLine();

        // Step 2: Print Answer / Concept
        System.out.println("\n" + YELLOW + BOLD + "┌───────────────────────────── CONCEPT & RECALL ─────────────────────────────" + RESET);
        for (String line : card.answer().split("\n")) {
            System.out.println("│ " + line);
        }
        System.out.println(YELLOW + BOLD + "├─────────────────────────────── CODE PATTERN ───────────────────────────────" + RESET);
        for (String line : card.codeSnippet().split("\n")) {
            System.out.println("│ " + line);
        }
        System.out.println(YELLOW + BOLD + "└────────────────────────────────────────────────────────────────────────────" + RESET);

        System.out.print("\nPress " + GREEN + "Enter" + RESET + " to execute the live code example...");
        scanner.nextLine();

        // Step 3: Execute Action
        System.out.println("\n" + GREEN + BOLD + "┌───────────────────────────── RUNNING EXAMPLE ─────────────────────────────" + RESET);
        try {
            card.demoAction().run();
        } catch (Exception e) {
            System.out.println(RED + "│ Exception during execution: " + e.getMessage() + RESET);
            e.printStackTrace();
        }
        System.out.println(GREEN + BOLD + "└────────────────────────────────────────────────────────────────────────────" + RESET);

        System.out.print("\nPress " + GREEN + "Enter" + RESET + " to return to list...");
        scanner.nextLine();
    }
}
