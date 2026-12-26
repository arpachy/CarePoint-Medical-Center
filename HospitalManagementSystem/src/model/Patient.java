package model;

import java.util.ArrayList;
import java.util.List;

public class Patient extends User {
    private static final long serialVersionUID = 1L;

    private int age;
    private String bloodGroup;
    private String assignedDoctorId;
    private List<String> recordIds;

    public Patient(String name, String email, String password, int age, String bloodGroup) {
        super(name, email, password);
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.recordIds = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public int getAge() {
        return age;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getAssignedDoctorId() {
        return assignedDoctorId;
    }

    public void setAssignedDoctorId(String assignedDoctorId) {
        this.assignedDoctorId = assignedDoctorId;
    }

    public List<String> getRecordIds() {
        return recordIds;
    }

    public void addRecordId(String recordId) {
        if (!recordIds.contains(recordId)) {
            recordIds.add(recordId);
        }
    }
}