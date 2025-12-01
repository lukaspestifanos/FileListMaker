import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileListMaker {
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
                    case "A": addItem(); break;
                    case "D": deleteItem(); break;
                    case "I": insertItem(); break;
                    case "M": moveItem(); break;
                    case "V": viewList(); break;
                    case "C": clearList(); break;
                    case "O": openList(); break;
                    case "S": saveList(); break;
                    case "Q": running = quitProgram(); break;
                    default: System.out.println("Invalid option.");
                }
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nMenu:");
        System.out.println("A - Add");
        System.out.println("D - Delete");
        System.out.println("I - Insert");
        System.out.println("M - Move");
        System.out.println("V - View");
        System.out.println("C - Clear");
        System.out.println("O - Open");
        System.out.println("S - Save");
        System.out.println("Q - Quit");
        System.out.print("Choice: ");
    }

    private static void addItem() {
        System.out.print("Enter item: ");
        list.add(scanner.nextLine());
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        viewList();
        System.out.print("Index to delete: ");
        int index = Integer.parseInt(scanner.nextLine());
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            needsToBeSaved = true;
        }
    }

    private static void insertItem() {
        viewList();
        System.out.print("Index to insert at: ");
        int index = Integer.parseInt(scanner.nextLine());
        System.out.print("Item: ");
        String item = scanner.nextLine();
        if (index >= 0 && index <= list.size()) {
            list.add(index, item);
            needsToBeSaved = true;
        }
    }

    private static void moveItem() {
        viewList();
        System.out.print("Index to move: ");
        int from = Integer.parseInt(scanner.nextLine());
        System.out.print("Move to index: ");
        int to = Integer.parseInt(scanner.nextLine());
        if (from >= 0 && from < list.size() && to >= 0 && to <= list.size()) {
            String item = list.remove(from);
            list.add(to, item);
            needsToBeSaved = true;
        }
    }

    private static void viewList() {
        System.out.println("\nCurrent List:");
        for (int i = 0; i < list.size(); i++) {
            System.out.println(i + ": " + list.get(i));
        }
    }

    private static void clearList() {
        list.clear();
        needsToBeSaved = true;
    }

    private static void openList() throws IOException {
        if (needsToBeSaved) {
            System.out.print("Unsaved changes. Save first? (Y/N): ");
            String response = scanner.nextLine().trim().toUpperCase();
            if (response.equals("Y")) saveList();
        }

        System.out.print("Enter filename: ");
        String filename = scanner.nextLine().trim() + ".txt";

        list = loadFile(filename);
        currentFilename = filename;
        needsToBeSaved = false;
        System.out.println("Loaded " + filename);
    }

    private static List<String> loadFile(String filename) throws IOException {
        Path path = Paths.get(filename);
        if (!Files.exists(path)) throw new IOException("File not found.");
        return Files.readAllLines(path);
    }

    private static void saveList() throws IOException {
        if (currentFilename == null) {
            System.out.print("Enter filename to save as: ");
            currentFilename = scanner.nextLine().trim() + ".txt";
        }
        saveFile(currentFilename, list);
        needsToBeSaved = false;
        System.out.println("Saved: " + currentFilename);
    }

    private static void saveFile(String filename, List<String> data) throws IOException {
        Files.write(Paths.get(filename), data);
    }

    private static boolean quitProgram() throws IOException {
        if (needsToBeSaved) {
            System.out.print("Unsaved changes. Save before quitting? (Y/N): ");
            String answer = scanner.nextLine().trim().toUpperCase();
            if (answer.equals("Y")) saveList();
        }
        return false;
    }
}
