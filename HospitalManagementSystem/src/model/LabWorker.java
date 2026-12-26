package model;

public class LabWorker extends User {
    private static final long serialVersionUID = 1L;

    private String department;

    public LabWorker(String name, String email, String password, String department) {
        super(name, email, password);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "LabWorker";
    }

    public String getDepartment() {
        return department;
    }
}