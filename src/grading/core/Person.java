package grading.core;
public abstract class Person {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;

    protected Person(String id, String name, String email, String phone) {
        this.id = normalizeId(required(id, "ID"));
        setName(name); setEmail(email); setPhone(phone);
        // Default for legacy accounts; sample and newly created accounts set their own.
        setPassword(this.id + "123");
    }
    public String getId()    { return id; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name)   { this.name = required(name, "Name"); }
    public void setEmail(String email) { this.email = validEmail(email); }
    public void setPhone(String phone) { this.phone = validPhone(phone); }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty())
            throw new IllegalArgumentException("Password is required.");
        byte[] salt = new byte[16];
        new java.security.SecureRandom().nextBytes(salt);
        passwordHash = java.util.Base64.getEncoder().encodeToString(salt) + ":"
                + java.util.Base64.getEncoder().encodeToString(hashPassword(password, salt));
    }

    public boolean checkPassword(String password) {
        if (password == null) return false;
        String[] parts = passwordHash.split(":");
        byte[] salt = java.util.Base64.getDecoder().decode(parts[0]);
        byte[] expected = java.util.Base64.getDecoder().decode(parts[1]);
        return java.security.MessageDigest.isEqual(expected, hashPassword(password, salt));
    }

    // Only the encoded hash, never the original password, is saved to CSV.
    String getPasswordHash() { return passwordHash; }

    void restorePasswordHash(String savedHash) {
        String[] parts = savedHash.split(":", -1);
        if (parts.length != 2 || java.util.Base64.getDecoder().decode(parts[0]).length != 16
                || java.util.Base64.getDecoder().decode(parts[1]).length != 32)
            throw new IllegalArgumentException("Invalid saved password hash.");
        passwordHash = savedHash;
    }

    private static byte[] hashPassword(String password, byte[] salt) {
        javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(
                password.toCharArray(), salt, 210000, 256);
        try {
            return javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException("Could not hash password.", e);
        } finally {
            spec.clearPassword();
        }
    }

    static String normalizeId(String value) {
        return value == null ? null : value.trim().toUpperCase(java.util.Locale.ROOT);
    }

    static String required(String value, String label) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }

    static String validEmail(String value) {
        String email = required(value, "Email");
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Invalid email address.");
        return email;
    }

    static String validPhone(String value) {
        String phone = required(value, "Phone");
        if (!phone.matches("\\+?[0-9 ()-]+") || phone.replaceAll("[^0-9]", "").length() < 7
                || phone.replaceAll("[^0-9]", "").length() > 15)
            throw new IllegalArgumentException("Invalid phone number (7 to 15 digits required).");
        return phone;
    }

    public abstract Role getRole();
    @Override
    public String toString() {
        return "[" + getRole() + "] ID: " + id + " | Name: " + name
             + " | Email: " + email + " | Phone: " + phone;
    }
}
