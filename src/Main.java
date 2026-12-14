
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner =
        new Scanner(System.in);

    private static final Path DATA_FILE =
        Path.of("data", "club.txt");

    private static FitnessClub club;
    private static Statistics statistics;

    // 1. Main menu

    public static void main(String[] args) {

        // Load saved data when starting

        try {

            club = FileManager.load(DATA_FILE);

            statistics = new Statistics(club);

            System.out.println("Club data initialized!");
            System.out.println(
                "Loaded clients: " + club.getClients().size()
            );

        } catch (IOException e) {

            System.out.println(
                "Failed to load data: " + e.getMessage()
            );

            System.out.println(
                "Program stopped to protect saved data."
            );

            scanner.close();

            return;
        }

        while (true) {

            System.out.println("\n==============================");
            System.out.println("      IRON FITNESS CLUB");
            System.out.println("==============================");
            System.out.println("1. Admin menu");
            System.out.println("2. Client menu");
            System.out.println("0. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    adminMenu();
                    break;

                case 2:
                    clientLogin();
                    break;

                case 0:

                    if (!saveData()) {
                        break;
                    }

                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // 2. Admin menu

    private static void adminMenu() {

        while (true) {

            System.out.println("\n==============================");
            System.out.println("          ADMIN MENU");
            System.out.println("==============================");
            System.out.println("1. Register client");
            System.out.println("2. Show all clients");
            System.out.println("3. Find client by ID");
            System.out.println("4. Sell membership");
            System.out.println("5. Show tariffs");
            System.out.println("6. Gym occupancy");
            System.out.println("7. Visit history");
            System.out.println("8. Statistics");
            System.out.println("9. Sort clients by name");
            System.out.println("10. Sort clients by newest");
            System.out.println("11. Save data");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    registerClient();
                    break;

                case 2:
                    club.showClients();
                    break;

                case 3:
                    searchClient();
                    break;

                case 4:
                    sellMembership();
                    break;

                case 5:
                    club.showTariffs();
                    break;

                case 6:
                    club.showOccupancy();
                    break;

                case 7:
                    club.showVisitHistory();
                    break;

                case 8:
                    statistics.showStatistics();
                    break;

                case 9:
                    club.showClientsSortedByName();
                    break;

                case 10:
                    club.showClientsSortedByNewest();
                    break;

                case 11:
                    saveData();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // 3. Register client

    private static void registerClient() {

        System.out.println("\n=== REGISTER CLIENT ===");

        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter phone: ");
        String phone = scanner.nextLine().trim();

        try {

            club.registerClient(name, phone);

            saveData();

        } catch (ValidationException e) {

            System.out.println(
                "Registration failed: " + e.getMessage()
            );
        }
    }

    // 4. Search client

    private static void searchClient() {

        int id = readInt("Enter client ID: ");

        Client client = club.findClientById(id);

        if (client == null) {
            System.out.println("Client not found!");
            return;
        }

        client.showInfo();
    }

    // 5. Sell membership

    private static void sellMembership() {

        int id = readInt("Enter client ID: ");

        if (club.findClientById(id) == null) {

            System.out.println("Client not found!");
            return;
        }

        club.showTariffs();

        int tariffNumber = readInt(
            "Select tariff number: "
        );

        if (club.sellMembership(id, tariffNumber)) {

            saveData();
        }
    }

    // 6. Client login

    private static void clientLogin() {

        int id = readInt("Enter your client ID: ");

        Client client = club.findClientById(id);

        if (client == null) {

            System.out.println("Client not found!");
            return;
        }

        System.out.println(
            "Welcome, " + client.getName() + "!"
        );

        clientMenu(client);
    }

    // 7. Client menu

    private static void clientMenu(Client client) {

        while (true) {

            System.out.println("\n==============================");
            System.out.println("          CLIENT MENU");
            System.out.println("==============================");
            System.out.println("Client: " + client.getName());
            System.out.println("ID: " + client.getId());
            System.out.println("------------------------------");
            System.out.println("1. My profile");
            System.out.println("2. My membership");
            System.out.println("3. Show tariffs");
            System.out.println("4. Buy membership");
            System.out.println("5. Check-in");
            System.out.println("6. Check-out");
            System.out.println("7. Gym occupancy");
            System.out.println("8. My visit history");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    client.showInfo();
                    break;

                case 2:
                    showMembership(client);
                    break;

                case 3:
                    club.showTariffs();
                    break;

                case 4:
                    buyMembership(client);
                    break;

                case 5:

                    if (club.checkIn(client.getId())) {
                        saveData();
                    }

                    break;

                case 6:

                    if (club.checkOut(client.getId())) {
                        saveData();
                    }

                    break;

                case 7:
                    club.showOccupancy();
                    break;

                case 8:
                    showClientVisitHistory(client);
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // 8. Show membership

    private static void showMembership(Client client) {

        Membership membership = client.getMembership();

        if (membership == null) {

            System.out.println("You have no membership!");
            return;
        }

        membership.showInfo();
    }

    // 9. Buy membership

    private static void buyMembership(Client client) {

        club.showTariffs();

        int tariffNumber = readInt(
            "Select tariff number: "
        );

        if (club.sellMembership(
                client.getId(), tariffNumber)) {

            saveData();
        }
    }

    // 10. Personal visit history

    private static void showClientVisitHistory(Client client) {

        boolean found = false;

        System.out.println("\n=== MY VISIT HISTORY ===");

        for (Visit visit : club.getVisits()) {

            if (visit.getClient().getId()
                    == client.getId()) {

                visit.showInfo();

                found = true;
            }
        }

        if (!found) {

            System.out.println("You have no visits yet.");
        }
    }

    // 11. Safe integer input

    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                    "Invalid input! Enter an integer."
                );
            }
        }
    }

    // 12. Save data

    private static boolean saveData() {

        try {

            FileManager.save(club, DATA_FILE);

            System.out.println("Data saved successfully!");

            return true;

        } catch (IOException e) {

            System.out.println(
                "Failed to save data: " + e.getMessage()
            );

            return false;
        }
    }
}
