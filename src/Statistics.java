import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Statistics {
    
    private final FitnessClub club;

    public Statistics(FitnessClub club) {
        this.club = club;
    }

    //Total registered clients

    public int getTotalClients() {
        return club.getClients().size();
    }

    //Active memberships
    
public int getActiveMemberships() {

    return (int) club.getClients()
        .stream()
        .filter(client -> client.getMembership() != null)
        .filter(client -> client.getMembership().isActive())
        .count();
}

    //Clients without active memberships

    public int getInactiveClients() {
        return getTotalClients() - getActiveMemberships();
    }

    //Total visits

    public int getTotalVisits() {
        return club.getVisits().size();
    }

    //Today's visits
    
public int getTodayVisits() {

    LocalDate today = LocalDate.now();

    return (int) club.getVisits()
        .stream()
        .filter(visit ->
            visit.getEntryTime().toLocalDate().equals(today)
        )
        .count();
}

    //Average training duration

    
public double getAverageVisitDuration() {

    return club.getVisits()
        .stream()
        .filter(Visit::isCompleted)
        .mapToLong(Visit::getDurationMinutes)
        .average()
        .orElse(0.0);
}


    //Count clients by tariff

    
public HashMap<String, Integer> getTariffStatistics() {

    HashMap<String, Integer> tariffCounts =
        club.getClients()
            .stream()
            .filter(client -> client.getMembership() != null)
            .collect(
                Collectors.groupingBy(
                    client -> client.getMembership()
                                    .getTariff()
                                    .getName(),

                    HashMap::new,

                    Collectors.summingInt(client -> 1)
                )
            );

    for (Tariff tariff : club.getTariffs()) {
        tariffCounts.putIfAbsent(tariff.getName(), 0);
    }

    return tariffCounts;
}


    //Most popular tariff

    public String getMostPopularTariff() {

        HashMap<String, Integer> tariffCounts = getTariffStatistics();

        String popularTariff = "None";
        int maxCount = 0;
        
        for (Tariff tariff : club.getTariffs()) {

            String name = tariff.getName();
            int count = tariffCounts.getOrDefault(name, 0);

            if (count > maxCount) {

                maxCount = count;
                popularTariff = name;
            }
        }

        return popularTariff;
    }

    // 9. Show tariff statistics

    public void showTariffStatistics() {

        HashMap<String, Integer> tariffCounts =
            getTariffStatistics();

        System.out.println("\n=== TARIFF STATISTICS ===");

        for (Map.Entry<String, Integer> entry
                : tariffCounts.entrySet()) {

            System.out.println(
                entry.getKey() + ": "
                + entry.getValue() + " clients"
            );
        }

        System.out.println(
            "Most popular tariff: " + getMostPopularTariff()
        );
    }

    //Show full statistics

    public void showStatistics() {

        System.out.println("\n===============================");
        System.out.println("       CLUB STATISTICS");
        System.out.println("==============================");

        System.out.println("Club: " + club.getName());

        System.out.println("Total clients: " + getTotalClients());

        System.out.println("Active memberships: " + getActiveMemberships());

        System.out.println("Inactive clients: " + getInactiveClients());

        System.out.println("Total visits: " + getTotalVisits());

        System.out.println("Today's visits: " + getTodayVisits());

        System.out.printf("Average visit duration: %.1f min%n", getAverageVisitDuration());

        System.out.println("Total revenue: " + club.getTotalRevenue() + "KZT");

        System.out.println("\n=== GYM STATUS ===");

        club.showOccupancy();

        showTariffStatistics();

        System.out.println("===============================");
    }
}
