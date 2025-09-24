package models.dataObj;

public class UserObj {
    private int id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String created_at;

    public UserObj(int id, String name, String email, String password, String phone, String created_at) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.created_at = created_at;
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

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public String getCreatedAt() {
        return created_at;
    }
}
