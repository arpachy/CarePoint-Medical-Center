package model;

import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int idCounter = 1000;

    protected final String userId;
    protected String name;
    protected String email;
    protected String password;

    public User(String name, String email, String password) {
        this.userId = "U" + (++idCounter);
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Abstract method: every child class must define its own role
    public abstract String getRole();

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void displayProfile() {
        System.out.println("ID: " + userId + " | Name: " + name + " | Role: " + getRole() + " | Email: " + email);
    }
}