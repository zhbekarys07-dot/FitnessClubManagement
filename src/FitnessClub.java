import java.util.ArrayList;
import java.util.Comparator;
public class FitnessClub {
    
    private String name;
    private int maxCapacity;
    private int totalRevenue;
    private int nextClientId;

    private ArrayList<Client> clients;
    private ArrayList<Tariff> tariffs;
    private ArrayList<Visit> visits;

    public FitnessClub(String name, int maxCapacity) {
        if (maxCapacity <= 0) {
    throw new IllegalArgumentException(
        "Gym capacity must be positive"
    );
}
        this.name = name;
        this.maxCapacity = maxCapacity;
        this.totalRevenue = 0;
        this.nextClientId = 1001;

        this.clients = new ArrayList<>();
        this.tariffs = new ArrayList<>();
        this.visits = new ArrayList<>();

        initializeTariffs();

    }

    // Initialize tariffs

    private void initializeTariffs() {

        tariffs.add(new Tariff("Basic", 8000, 8, 30, false));

        tariffs.add(new Tariff("Standard", 15000, 15, 30, false));

        tariffs.add(new Tariff("Premium", 25000, 30, 60, false));

        tariffs.add(new Tariff("Unlimited", 35000, 0, 30, true));
    }

    //Register a new client

    
public Client registerClient(String name, String phone)
        throws ValidationException {

    validateClientData(name, phone);

    Client client = new Client(
        nextClientId, name.trim(), phone
    );

    clients.add(client);

    nextClientId++;

    System.out.println("Client registered successfully!");
    System.out.println("Client ID: " + client.getId());

    return client;
}


    //Find a client by ID

    public Client findClientById(int id) {
        for (Client client : clients) {
            if (client.getId() == id) {
                return client;
            }
        }
        return null;
    }

    //Sorting clients

public ArrayList<Client> getClientsSortedByName() {

    ArrayList<Client> sortedClients = new ArrayList<>(clients);

    sortedClients.sort(
        Comparator.comparing(
            Client::getName,
            String.CASE_INSENSITIVE_ORDER
        ).thenComparingInt(Client::getId)
    );

    return sortedClients;
}

public ArrayList<Client> getClientsSortedByNewest() {

    ArrayList<Client> sortedClients = new ArrayList<>(clients);

    sortedClients.sort(
        Comparator.comparingInt(Client::getId).reversed()
    );

    return sortedClients;
}

public void showClientsSortedByName() {
    showItems(getClientsSortedByName());
}

public void showClientsSortedByNewest() {
    showItems(getClientsSortedByNewest());
}

    //Show all clients

    public void showClients() {
    showItems(clients);
}

    //Show available tariffs

    public void showTariffs() {

        for (int i = 0; i < tariffs.size(); i++) {
            System.out.println("Tariff number: " + (i + 1));

            tariffs.get(i).showInfo();
        }
    }

    //Sell membership

    public boolean sellMembership(int clientId, int tariffNumber) {

        Client client = findClientById(clientId);

        if (client == null) {
            System.out.println("Client not found!");
            return false;
        }

        if (tariffNumber < 1 || tariffNumber > tariffs.size()) {
            System.out.println("Invalid tariff number!");
            return false;
        }

        if (client.isInsideGym()) {
            System.out.println("Client is currently inside the gym.");
            return false;
        }

        Tariff tariff = tariffs.get(tariffNumber - 1);

        Membership membership = new Membership(tariff);

        client.setMembership(membership);

        totalRevenue += tariff.getPrice();

        System.out.println("Membership purchased succesfly!");
        System.out.println("Tariff: " + tariff.getName());
        System.out.println("Payment: " + tariff.getPrice() + " tenge");

        return true;
    }

    //Count people inside the gym

    public int getCurrentOccupancy() {

        int count = 0;

        for (Client client : clients) {

            if (client.isInsideGym()) {
                count++;
            }
        }
        return count;
    }

    public int getAvailableSpots() {
        return maxCapacity - getCurrentOccupancy();
    }

    public double getOccupancyPercentage() {

        return (double) getCurrentOccupancy() / maxCapacity * 100;
    }

    //Check-in

    public boolean checkIn(int clientId) {

        Client client = findClientById(clientId);

        if (client == null) {
            System.out.println("Client not found!");
            return false;
        }

        if (client.isInsideGym()) {
            System.out.println("Client is already inside the gym.");
            return false;
        }

        Membership membership = client.getMembership();

        if (membership == null) {
            System.out.println("No membership!");
            return false;
        }

        if (membership.isExpired()) {
            System.out.println("Membership expired!");
            return false;
        }

        if (!membership.isActive()) {
            System.out.println("No remaining visits!");
            return false;
        }

        if (getCurrentOccupancy() >= maxCapacity) {
            System.out.println("Gym is full!");
            return false;
        }

        if (!membership.useVisit()) {
            System.out.println("Access denied!");
            return false;
        }

        client.setInsideGym(true);

        Visit visit = new Visit(client);

        visits.add(visit);

        System.out.println("Access granted!");
        System.out.println("Welcome, " + client.getName() + "!");

        return true;
    }

    //Check-out

    public boolean checkOut(int clientId) {

        Client client = findClientById(clientId);

        if (client == null) {
            System.out.println("Client not found!");
            return false;
        }

        if (!client.isInsideGym()) {
            System.out.println("Client is not inside the gym.");
            return false;
        }

        for (Visit visit : visits) {

            if (visit.getClient().getId() == clientId && !visit.isCompleted()) {
                if (visit.checkOut()) {

                    client.setInsideGym(false);

                    System.out.println("Check-out successful!");
                    System.out.println("Goodbye, " + client.getName() + "!");

                    return true;
                }
            }
        }

        System.out.println("Active visit not found!");

        return false;
    }

    //Show gym occupancy

    public void showOccupancy() {

        System.out.println("=== " + name + " ===");
        
        System.out.println("People inside: " + getCurrentOccupancy() + "/" + maxCapacity);

        System.out.println("Available spots: " + getAvailableSpots());

        System.out.printf("Occupancy: %.1f%%\n", getOccupancyPercentage());
    }

    //Show visit history

    public void showVisitHistory() {
    showItems(visits);
}

    //Getters for statistics

    public String getName() {
        return name;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getTotalRevenue() {
        return totalRevenue;
    }

    public ArrayList<Client> getClients() {
        return new ArrayList<>(clients);
    }

    public ArrayList<Tariff> getTariffs() {
        return new ArrayList<>(tariffs);
    }

    public ArrayList<Visit> getVisits() {
        return new ArrayList<>(visits);
    }


private static <T extends Reportable> void showItems(ArrayList<T> items) {

    if (items.isEmpty()) {
        System.out.println("No data found.");
        return;
    }

    for (T item : items) {
        item.showInfo();
        System.out.println("--------------------");
    }
}

//Validation Exception


private void validateClientData(String name, String phone)
        throws ValidationException {

    if (name == null || name.trim().isEmpty()) {
        throw new ValidationException(
            "Client name cannot be empty!"
        );
    }

    if (name.contains("\t") || name.contains("\n")
            || name.contains("\r")) {

        throw new ValidationException(
            "Invalid characters in client name!"
        );
    }

    if (phone == null || !phone.matches("(\\+7|8)\\d{10}")) {

        throw new ValidationException(
            "Invalid phone number!"
        );
    }
}

//

void restoreClient(Client client)
        throws ValidationException {

    validateClientData(
        client.getName(), client.getPhone()
    );

    if (client.getId() < 1001
            || client.getId() == Integer.MAX_VALUE
            || findClientById(client.getId()) != null) {

        throw new IllegalArgumentException(
            "Invalid or duplicate client ID"
        );
    }

    clients.add(client);

    nextClientId = Math.max(
        nextClientId, client.getId() + 1
    );
}

void restoreVisit(Visit visit) {

    Client client = visit.getClient();

    if (findClientById(client.getId()) != client) {
        throw new IllegalArgumentException(
            "Visit client not found"
        );
    }

    if (!visit.isCompleted()) {

        if (client.isInsideGym()
                || client.getMembership() == null
                || getCurrentOccupancy() >= maxCapacity) {

            throw new IllegalArgumentException(
                "Invalid active visit"
            );
        }

        client.setInsideGym(true);
    }

    visits.add(visit);
}

void restoreRevenue(int revenue) {

    if (revenue < 0) {
        throw new IllegalArgumentException(
            "Invalid revenue"
        );
    }

    this.totalRevenue = revenue;
}

}