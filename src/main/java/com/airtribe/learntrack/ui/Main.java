package com.airtribe.learntrack.ui;

import java.util.Scanner;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(scanner, System.out).run();
        }
    }
}
