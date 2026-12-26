package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class MedicalRecord implements Sharable, Serializable {
    private static final long serialVersionUID = 1L;
    private static int recordCounter = 5000;

    protected final String recordId;
    protected String patientId;
    protected String doctorId;
    protected String date;
    protected List<String> sharedWithDoctorIds;

    public MedicalRecord(String patientId, String doctorId, String date) {
        this.recordId = "R" + (++recordCounter);
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.sharedWithDoctorIds = new ArrayList<>();
    }

    // Abstract method: child classes describe their own summary
    public abstract String getSummary();

    @Override
    public void shareWithDoctor(String newDoctorId) {
        if (!sharedWithDoctorIds.contains(newDoctorId)) {
            sharedWithDoctorIds.add(newDoctorId);
        }
    }

    @Override
    public boolean isAccessibleBy(User user) {
        if (user == null) {
            return false;
        }
        // Patient who owns the record can view it
        if (user.getUserId().equals(this.patientId)) {
            return true;
        }
        // Original doctor who created it can view it
        if (user.getUserId().equals(this.doctorId)) {
            return true;
        }
        // Any doctor the patient explicitly shared it with can view it
        if (user.getRole().equals("Doctor") && sharedWithDoctorIds.contains(user.getUserId())) {
            return true;
        }
        return false;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDate() {
        return date;
    }

    public List<String> getSharedWithDoctorIds() {
        return sharedWithDoctorIds;
    }
}