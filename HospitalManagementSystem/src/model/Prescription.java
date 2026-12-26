package model;

import java.util.ArrayList;
import java.util.List;

public class Prescription extends MedicalRecord {
    private static final long serialVersionUID = 1L;

    private String diagnosis;
    private List<String> medicines;
    private List<String> recommendedTests;

    public Prescription(String patientId, String doctorId, String date,
                        String diagnosis, List<String> medicines, List<String> recommendedTests) {
        super(patientId, doctorId, date);
        this.diagnosis = diagnosis;
        this.medicines = new ArrayList<>(medicines);
        this.recommendedTests = new ArrayList<>(recommendedTests);
    }

    // Overloaded constructor (Compile-time Polymorphism) when no lab tests are needed
    public Prescription(String patientId, String doctorId, String date,
                        String diagnosis, List<String> medicines) {
        this(patientId, doctorId, date, diagnosis, medicines, new ArrayList<>());
    }

    @Override
    public String getSummary() {
        return "[PRESCRIPTION " + recordId + "] Date: " + date
                + " | Doctor: " + doctorId
                + "\n   Diagnosis: " + diagnosis
                + "\n   Medicines: " + String.join(", ", medicines)
                + "\n   Recommended Tests: " + (recommendedTests.isEmpty() ? "None" : String.join(", ", recommendedTests));
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public List<String> getMedicines() {
        return medicines;
    }

    public List<String> getRecommendedTests() {
        return recommendedTests;
    }
}