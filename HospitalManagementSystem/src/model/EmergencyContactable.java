package model;

public interface EmergencyContactable {
    void triggerEmergencyAlert(String patientName, String message);
}