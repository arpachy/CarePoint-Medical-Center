package service;

import exception.RecordNotFoundException;
import exception.SlotUnavailableException;
import java.util.ArrayList;
import java.util.List;
import model.Appointment;
import model.Doctor;
import model.Patient;

public class AppointmentService {
    private HospitalSystem system;

    public AppointmentService(HospitalSystem system) {
        this.system = system;
    }

    public List<Doctor> getDoctorsBySpecialty(String specialty) {
        List<Doctor> result = new ArrayList<>();
        for (Doctor d : system.getDoctors()) {
            if (d.getSpecialty().equalsIgnoreCase(specialty)) {
                result.add(d);
            }
        }
        return result;
    }

    public Appointment bookAppointment(Patient patient, String doctorId, String slot)
            throws RecordNotFoundException, SlotUnavailableException {
        Doctor doctor = system.findDoctorById(doctorId);

        if (!doctor.getAvailableSlots().contains(slot)) {
            throw new SlotUnavailableException("Slot '" + slot + "' is not available for Dr. " + doctor.getName() + ".");
        }

        doctor.getAvailableSlots().remove(slot);
        patient.setAssignedDoctorId(doctor.getUserId());

        Appointment appointment = new Appointment(patient.getUserId(), doctor.getUserId(), slot);
        system.addAppointment(appointment);
        return appointment;
    }
}