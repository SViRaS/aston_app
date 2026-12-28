package aston;

import aston.menu.ConsoleMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(scanner, System.out).run();
        }
    }
}
