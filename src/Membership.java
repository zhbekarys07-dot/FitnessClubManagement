import java.time.LocalDate;

public class Membership implements Reportable {
    private Tariff tariff;
    private int remainingVisits;
    private LocalDate startDate;
    private LocalDate endDate;

    public Membership(Tariff tariff) {
        this.tariff = tariff;
        this.remainingVisits = tariff.getVisitlimit();
        this.startDate = LocalDate.now();
        this.endDate = startDate.plusDays(tariff.getDurationDays());
    }


public Membership(Tariff tariff, LocalDate startDate,
                  LocalDate endDate, int remainingVisits) {

    if (tariff == null || startDate == null || endDate == null) {
        throw new IllegalArgumentException(
            "Invalid membership data"
        );
    }

    if (!endDate.equals(
            startDate.plusDays(tariff.getDurationDays()))) {

        throw new IllegalArgumentException(
            "Invalid membership dates"
        );
    }

    if (remainingVisits < 0
            || remainingVisits > tariff.getVisitlimit()) {

        throw new IllegalArgumentException(
            "Invalid remaining visits"
        );
    }

    this.tariff = tariff;
    this.startDate = startDate;
    this.endDate = endDate;
    this.remainingVisits = remainingVisits;
}


    public Tariff getTariff() {
        return tariff;
    }

    public int getRemainingVisits() {
        return remainingVisits;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isExpired() {
        return !LocalDate.now().isBefore(endDate);
    }

    public boolean isActive() {
        if (isExpired()) {
            return false;
        }

        if (tariff.isUnlimited()) {
            return true;
        }
        return remainingVisits > 0;
    }   

    public boolean useVisit() {
        if (!isActive()) {
            return false;
        }
        if (!tariff.isUnlimited()) {
            remainingVisits--;
        }
        return true;
    }

    @Override
    public void showInfo() {
        System.out.println("Tariff:" + tariff.getName());
        System.out.println("Start Date: " + startDate);
        System.out.println("End Date: " + endDate);
    
        if (tariff.isUnlimited()) {
            System.out.println("Remaining Visits: Unlimited");
        } else {
            System.out.println("Remaining Visits: " + remainingVisits);
        }

        if (isActive()) {
            System.out.println("Membership Status: Active");
        } else {
            System.out.println("Membership Status: Inactive");
        }

        System.out.println("---------------------------");
    }

}
