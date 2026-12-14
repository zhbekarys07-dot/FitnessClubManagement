public class Client implements Reportable {
    
    private Membership membership; // New field to hold the client's membership
    private int id;
    private String name;
    private String phone;
    private boolean insideGym; // New field to track if the client is inside the gym

    public Client(int id, String name, String phone) {
        this.membership = null; // Initialize membership to null
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.insideGym = false; // Default value for insideGym
    }

    // Getters and setters
    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isInsideGym() {
        return insideGym;
    }

    public void setInsideGym(boolean insideGym) {
        this.insideGym = insideGym;
    }

    @Override
    public void showInfo() {
        System.out.println("Client ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Inside Gym: " + (insideGym ? "Yes" : "No"));
    
        if (membership == null) {
            System.out.println("Membership: No active membership");
        } else {
            membership.showInfo();
        }
    }
}
