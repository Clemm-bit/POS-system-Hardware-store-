package pos.model;

public class User {
    private int id;
    private String fullName;
    private String username;
    private String role;
    private String profilePic;
    private String phoneNumber;
    private String emailAddress;

    public User(int id, String fullName, String username, String role, String profilePic, String phoneNumber, String emailAddress) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.role = role;
        this.profilePic = profilePic;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getProfilePic() { return profilePic; }
    public String getPhoneNumber() {return phoneNumber;}
    public String getEmailAddress() {return emailAddress;}
}