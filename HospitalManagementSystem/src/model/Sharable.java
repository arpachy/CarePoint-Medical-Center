package model;

public interface Sharable {
    void shareWithDoctor(String doctorId);
    boolean isAccessibleBy(User user);
}