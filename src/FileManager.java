import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    // 1. Save all club data

    public static void save(FitnessClub club, Path file)
            throws IOException {

        List<String> lines = new ArrayList<>();

        lines.add(String.join("\t",
            "CLUB",
            "1",
            club.getName(),
            String.valueOf(club.getMaxCapacity()),
            String.valueOf(club.getTotalRevenue())
        ));

        // Save clients and memberships

        for (Client client : club.getClients()) {

            lines.add(String.join("\t",
                "CLIENT",
                String.valueOf(client.getId()),
                client.getName(),
                client.getPhone()
            ));

            Membership membership = client.getMembership();

            if (membership != null) {

                lines.add(String.join("\t",
                    "MEMBERSHIP",
                    String.valueOf(client.getId()),
                    membership.getTariff().getName(),
                    membership.getStartDate().toString(),
                    membership.getEndDate().toString(),
                    String.valueOf(membership.getRemainingVisits())
                ));
            }
        }

        // Save visit history

        for (Visit visit : club.getVisits()) {

            String exitTime = "";

            if (visit.getExitTime() != null) {
                exitTime = visit.getExitTime().toString();
            }

            lines.add(String.join("\t",
                "VISIT",
                String.valueOf(visit.getClient().getId()),
                visit.getEntryTime().toString(),
                exitTime
            ));
        }

        // Create directory and temporary file

        Path target = file.toAbsolutePath();
        Path directory = target.getParent();

        Files.createDirectories(directory);

        Path temp = Files.createTempFile(
            directory, "club-", ".tmp"
        );

        try {

            Files.write(
                temp, lines, StandardCharsets.UTF_8
            );

            try {

                Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {

            Files.deleteIfExists(temp);
        }
    }

    // 2. Load all club data

    public static FitnessClub load(Path file)
            throws IOException {

        if (Files.notExists(file)) {
            return new FitnessClub("Iron Fitness", 50);
        }

        List<String> lines = Files.readAllLines(
            file, StandardCharsets.UTF_8
        );

        int lineNumber = 1;

        try {

            require(!lines.isEmpty(), "File is empty");

            String[] header = lines.get(0).split("\t", -1);

            require(
                header.length == 5
                    && header[0].equals("CLUB")
                    && header[1].equals("1"),
                "Invalid file header"
            );

            String clubName = header[2];
            int capacity = Integer.parseInt(header[3]);
            int revenue = Integer.parseInt(header[4]);

            require(
                !clubName.trim().isEmpty(),
                "Invalid club name"
            );

            FitnessClub club = new FitnessClub(
                clubName, capacity
            );

            club.restoreRevenue(revenue);

            // Read all records

            for (int i = 1; i < lines.size(); i++) {

                lineNumber = i + 1;

                String line = lines.get(i);

                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split("\t", -1);

                switch (parts[0]) {

                    case "CLIENT": {

                        require(
                            parts.length == 4,
                            "Invalid client record"
                        );

                        int id = Integer.parseInt(parts[1]);

                        Client client = new Client(
                            id, parts[2], parts[3]
                        );

                        club.restoreClient(client);

                        break;
                    }

                    case "MEMBERSHIP": {

                        require(
                            parts.length == 6,
                            "Invalid membership record"
                        );

                        int id = Integer.parseInt(parts[1]);

                        Client client = findClient(club, id);

                        require(
                            client.getMembership() == null,
                            "Duplicate membership"
                        );

                        Tariff tariff = findTariff(
                            club, parts[2]
                        );

                        LocalDate startDate =
                            LocalDate.parse(parts[3]);

                        LocalDate endDate =
                            LocalDate.parse(parts[4]);

                        int remainingVisits =
                            Integer.parseInt(parts[5]);

                        Membership membership = new Membership(
                            tariff,
                            startDate,
                            endDate,
                            remainingVisits
                        );

                        client.setMembership(membership);

                        break;
                    }

                    case "VISIT": {

                        require(
                            parts.length == 4,
                            "Invalid visit record"
                        );

                        int id = Integer.parseInt(parts[1]);

                        Client client = findClient(club, id);

                        LocalDateTime entryTime =
                            LocalDateTime.parse(parts[2]);

                        LocalDateTime exitTime = null;

                        if (!parts[3].isEmpty()) {

                            exitTime = LocalDateTime.parse(
                                parts[3]
                            );
                        }

                        Visit visit = new Visit(
                            client, entryTime, exitTime
                        );

                        club.restoreVisit(visit);

                        break;
                    }

                    default:

                        throw new IllegalArgumentException(
                            "Unknown record type: " + parts[0]
                        );
                }
            }

            return club;

        } catch (IllegalArgumentException
                 | DateTimeException
                 | ValidationException e) {

            throw new IOException(
                "Invalid data at line "
                + lineNumber + ": " + e.getMessage(),
                e
            );
        }
    }

    // 3. Find tariff by name

    private static Tariff findTariff(
            FitnessClub club, String name) {

        for (Tariff tariff : club.getTariffs()) {

            if (tariff.getName().equals(name)) {
                return tariff;
            }
        }

        throw new IllegalArgumentException(
            "Tariff not found: " + name
        );
    }

    // 4. Find client by ID

    private static Client findClient(
            FitnessClub club, int id) {

        Client client = club.findClientById(id);

        require(client != null, "Client not found: " + id);

        return client;
    }

    // 5. Validate file data

    private static void require(
            boolean condition, String message) {

        if (!condition) {

            throw new IllegalArgumentException(message);
        }
    }
}
