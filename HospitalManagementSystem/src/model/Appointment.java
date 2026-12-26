package model;

import java.io.Serializable;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int apptCounter = 2000;

    private final String appointmentId;
    private String patientId;
    private String doctorId;
    private String timeSlot;
    private String status;

    public Appointment(String patientId, String doctorId, String timeSlot) {
        this.appointmentId = "A" + (++apptCounter);
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.timeSlot = timeSlot;
        this.status = "BOOKED";
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayAppointment() {
        System.out.println("Appt ID: " + appointmentId + " | Patient: " + patientId
                + " | Doctor: " + doctorId + " | Slot: " + timeSlot + " | Status: " + status);
    }
}