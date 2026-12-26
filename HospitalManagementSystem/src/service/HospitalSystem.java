package service;

import exception.RecordNotFoundException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import model.Appointment;
import model.Doctor;
import model.LabWorker;
import model.MedicalRecord;
import model.Patient;
import model.User;

public class HospitalSystem implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Doctor> doctors = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();
    private List<LabWorker> labWorkers = new ArrayList<>();
    private List<Appointment> appointments = new ArrayList<>();
    private List<MedicalRecord> records = new ArrayList<>();

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    public void addLabWorker(LabWorker labWorker) {
        labWorkers.add(labWorker);
    }

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
    }

    public void addRecord(MedicalRecord record) {
        records.add(record);
    }

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public List<LabWorker> getLabWorkers() {
        return labWorkers;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public List<MedicalRecord> getRecords() {
        return records;
    }

    public User login(String email, String password) {
        for (Doctor d : doctors) {
            if (d.getEmail().equalsIgnoreCase(email) && d.checkPassword(password)) return d;
        }
        for (Patient p : patients) {
            if (p.getEmail().equalsIgnoreCase(email) && p.checkPassword(password)) return p;
        }
        for (LabWorker lw : labWorkers) {
            if (lw.getEmail().equalsIgnoreCase(email) && lw.checkPassword(password)) return lw;
        }
        return null;
    }

    public Doctor findDoctorById(String doctorId) throws RecordNotFoundException {
        for (Doctor d : doctors) {
            if (d.getUserId().equalsIgnoreCase(doctorId)) {
                return d;
            }
        }
        throw new RecordNotFoundException("Doctor with ID " + doctorId + " not found.");
    }

    public Patient findPatientById(String patientId) throws RecordNotFoundException {
        for (Patient p : patients) {
            if (p.getUserId().equalsIgnoreCase(patientId)) {
                return p;
            }
        }
        throw new RecordNotFoundException("Patient with ID " + patientId + " not found.");
    }

    public MedicalRecord findRecordById(String recordId) throws RecordNotFoundException {
        for (MedicalRecord r : records) {
            if (r.getRecordId().equalsIgnoreCase(recordId)) {
                return r;
            }
        }
        throw new RecordNotFoundException("Medical record " + recordId + " not found.");
    }
}
