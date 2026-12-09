package model;
import enums.Role;

public class Admin extends User{
    private boolean superAdmin;

    public Admin(String id, String username, String password,
                 String fullName, String email, String phone) {
        this(id, username, password, fullName, email, phone, false);
    }

    public Admin(String id, String username, String password,
                 String fullName, String email, String phone, boolean superAdmin) {
        super(id, username, password, fullName, email, phone);
        this.superAdmin = superAdmin;
    }

    public boolean isSuperAdmin() {
        return superAdmin;
    }

    public void setSuperAdmin(boolean superAdmin) {
        this.superAdmin = superAdmin;
    }

    @Override
    public Role getRole() {

        return Role.ADMIN;

    }

}