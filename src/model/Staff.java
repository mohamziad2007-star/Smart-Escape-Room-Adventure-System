package model;
import enums.Role;


public class Staff extends User {
    private String assignedRoomId;

    public Staff(String id, String username, String password,
                 String fullName, String email, String phone) {
        this(id, username, password, fullName, email, phone, null);
    }

    public Staff(String id, String username, String password,
                 String fullName, String email, String phone, String assignedRoomId) {
        super(id, username, password, fullName, email, phone);
        this.assignedRoomId = assignedRoomId;
    }


    public boolean checkPassword(String attempt) {
        return super.checkPassword(attempt);
    }

    @Override
    public Role getRole() {

        return Role.STAFF;
    }

    public String getAssignedRoomId() {
        return assignedRoomId;
    }

    public void setAssignedRoomId(String assignedRoomId) {
        this.assignedRoomId = assignedRoomId;
    }
}