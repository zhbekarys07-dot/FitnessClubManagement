import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProjectTest {

    private static int passed = 0;

    private static void check(
            boolean condition, String testName) {

        if (!condition) {
            throw new AssertionError(
                "FAILED: " + testName
            );
        }

        passed++;

        System.out.println("PASS: " + testName);
    }

    public static void main(String[] args) throws Exception {

        FitnessClub club = new FitnessClub(
            "Test Fitness", 2
        );

        // 1. Registration

        Client dias = club.registerClient(
            "Dias", "87001111111"
        );

        Client arman = club.registerClient(
            "Arman", "87002222222"
        );

        Client aruzhan = club.registerClient(
            "Aruzhan", "87003333333"
        );

        check(
            club.getClients().size() == 3,
            "Client registration"
        );

        check(
            dias.getId() == 1001 && arman.getId() == 1002,
            "Automatic client ID"
        );

        // 2. Custom exception

        boolean exceptionCaught = false;

        try {

            club.registerClient("Invalid", "123");

        } catch (ValidationException e) {

            exceptionCaught = true;
        }

        check(
            exceptionCaught,
            "Invalid phone validation"
        );

        check(
            club.getClients().size() == 3,
            "Invalid client was not registered"
        );

        // 3. Comparator

        check(
            club.getClientsSortedByName()
                .get(0).getName().equals("Arman"),
            "Sort by name"
        );

        check(
            club.getClientsSortedByNewest()
                .get(0).getId() == aruzhan.getId(),
            "Sort by newest"
        );

        // 4. Check-in without membership

        check(
            !club.checkIn(dias.getId()),
            "Reject client without membership"
        );

        // 5. Sell memberships

        check(
            club.sellMembership(dias.getId(), 1),
            "Basic membership purchase"
        );

        check(
            club.sellMembership(arman.getId(), 2),
            "Standard membership purchase"
        );

        check(
            club.sellMembership(aruzhan.getId(), 4),
            "Unlimited membership purchase"
        );

        check(
            club.getTotalRevenue() == 58000,
            "Total revenue"
        );

        check(
            !club.sellMembership(dias.getId(), 1),
            "Reject duplicate membership purchase"
        );

        // 6. Check-in

        check(
            club.checkIn(dias.getId()),
            "Successful check-in"
        );

        check(
            dias.getMembership().getRemainingVisits() == 7,
            "Visit limit decreases"
        );

        check(
            !club.checkIn(dias.getId()),
            "Reject duplicate check-in"
        );

        check(
            dias.getMembership().getRemainingVisits() == 7,
            "Rejected check-in does not decrease limit"
        );

        check(
            club.checkIn(arman.getId()),
            "Second client check-in"
        );

        // 7. Gym capacity

        check(
            club.getCurrentOccupancy() == 2,
            "Gym occupancy"
        );

        check(
            !club.checkIn(aruzhan.getId()),
            "Reject check-in when gym is full"
        );

        // 8. Check-out

        check(
            club.checkOut(dias.getId()),
            "Successful check-out"
        );

        check(
            club.getCurrentOccupancy() == 1,
            "Occupancy decreases"
        );

        check(
            !club.checkOut(dias.getId()),
            "Reject duplicate check-out"
        );

        check(
            club.checkIn(aruzhan.getId()),
            "Unlimited client check-in"
        );

        // 9. Exhausted membership

        Tariff basic = club.getTariffs().get(0);

        Membership limited = new Membership(basic);

        for (int i = 0; i < 8; i++) {
            limited.useVisit();
        }

        check(
            limited.getRemainingVisits() == 0
                && !limited.useVisit(),
            "Exhausted membership"
        );

        // 10. Expired membership

        LocalDate oldStart =
            LocalDate.now().minusDays(31);

        Membership expired = new Membership(
            basic,
            oldStart,
            oldStart.plusDays(30),
            8
        );

        check(
            expired.isExpired() && !expired.useVisit(),
            "Expired membership"
        );

        // 11. Stream API

        Statistics statistics = new Statistics(club);

        check(
            statistics.getActiveMemberships() == 3,
            "Stream filtering"
        );

        check(
            statistics.getTariffStatistics().get("Basic") == 1,
            "Stream grouping"
        );

        check(
            statistics.getTotalVisits() == 3,
            "Total visit history"
        );

        // Test average duration using known times

        FitnessClub durationClub =
            new FitnessClub("Duration Test", 2);

        Client testClient = durationClub.registerClient(
            "Test Client", "87004444444"
        );

        LocalDateTime entry = LocalDateTime.of(
            2026, 1, 1, 10, 0
        );

        durationClub.restoreVisit(
            new Visit(
                testClient, entry, entry.plusMinutes(60)
            )
        );

        durationClub.restoreVisit(
            new Visit(
                testClient, entry.plusDays(1),
                entry.plusDays(1).plusMinutes(120)
            )
        );

        Statistics durationStats =
            new Statistics(durationClub);

        check(
            durationStats.getAverageVisitDuration() == 90.0,
            "Stream average duration"
        );

        // 12. Save and reload data

        Path directory =
            Files.createTempDirectory("fitness-test-");

        Path file = directory.resolve("club.txt");

        try {

            FileManager.save(club, file);

            check(
                Files.exists(file),
                "File created successfully"
            );

            FitnessClub loadedClub = FileManager.load(file);

            check(
                loadedClub.getClients().size() == 3,
                "Clients loaded from file"
            );

            check(
                loadedClub.getTotalRevenue() == 58000,
                "Revenue loaded from file"
            );

            check(
                loadedClub.getVisits().size() == 3,
                "Visit history loaded from file"
            );

            check(
                loadedClub.getCurrentOccupancy() == 2,
                "Gym occupancy restored"
            );

            Client loadedDias =
                loadedClub.findClientById(dias.getId());

            check(
                loadedDias != null
                    && loadedDias.getMembership()
                        .getRemainingVisits() == 7,
                "Remaining visits restored"
            );

            check(
                loadedDias.getMembership().getStartDate()
                    .equals(dias.getMembership().getStartDate())
                &&
                loadedDias.getMembership().getEndDate()
                    .equals(dias.getMembership().getEndDate()),
                "Membership dates restored"
            );

            Client newClient = loadedClub.registerClient(
                "Miras", "87005555555"
            );

            check(
                newClient.getId() == 1004,
                "Client ID after restart"
            );

            check(
                loadedClub.checkOut(arman.getId()),
                "Check-out after restart"
            );

            // 13. Corrupted file validation

            Files.writeString(file, "INVALID FILE");

            boolean loadFailed = false;

            try {

                FileManager.load(file);

            } catch (IOException e) {

                loadFailed = true;
            }

            check(
                loadFailed,
                "Corrupted file rejected"
            );

        } finally {

            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }

        System.out.println("\n==============================");
        System.out.println("ALL TESTS PASSED: " + passed);
        System.out.println("==============================");
    }
}
