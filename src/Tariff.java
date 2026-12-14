public class Tariff implements Reportable {
    
    private String name;
    private int price;
    private int visitlimit;
    private int durationDays;
    private boolean unlimited;

    public Tariff(String name, int price, int visitlimit, int durationDays, boolean unlimited) {
        this.name = name;
        this.price = price;
        this.visitlimit = visitlimit;
        this.durationDays = durationDays;
        this.unlimited = unlimited;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getVisitlimit() {
        return visitlimit;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public boolean isUnlimited() {
        return unlimited;
    }

    @Override
    public void showInfo() {
        System.out.println("Tariff Name: " + name);
        System.out.println("Price: " + price + " KZT");
        System.out.println("Duration (Days): " + durationDays + " days");
        if (unlimited) {
            System.out.println("Visit Limit: Unlimited");
        } else {
            System.out.println("Visit Limit: " + visitlimit + " visits");
        }
        System.out.println("------------------------------");
    }
}
