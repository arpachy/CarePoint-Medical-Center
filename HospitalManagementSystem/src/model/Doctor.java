package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Doctor extends User implements EmergencyContactable {
    private static final long serialVersionUID = 1L;

    protected String emergencyPhone;
    protected List<String> availableSlots;

    public Doctor(String name, String email, String password, String emergencyPhone, List<String> slots) {
        super(name, email, password);
        this.emergencyPhone = emergencyPhone;
        this.availableSlots = new ArrayList<>(slots);
    }

    public abstract String getSpecialty();

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public void triggerEmergencyAlert(String patientName, String message) {
        System.out.println("\n[EMERGENCY ALERT SENT TO " + name + " (" + getSpecialty() + ")]");
        System.out.println("  Phone: " + emergencyPhone);
        System.out.println("  Patient: " + patientName);
        System.out.println("  Message: " + message);
    }

    public String getEmergencyPhone() {
        return emergencyPhone;
    }

    public List<String> getAvailableSlots() {
        return availableSlots;
    }

    public void displaySchedule() {
        System.out.println("Dr. " + name + " [" + getSpecialty() + "] | ID: " + userId + " | Emergency: " + emergencyPhone);
        if (availableSlots.isEmpty()) {
            System.out.println("   Available Slots: None (Fully Booked)");
        } else {
            System.out.println("   Available Slots: " + String.join(", ", availableSlots));
        }
    }
}