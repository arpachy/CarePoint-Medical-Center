package model;

public class LabReport extends MedicalRecord {
    private static final long serialVersionUID = 1L;

    private String testName;
    private String resultSummary;
    private String uploadedByLabWorkerId;

    public LabReport(String patientId, String doctorId, String date,
                     String testName, String resultSummary, String uploadedByLabWorkerId) {
        super(patientId, doctorId, date);
        this.testName = testName;
        this.resultSummary = resultSummary;
        this.uploadedByLabWorkerId = uploadedByLabWorkerId;
    }

    @Override
    public String getSummary() {
        return "[LAB REPORT " + recordId + "] Date: " + date
                + " | Test: " + testName
                + "\n   Result: " + resultSummary
                + "\n   Uploaded by Lab Worker: " + uploadedByLabWorkerId;
    }

    public String getTestName() {
        return testName;
    }

    public String getResultSummary() {
        return resultSummary;
    }

    public String getUploadedByLabWorkerId() {
        return uploadedByLabWorkerId;
    }
}