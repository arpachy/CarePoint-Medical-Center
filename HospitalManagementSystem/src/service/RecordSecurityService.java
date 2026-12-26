package service;

import exception.RecordNotFoundException;
import exception.UnauthorizedRecordAccessException;
import java.util.ArrayList;
import java.util.List;
import model.MedicalRecord;
import model.Patient;
import model.User;

public class RecordSecurityService {
    private HospitalSystem system;

    public RecordSecurityService(HospitalSystem system) {
        this.system = system;
    }

    public MedicalRecord viewRecordSecurely(User requester, String recordId)
            throws RecordNotFoundException, UnauthorizedRecordAccessException {
        MedicalRecord record = system.findRecordById(recordId);

        if (!record.isAccessibleBy(requester)) {
            throw new UnauthorizedRecordAccessException(
                    "Access denied! " + requester.getName() + " does not have permission to view record " + recordId + ".");
        }
        return record;
    }

    public void shareRecordWithDoctor(Patient patient, String recordId, String targetDoctorId)
            throws RecordNotFoundException, UnauthorizedRecordAccessException {
        MedicalRecord record = system.findRecordById(recordId);

        // Only the patient who owns the record can share it
        if (!record.getPatientId().equals(patient.getUserId())) {
            throw new UnauthorizedRecordAccessException("You can only share your own medical records.");
        }

        // Confirm target doctor exists
        system.findDoctorById(targetDoctorId);

        record.shareWithDoctor(targetDoctorId);
    }

    public List<MedicalRecord> getAccessibleRecordsForUser(User user) {
        List<MedicalRecord> accessible = new ArrayList<>();
        for (MedicalRecord r : system.getRecords()) {
            if (r.isAccessibleBy(user)) {
                accessible.add(r);
            }
        }
        return accessible;
    }
}