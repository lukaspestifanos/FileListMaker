import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static List<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static String currentFilename = null;

    public static void main(String[] args) {

        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim().toUpperCase();

            try {
                switch (choice) {
                    case "A":
                        addItem();
                        break;

                    case "D":
                        deleteItem();
                        break;

                    case "I":
                        insertItem();
                        break;

                    case "M":
                        moveItem();
                        break;

                    case "V":
                        viewList();
                        break;

                    case "C":
                        clearList();
                        break;

                    case "O":
                        openList();
                        break;

                    case "S":
                        saveList();
                        break;

                    case "Q":
                        running = quitProgram();
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }

        System.out.println("Program ended.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Menu:");
        System.out.println("A - Add an item");
        System.out.println("D - Delete an item");
        System.out.println("I - Insert an item");
        System.out.println("M - Move an item");
        System.out.println("V - View the list");
        System.out.println("C - Clear the list");
        System.out.println("O - Open a list file");
        System.out.println("S - Save the current list");
        System.out.println("Q - Quit");
        System.out.print("Choice: ");
    }

    private static void addItem() {
        System.out.print("Enter item: ");
        String item = scanner.nextLine();
        list.add(item);
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        viewList();
        if (list.isEmpty()) return;

        System.out.print("Enter index to delete: ");
        int index = readIndex();

        if (validIndex(index)) {
            list.remove(index);
            needsToBeSaved = true;
        } else {
            System.out.println("Invalid index.");
        }
    }

    private static void insertItem() {
        viewList();

        System.out.print("Enter index to insert at: ");
        int index = readIndex();

        System.out.print("Enter item: ");
        String item = scanner.nextLine();

        if (index >= 0 && index <= list.size()) {
            list.add(index, item);
            needsToBeSaved = true;
        } else {
            System.out.println("Invalid index.");
        }
    }

    private static void moveItem() {
        viewList();
        if (list.isEmpty()) return;

        System.out.print("Index to move: ");
        int from = readIndex();

        System.out.print("New position: ");
        int to = readIndex();

        if (validIndex(from) && to >= 0 && to <= list.size()) {
            String item = list.remove(from);
            list.add(to, item);
            needsToBeSaved = true;
        } else {
            System.out.println("Invalid indices.");
        }
    }

    private static void viewList() {
        System.out.println();
        System.out.println("Current List:");

        if (list.isEmpty()) {
            System.out.println("(List is empty)");
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            System.out.println(i + ": " + list.get(i));
        }
    }

    private static void clearList() {
        list.clear();
        needsToBeSaved = true;
        System.out.println("List cleared.");
    }

    private static void openList() throws IOException {
        if (needsToBeSaved && !list.isEmpty()) {
            System.out.print("Unsaved changes. Save first? (Y N): ");
            String ans = scanner.nextLine().trim().toUpperCase();

            if (ans.equals("Y")) {
                saveList();
            }
        }

        System.out.print("Enter filename (no extension): ");
        String name = scanner.nextLine().trim();
        currentFilename = name + ".txt";

        Path path = Path.of(currentFilename);

        if (!Files.exists(path)) {
            System.out.println("File not found.");
            return;
        }

        list = Files.readAllLines(path);
        needsToBeSaved = false;

        System.out.println("File loaded.");
    }

    private static void saveList() throws IOException {
        if (currentFilename == null) {
            System.out.print("Enter filename (no extension): ");
            String name = scanner.nextLine().trim();
            currentFilename = name + ".txt";
        }

        Path path = Path.of(currentFilename);

        Files.write(path, list, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        needsToBeSaved = false;

        System.out.println("List saved to " + currentFilename);
    }

    private static boolean quitProgram() throws IOException {
        if (needsToBeSaved && !list.isEmpty()) {
            System.out.print("Unsaved changes. Save before quitting? (Y N): ");
            String ans = scanner.nextLine().trim().toUpperCase();

            if (ans.equals("Y")) {
                saveList();
            }
        }
        return false;
    }

    private static boolean validIndex(int index) {
        return index >= 0 && index < list.size();
    }

    private static int readIndex() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
