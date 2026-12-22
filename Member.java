package library;

public final class Member {
    private final int id;
    private final String name;
    private final String email;

    public Member(int id, String name, String email) {
        if (id < 1) {
            throw new IllegalArgumentException("Member ID must be positive.");
        }
        this.id = id;
        this.name = requireText(name, "Name");
        this.email = requireText(email, "Email");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
