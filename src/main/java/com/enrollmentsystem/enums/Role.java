package com.enrollmentsystem.enums;

public enum Role {
    ENROLLMENT_STAFF("Enrollment Staff", "Enrollment Staff"),
    ADMIN("Admin", "Administrator");

    // value is what the database stores; label is what the screens show
    private String value;
    private String label;

    Role(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() { return value; }

    public String getLabel() { return label; }

    public static Role fromString(String text) {
        for (Role role : Role.values()) {
            if (role.value.equalsIgnoreCase(text)) {
                return role;
            }
        }
        return ENROLLMENT_STAFF;
    }
}
