package Day12;

public final class Donor {
    private final String name;
    private final String email;
    private final String phone;

    public Donor(String name, String email, String phone) {
        this.name = Validation.requireText(name, "Donor name");
        this.email = Validation.requireEmail(email);
        this.phone = Validation.requireText(phone, "Donor phone");
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
