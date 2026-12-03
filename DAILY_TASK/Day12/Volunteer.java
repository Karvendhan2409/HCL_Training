package Day12;

public final class Volunteer {
    private final String name;
    private final String email;
    private final String phone;

    public Volunteer(String name, String email, String phone) {
        this.name = Validation.requireText(name, "Volunteer name");
        this.email = Validation.requireEmail(email);
        this.phone = Validation.requireText(phone, "Volunteer phone");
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
