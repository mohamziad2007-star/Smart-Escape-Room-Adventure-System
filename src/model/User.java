package model;
import exceptions.InvalidUserDataException;
import enums.Role;

public abstract class User {
    private final String id;
    private final String username;

    private String fullName;
    private String password;
    private String email;
    private String phone;
    private Role role;

    protected User(String id, String username, String password, String fullName, String email, String phone){
        this.id = requireText(id,"id");
        this.username = requireText(username, "User Name");
        setPassword(password);
        setFullname(fullName);
        setEmail(email);
        setPhone(phone);
        this.role = getRole();
    }

    public abstract Role getRole();


    public boolean hasRole(){
        return getRole() != null && getRole() == role;
    }

    public boolean hasRole(Role targetRole){
        return targetRole != null && getRole() == targetRole;
    }

    public boolean checkPassword(String attempt){
        return password != null && password.equals(attempt);
    }
        public void changePassword(String currentPassword, String finalPassword){
            if(!checkPassword(currentPassword)){
                throw new InvalidUserDataException("Current password is incorrect !");
            }
            setPassword(finalPassword);
        }
    public boolean isFieldEmpty(String fieldData){
        return fieldData == null || fieldData.trim().isEmpty();
    }

        public void updateProfile(String fullName, String email, String phone){
            setFullname(fullName);
            setEmail(email);
            setPhone(phone);
        }

        public String getId(){
        return id;
        }
        public String getUsername(){
        return username;
        }
        public String getFullName(){
            return fullName;
        }

        public String getPassword(){
        return password;
        }

        public String getEmail(){
        return email;
        }

        public String getPhone(){
        return phone;
        }

        private void setPassword(String password){
            if(isFieldEmpty(password)){
                throw new InvalidUserDataException("Password is blank !");
            }
            this.password = password;
        }

        private void setFullname(String fullName){
            if(isFieldEmpty(fullName)){
                throw new InvalidUserDataException("Fullname field is empty !");
            }
            this.fullName = fullName.trim();
        }

        private void setEmail(String email){
            if(isFieldEmpty(email)){
              this.email = null;
              return;
            }
            //ana ba check el the shape {something@something.com}
            String trimmed = email.trim();
            if(!trimmed.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")){
                throw new InvalidUserDataException("Invalid email: "+ trimmed);
            }
            this.email = trimmed;
        }

        private void setPhone(String phone){
            if(isFieldEmpty(phone)){
                throw new InvalidUserDataException("Phone field is empty!");
            }
            this.phone = phone.trim();
        }

    private String requireText(String text, String fieldName){
        if(isFieldEmpty(text)){
            throw new InvalidUserDataException(fieldName + " must not be blank");
        }
        return text.trim();
    }

}

