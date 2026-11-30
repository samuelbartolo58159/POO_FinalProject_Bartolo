package domain;

import java.io.Serializable;

/**
 * Represents internal box-office staff or administrators operating the system.
 */
public class Staff implements Serializable {
    private static final long serialVersionUID = 1L;
    private String staffId;
    private String name;
    private String role;
    private String password;

    public Staff(String staffId, String name, String role, String password) {
        this.staffId = staffId;
        this.name = name;
        this.role = role;
        this.password = password;
    }

    public String getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getRole() { return role; }

    /**
     * Authenticates staff credentials.
     */
    public boolean authenticate(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s)", staffId, name, role);
    }
}
