import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Visit implements Reportable {

    private Client client;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;

    public Visit(Client client) {
        this.client = client;
        this.entryTime = LocalDateTime.now();
        this.exitTime = null;
    }

public Visit(Client client, LocalDateTime entryTime,
             LocalDateTime exitTime) {

    if (client == null || entryTime == null) {
        throw new IllegalArgumentException(
            "Invalid visit data"
        );
    }

    if (exitTime != null && exitTime.isBefore(entryTime)) {
        throw new IllegalArgumentException(
            "Exit time cannot be before entry time"
        );
    }

    this.client = client;
    this.entryTime = entryTime;
    this.exitTime = exitTime;
}

    public Client getClient() {
        return client;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public boolean isCompleted() {
        return exitTime != null;
    }

    public boolean checkOut() {

        if(isCompleted()) {
            return false;
        }
        exitTime = LocalDateTime.now();

        return true;
    }

    public long getDurationMinutes() {
        if (!isCompleted()) {
            return Duration.between(
                entryTime, LocalDateTime.now()).toMinutes();
        }
        return Duration.between(
            entryTime, exitTime).toMinutes();
    }

    @Override
    public void showInfo() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        System.out.println("Client ID: " + client.getId());
        System.out.println("Client: " + client.getName());

        System.out.println("Entry: " + entryTime.format(formatter));

        if (isCompleted()) {
            System.out.println("Exit:" + exitTime.format(formatter));
            System.out.println("Status: Completed");
        } else {
            System.out.println("Exit: Not yet");
            System.out.println("Status: In GYM");
        }

        System.out.println("Duration: " + getDurationMinutes() + " minutes");
        System.out.println("--------------------------------------------------");
    }
}
