package model;

import java.util.List;

public class GeneralPhysician extends Doctor {
    private static final long serialVersionUID = 1L;

    public GeneralPhysician(String name, String email, String password, String emergencyPhone, List<String> slots) {
        super(name, email, password, emergencyPhone, slots);
    }

    @Override
    public String getSpecialty() {
        return "General Physician";
    }
}