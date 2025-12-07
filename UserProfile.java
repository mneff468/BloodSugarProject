import java.util.ArrayList;
import java.util.List;

/**
 * Represents a patient with diabetes whose blood sugar we are monitoring.
 */
public class UserProfile {
    private String name;
    private int age;
    private double weightLb;
    private double heightIn;

    // How many mg/dL are reduced by 1 unit of insulin
    private double insulinSensitivity;

    // How many mg/dL are raised by 1 gram of carbs
    private double carbImpact;

    // Names of caregivers/family/friends who can see this profile
    private List<String> caregivers;

    // Code that caregivers use to access this profile
    private String accessCode;

    public UserProfile(String name, int age, double weightLb, double heightIn,
                       double insulinSensitivity, double carbImpact) {
        this.name = name;
        this.age = age;
        this.weightLb = weightLb;
        this.heightIn = heightIn;
        this.insulinSensitivity = insulinSensitivity;
        this.carbImpact = carbImpact;
        this.caregivers = new ArrayList<>();
        this.accessCode = null;
    }

    // -------- Getters --------

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getWeightLb() {
        return weightLb;
    }

    public double getHeightIn() {
        return heightIn;
    }

    public double getInsulinSensitivity() {
        return insulinSensitivity;
    }

    public double getCarbImpact() {
        return carbImpact;
    }

    public List<String> getCaregivers() {
        return caregivers;
    }

    public String getAccessCode() {
        return accessCode;
    }

    // -------- Setters --------

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setWeightLb(double weightLb) {
        this.weightLb = weightLb;
    }

    public void setHeightIn(double heightIn) {
        this.heightIn = heightIn;
    }

    public void setInsulinSensitivity(double insulinSensitivity) {
        this.insulinSensitivity = insulinSensitivity;
    }

    public void setCarbImpact(double carbImpact) {
        this.carbImpact = carbImpact;
    }

    public void setAccessCode(String accessCode) {
        this.accessCode = accessCode;
    }

    public void addCaregiver(String caregiverName) {
        caregivers.add(caregiverName);
    }

    // -------- Display Helpers --------

    @Override
    public String toString() {
        return "UserProfile{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", weightLb=" + weightLb +
                ", heightIn=" + heightIn +
                ", insulinSensitivity=" + insulinSensitivity +
                ", carbImpact=" + carbImpact +
                ", accessCode='" + accessCode + '\'' +
                ", caregivers=" + caregivers +
                '}';
    }

    // Nicely formatted summary for display in the app
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(name).append("\n");
        sb.append("Age: ").append(age).append(" years\n");
        sb.append("Weight: ").append(weightLb).append(" lb\n");
        sb.append("Height: ").append(heightIn).append(" in\n");
        sb.append("Insulin Sensitivity: ").append(insulinSensitivity)
          .append(" mg/dL lowered per 1 unit\n");
        sb.append("Carb Impact: ").append(carbImpact)
          .append(" mg/dL raised per 1 gram of carbs\n");
        sb.append("Access Code: ").append(accessCode == null ? "(none)" : accessCode).append("\n");
        sb.append("Caregivers: ");
        if (caregivers.isEmpty()) {
            sb.append("None");
        } else {
            for (int i = 0; i < caregivers.size(); i++) {
                sb.append(caregivers.get(i));
                if (i < caregivers.size() - 1) {
                    sb.append(", ");
                }
            }
        }
        return sb.toString();
    }

    // ---------- File I/O helpers ----------

    /**
     * Convert this profile to a single line of text for the file.
     * Format:
     * name|age|weightLb|heightIn|insulinSensitivity|carbImpact|caregiver1,caregiver2,...|accessCode
     */
    public String toFileString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append("|")
          .append(age).append("|")
          .append(weightLb).append("|")
          .append(heightIn).append("|")
          .append(insulinSensitivity).append("|")
          .append(carbImpact).append("|");

        // Caregivers joined by commas
        for (int i = 0; i < caregivers.size(); i++) {
            sb.append(caregivers.get(i));
            if (i < caregivers.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("|");
        sb.append(accessCode == null ? "" : accessCode);

        return sb.toString();
    }

    /**
     * Create a UserProfile from a line in the file.
     */
    public static UserProfile fromFileString(String line) {
        String[] parts = line.split("\\|", -1); // keep empty fields
        if (parts.length < 6) {
            throw new IllegalArgumentException("Invalid profile line: " + line);
        }

        String name = parts[0];
        int age = Integer.parseInt(parts[1]);
        double weightLb = Double.parseDouble(parts[2]);
        double heightIn = Double.parseDouble(parts[3]);
        double insulinSensitivity = Double.parseDouble(parts[4]);
        double carbImpact = Double.parseDouble(parts[5]);

        UserProfile profile = new UserProfile(name, age, weightLb, heightIn,
                                              insulinSensitivity, carbImpact);

        // Caregivers (if present)
        if (parts.length >= 7 && !parts[6].isEmpty()) {
            String[] cg = parts[6].split(",");
            for (String c : cg) {
                if (!c.trim().isEmpty()) {
                    profile.addCaregiver(c.trim());
                }
            }
        }

        // Access code (if present)
        if (parts.length >= 8 && !parts[7].isEmpty()) {
            profile.setAccessCode(parts[7]);
        }

        return profile;
    }
}
