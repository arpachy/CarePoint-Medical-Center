package util;

import model.Doctor;

public class EmergencyAlertThread extends Thread {
    private Doctor doctor;
    private String patientName;
    private String message;

    public EmergencyAlertThread(Doctor doctor, String patientName, String message) {
        this.doctor = doctor;
        this.patientName = patientName;
        this.message = message;
    }

    @Override
    public void run() {
        try {
            System.out.println("\n[Emergency Monitor] Connecting to urgent line...");
            Thread.sleep(1000); // Simulates network delay
            doctor.triggerEmergencyAlert(patientName, message);
            System.out.println("[Emergency Monitor] Alert delivered!\n");
        } catch (InterruptedException e) {
            System.out.println("[Emergency Monitor] Alert interrupted.");
        }
    }
}