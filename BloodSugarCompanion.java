import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public class BloodSugarCompanion {

    private static final Scanner scanner = new Scanner(System.in);

    // Stored patient profiles (medical info)
    private static final List<UserProfile> profiles = new ArrayList<>();
    private static UserProfile activeProfile = null;

    // Stored user accounts (patients + caregivers)
    private static final List<Account> accounts = new ArrayList<>();

    private static final String PROFILE_FILE = "profiles.txt";
    private static final String ACCOUNT_FILE = "accounts.txt";

    public static void main(String[] args) {
        // IMPORTANT: delete old profiles.txt/accounts.txt once after changing models
        loadProfilesFromFile();
        loadAccountsFromFile();

        boolean running = true;
        while (running) {
            printStartMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    runPatientFlow();
                    break;
                case 2:
                    runCaregiverFlow();
                    break;
                case 0:
                    System.out.println("Saving data and exiting BloodSugarCompanion. Goodbye!");
                    saveProfilesToFile();
                    saveAccountsToFile();
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a valid option.");
            }
        }

        scanner.close();
    }

    // ---------------------- Top-level Menu ----------------------

    private static void printStartMenu() {
        System.out.println("\n===== BloodSugarCompanion =====");
        System.out.println("1) Log in as patient (diabetic)");
        System.out.println("2) Log in as caregiver");
        System.out.println("0) Exit");
    }

    // ---------------------- Patient Flow ----------------------

    private static void runPatientFlow() {
        activeProfile = null;

        System.out.print("Do you already have a patient account? (y/n): ");
        String ans = scanner.nextLine().trim().toLowerCase();

        Account patientAccount;
        if (ans.startsWith("y")) {
            patientAccount = loginAccount("PATIENT");
            if (patientAccount == null) {
                return;
            }
        } else {
            patientAccount = createPatientAccountAndProfile();
            if (patientAccount == null) {
                return;
            }
        }

        // Load the patient profile associated with this account
        activeProfile = findProfileByAccessCode(patientAccount.linkedAccessCode);
        if (activeProfile == null) {
            System.out.println("Error: No profile found for this account. Returning to main menu.");
            return;
        }

        boolean inPatient = true;
        while (inPatient) {
            printPatientMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewActiveProfile();
                    break;
                case 2:
                    editActiveProfile();
                    break;
                case 3:
                    manageCaregivers();
                    break;
                case 4:
                    enterBloodSugarScenario();
                    break;
                case 0:
                    inPatient = false;
                    activeProfile = null;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void printPatientMenu() {
        System.out.println("\n--- Patient Menu ---");
        System.out.println("Logged in patient: " + (activeProfile == null ? "None" : activeProfile.getName()));
        System.out.println("1) View patient profile details");
        System.out.println("2) Edit patient profile");
        System.out.println("3) Manage caregivers (view/remove)");
        System.out.println("4) Enter blood sugar scenario (recommend insulin or sugar)");
        System.out.println("0) Log out");
    }

    private static Account createPatientAccountAndProfile() {
        System.out.println("\n--- Create New Patient Account ---");
        String username = promptForUniqueUsername();
        if (username == null) {
            System.out.println("Failed to create account. Returning to main menu.");
            return null;
        }

        String password = promptForPassword();
        if (password == null) {
            System.out.println("Failed to create account. Returning to main menu.");
            return null;
        }

        String passwordHash = hashPassword(password);

        // Now collect medical profile information
        System.out.println("\n--- Create Patient Profile ---");
        System.out.print("Enter patient name: ");
        String name = scanner.nextLine().trim();

        int age = readInt("Enter age (years): ");
        double weightLb = readDouble("Enter weight (lb): ");
        double heightIn = readDouble("Enter height (inches): ");

        System.out.println("\nInsulin Settings (all values are user-provided and approximate):");

        double insulinSensitivity = readDouble(
                "Enter insulin sensitivity factor (mg/dL lowered per 1 unit of insulin): ");
        double carbImpact = readDouble(
                "Enter carb impact factor (mg/dL raised per 1 gram of carbs): ");

        UserProfile profile = new UserProfile(
                name,
                age,
                weightLb,
                heightIn,
                insulinSensitivity,
                carbImpact
        );

        // Generate a unique access code for caregivers
        String code = generateUniqueAccessCode();
        profile.setAccessCode(code);
        profiles.add(profile);

        // Link this account to the profile via access code
        Account account = new Account(username, passwordHash, "PATIENT", code, "");
        accounts.add(account);

        System.out.println("\nPatient profile created successfully:");
        System.out.println(profile.toDisplayString());
        System.out.println();
        System.out.println("Share this access code with caregivers so they can be linked to this patient:");
        System.out.println("ACCESS CODE: " + code);

        saveProfilesToFile();
        saveAccountsToFile();

        return account;
    }

    // ---------------------- Caregiver Flow ----------------------

    private static void runCaregiverFlow() {
        activeProfile = null;

        System.out.print("Do you already have a caregiver account? (y/n): ");
        String ans = scanner.nextLine().trim().toLowerCase();

        Account caregiverAccount;
        if (ans.startsWith("y")) {
            caregiverAccount = loginAccount("CAREGIVER");
            if (caregiverAccount == null) {
                return;
            }
        } else {
            caregiverAccount = createCaregiverAccount();
            if (caregiverAccount == null) {
                return;
            }
        }

        // Load the patient profile this caregiver is linked to
        activeProfile = findProfileByAccessCode(caregiverAccount.linkedAccessCode);
        if (activeProfile == null) {
            System.out.println("Error: No patient profile found for this caregiver. Returning to main menu.");
            return;
        }

        boolean inCaretaker = true;
        while (inCaretaker) {
            printCaretakerMenu(caregiverAccount);
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewActiveProfile();
                    break;
                case 2:
                    enterBloodSugarScenario();
                    break;
                case 3:
                    viewCaregivers();
                    break;
                case 0:
                    inCaretaker = false;
                    activeProfile = null;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void printCaretakerMenu(Account caregiverAccount) {
        System.out.println("\n--- Caregiver Menu ---");
        System.out.println("Caregiver username: " + caregiverAccount.username +
                (caregiverAccount.relationship.isEmpty() ? "" : " (" + caregiverAccount.relationship + ")"));
        System.out.println("Patient: " + (activeProfile == null ? "None" : activeProfile.getName()));
        System.out.println("1) View patient profile details");
        System.out.println("2) Enter blood sugar scenario for patient");
        System.out.println("3) View patient's caregivers");
        System.out.println("0) Log out");
    }

    private static Account createCaregiverAccount() {
        System.out.println("\n--- Create New Caregiver Account ---");
        String username = promptForUniqueUsername();
        if (username == null) {
            System.out.println("Failed to create account. Returning to main menu.");
            return null;
        }

        String password = promptForPassword();
        if (password == null) {
            System.out.println("Failed to create account. Returning to main menu.");
            return null;
        }

        String passwordHash = hashPassword(password);

        System.out.print("Enter your relationship to the patient (for example, Mom, Dad, Roommate): ");
        String relationship = scanner.nextLine().trim();
        if (relationship.isEmpty()) {
            relationship = "Caregiver";
        }

        // Link caregiver to a patient using an access code
        String patientCode = null;
        UserProfile patient = null;

        while (true) {
            System.out.print("Enter patient access code to link to (or 0 to cancel): ");
            String code = scanner.nextLine().trim();
            if (code.equals("0")) {
                System.out.println("Canceled caregiver account creation.");
                return null;
            }
            UserProfile p = findProfileByAccessCode(code);
            if (p == null) {
                System.out.println("No patient found with that access code. Please try again.");
            } else {
                patientCode = code;
                patient = p;
                System.out.println("Linked to patient: " + patient.getName());
                break;
            }
        }

        // Create the caregiver account
        Account caregiverAccount = new Account(username, passwordHash, "CAREGIVER", patientCode, relationship);
        accounts.add(caregiverAccount);

        // Automatically add this caregiver to the patient's caregivers list
        if (patient != null) {
            String displayName = username + " (" + relationship + ")";
            boolean alreadyListed = false;
            for (String c : patient.getCaregivers()) {
                if (c.equalsIgnoreCase(displayName)) {
                    alreadyListed = true;
                    break;
                }
            }
            if (!alreadyListed) {
                patient.addCaregiver(displayName);
                saveProfilesToFile();
            }
        }

        saveAccountsToFile();

        System.out.println("Caregiver account created and linked to patient successfully.");
        return caregiverAccount;
    }

    // ---------------------- Account Login Helpers ----------------------

    private static Account loginAccount(String role) {
        System.out.println("\n--- " + role + " Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        String hash = hashPassword(password);

        for (Account acc : accounts) {
            if (acc.role.equals(role) &&
                acc.username.equals(username) &&
                acc.passwordHash.equals(hash)) {
                System.out.println("Login successful.");
                return acc;
            }
        }

        System.out.println("Login failed. Invalid username or password for role " + role + ".");
        return null;
    }

    private static String promptForUniqueUsername() {
        while (true) {
            System.out.print("Choose a username: ");
            String username = scanner.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("Username cannot be empty.");
                continue;
            }
            if (isUsernameTaken(username)) {
                System.out.println("That username is already taken. Please choose another.");
                continue;
            }
            return username;
        }
    }

    private static boolean isUsernameTaken(String username) {
        for (Account acc : accounts) {
            if (acc.username.equals(username)) {
                return true;
            }
        }
        return false;
    }

    private static String promptForPassword() {
        while (true) {
            System.out.print("Create a password (at least 8 characters): ");
            String password = scanner.nextLine();
            if (password.length() < 8) {
                System.out.println("Password too short. It must be at least 8 characters.");
                continue;
            }
            return password;
        }
    }

    // ---------------------- Patient Profile Operations ----------------------

    private static void viewActiveProfile() {
        System.out.println("\n--- View Patient Profile ---");
        if (activeProfile == null) {
            System.out.println("No patient profile is currently selected.");
            return;
        }
        System.out.println(activeProfile.toDisplayString());
    }

    private static void editActiveProfile() {
        if (activeProfile == null) {
            System.out.println("No patient profile is currently selected.");
            return;
        }

        boolean editing = true;
        while (editing) {
            System.out.println("\n--- Edit Patient Profile: " + activeProfile.getName() + " ---");
            System.out.println("Current values:");
            System.out.println(activeProfile.toDisplayString());
            System.out.println();
            System.out.println("1) Change name");
            System.out.println("2) Change age");
            System.out.println("3) Change weight (lb)");
            System.out.println("4) Change height (inches)");
            System.out.println("5) Change insulin sensitivity");
            System.out.println("6) Change carb impact");
            System.out.println("0) Done editing");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.print("Enter new name: ");
                    String newName = scanner.nextLine().trim();
                    if (!newName.isEmpty()) {
                        activeProfile.setName(newName);
                        System.out.println("Name updated.");
                    } else {
                        System.out.println("Name cannot be empty. No changes made.");
                    }
                    break;
                case 2:
                    int newAge = readInt("Enter new age (years): ");
                    activeProfile.setAge(newAge);
                    System.out.println("Age updated.");
                    break;
                case 3:
                    double newWeightLb = readDouble("Enter new weight (lb): ");
                    activeProfile.setWeightLb(newWeightLb);
                    System.out.println("Weight updated.");
                    break;
                case 4:
                    double newHeightIn = readDouble("Enter new height (inches): ");
                    activeProfile.setHeightIn(newHeightIn);
                    System.out.println("Height updated.");
                    break;
                case 5:
                    double newSensitivity = readDouble(
                            "Enter new insulin sensitivity (mg/dL lowered per 1 unit): ");
                    if (newSensitivity > 0) {
                        activeProfile.setInsulinSensitivity(newSensitivity);
                        System.out.println("Insulin sensitivity updated.");
                    } else {
                        System.out.println("Value must be positive. No changes made.");
                    }
                    break;
                case 6:
                    double newCarbImpact = readDouble(
                            "Enter new carb impact (mg/dL raised per 1 gram of carbs): ");
                    if (newCarbImpact > 0) {
                        activeProfile.setCarbImpact(newCarbImpact);
                        System.out.println("Carb impact updated.");
                    } else {
                        System.out.println("Value must be positive. No changes made.");
                    }
                    break;
                case 0:
                    editing = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

            saveProfilesToFile();
        }
    }

    // ---------------------- Caregiver Management (Patient side) ----------------------

    private static void manageCaregivers() {
        if (activeProfile == null) {
            System.out.println("No active patient profile selected.");
            return;
        }

        boolean managing = true;
        while (managing) {
            System.out.println("\n--- Manage Caregivers for " + activeProfile.getName() + " ---");
            System.out.println("1) View caregivers");
            System.out.println("2) Remove caregiver");
            System.out.println("0) Done");
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewCaregivers();
                    break;
                case 2:
                    removeCaregiver();
                    break;
                case 0:
                    managing = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewCaregivers() {
        if (activeProfile == null) {
            System.out.println("No active patient profile selected.");
            return;
        }
        List<String> caregivers = activeProfile.getCaregivers();
        if (caregivers.isEmpty()) {
            System.out.println("No caregivers added yet.");
            return;
        }
        System.out.println("Caregivers:");
        for (int i = 0; i < caregivers.size(); i++) {
            System.out.println((i + 1) + ") " + caregivers.get(i));
        }
    }

    private static void removeCaregiver() {
        if (activeProfile == null) {
            System.out.println("No active patient profile selected.");
            return;
        }

        List<String> caregivers = activeProfile.getCaregivers();
        if (caregivers.isEmpty()) {
            System.out.println("There are no caregivers to remove.");
            return;
        }

        System.out.println("\n--- Remove Caregiver ---");
        for (int i = 0; i < caregivers.size(); i++) {
            System.out.println((i + 1) + ") " + caregivers.get(i));
        }

        int choice = readInt("Enter the number of the caregiver to remove: ") - 1;

        if (choice < 0 || choice >= caregivers.size()) {
            System.out.println("Invalid selection. No caregiver removed.");
            return;
        }

        String removed = caregivers.remove(choice);
        System.out.println("Removed caregiver: " + removed);

        // Try to remove the matching caregiver account as well
        String username = removed;
        int parenIndex = removed.indexOf(" (");
        if (parenIndex > 0) {
            username = removed.substring(0, parenIndex);
        }

        boolean accountRemoved = false;
        for (int i = accounts.size() - 1; i >= 0; i--) {
            Account acc = accounts.get(i);
            if ("CAREGIVER".equals(acc.role)
                    && acc.linkedAccessCode != null
                    && acc.linkedAccessCode.equals(activeProfile.getAccessCode())
                    && acc.username.equalsIgnoreCase(username)) {
                accounts.remove(i);
                accountRemoved = true;
            }
        }

        if (accountRemoved) {
            System.out.println("Associated caregiver account removed. They will no longer be able to log in.");
        } else {
            System.out.println("No matching caregiver account found to remove. Only the name was removed from the list.");
        }

        saveProfilesToFile();
        saveAccountsToFile();
    }

    // ---------------------- Blood Sugar Scenario (shared) ----------------------

    private static void enterBloodSugarScenario() {
        if (activeProfile == null) {
            System.out.println("No patient profile selected. Log in first.");
            return;
        }
        System.out.println("\n--- Blood Sugar Scenario for " + activeProfile.getName() + " ---");

        double current = readDouble("Enter current blood sugar (mg/dL): ");
        double target = readDouble("Enter desired/target blood sugar (mg/dL): ");

        if (current == target) {
            System.out.println("Current blood sugar already matches the target. No adjustment recommended.");
            return;
        }

        System.out.println("Is the blood sugar:");
        System.out.println("1) Too HIGH (recommend insulin to lower)");
        System.out.println("2) Too LOW (recommend sugar/carbs to raise)");
        int option = readInt("Enter 1 or 2: ");

        if (option == 1) {
            handleHighBloodSugar(current, target);
        } else if (option == 2) {
            handleLowBloodSugar(current, target);
        } else {
            System.out.println("Invalid option. Returning.");
        }
    }

    private static void handleHighBloodSugar(double current, double target) {
        if (current <= target) {
            System.out.println("Current blood sugar is not above target. No insulin dose recommended.");
            return;
        }

        double units = RecommendationEngine.calculateInsulinDose(
                current,
                target,
                activeProfile.getInsulinSensitivity()
        );

        System.out.printf("Estimated insulin dose to move from %.1f to %.1f mg/dL: %.2f units%n",
                current, target, units);
        System.out.println("This is a simplified estimate based on the patient's sensitivity factor.");
        System.out.println("Do not use this value for real medical decisions.");
    }

    private static void handleLowBloodSugar(double current, double target) {
        if (current >= target) {
            System.out.println("Current blood sugar is not below target. No sugar intake recommended.");
            return;
        }

        double grams = RecommendationEngine.calculateCarbGrams(
                current,
                target,
                activeProfile.getCarbImpact()
        );

        System.out.printf("Estimated grams of carbs needed to move from %.1f to %.1f mg/dL: %.1f g%n",
                current, target, grams);
        System.out.println("Approximate food suggestions (very rough estimates):");
        List<String> suggestions = RecommendationEngine.getFoodSuggestions(grams);
        for (String s : suggestions) {
            System.out.println("  - " + s);
        }
        System.out.println("Actual carb content varies by brand and portion size.");
        System.out.println("Do not use this value for real medical decisions.");
    }

    // ---------------------- Profiles File I/O ----------------------

    private static void loadProfilesFromFile() {
        profiles.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(PROFILE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    UserProfile profile = UserProfile.fromFileString(line);
                    profiles.add(profile);
                } catch (Exception e) {
                    System.out.println("Skipping invalid profile line: " + line);
                }
            }
            if (!profiles.isEmpty()) {
                System.out.println("Loaded " + profiles.size() + " patient profiles from file.");
            }
        } catch (IOException e) {
            System.out.println("No existing profile file found. A new one will be created when you save.");
        }
    }

    private static void saveProfilesToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PROFILE_FILE))) {
            for (UserProfile profile : profiles) {
                writer.write(profile.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving profiles to file: " + e.getMessage());
        }
    }

    private static UserProfile findProfileByAccessCode(String code) {
        if (code == null) return null;
        for (UserProfile p : profiles) {
            if (code.equals(p.getAccessCode())) {
                return p;
            }
        }
        return null;
    }

    // ---------------------- Accounts File I/O ----------------------

    private static void loadAccountsFromFile() {
        accounts.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(ACCOUNT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    Account acc = Account.fromFileString(line);
                    accounts.add(acc);
                } catch (Exception e) {
                    System.out.println("Skipping invalid account line: " + line);
                }
            }
            if (!accounts.isEmpty()) {
                System.out.println("Loaded " + accounts.size() + " user accounts from file.");
            }
        } catch (IOException e) {
            System.out.println("No existing account file found. A new one will be created when you save.");
        }
    }

    private static void saveAccountsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ACCOUNT_FILE))) {
            for (Account acc : accounts) {
                writer.write(acc.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts to file: " + e.getMessage());
        }
    }

    // ---------------------- Helper Methods ----------------------

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine();
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static String generateUniqueAccessCode() {
        while (true) {
            String code = String.format("%06d", (int) (Math.random() * 1000000)); // 000000–999999
            boolean exists = false;
            for (UserProfile p : profiles) {
                if (code.equals(p.getAccessCode())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                return code;
            }
        }
    }

    // Simple password hashing using SHA-256 (demo-level security)
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b)); // hex
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    // ---------------------- Inner Class: Account ----------------------

    private static class Account {
        String username;
        String passwordHash;
        String role;             // "PATIENT" or "CAREGIVER"
        String linkedAccessCode; // patient access code
        String relationship;     // for caregivers; empty for patients

        Account(String username, String passwordHash, String role,
                String linkedAccessCode, String relationship) {
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.linkedAccessCode = linkedAccessCode;
            this.relationship = relationship == null ? "" : relationship;
        }

        // File format:
        // role|username|passwordHash|linkedAccessCode|relationship
        String toFileString() {
            StringBuilder sb = new StringBuilder();
            sb.append(role).append("|")
              .append(username).append("|")
              .append(passwordHash).append("|")
              .append(linkedAccessCode == null ? "" : linkedAccessCode).append("|")
              .append(relationship == null ? "" : relationship);
            return sb.toString();
        }

        static Account fromFileString(String line) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 4) {
                throw new IllegalArgumentException("Invalid account line: " + line);
            }
            String role = parts[0];
            String username = parts[1];
            String passwordHash = parts[2];
            String linkedCode = parts[3];
            String relationship = parts.length >= 5 ? parts[4] : "";
            return new Account(username, passwordHash, role, linkedCode, relationship);
        }
    }
}
