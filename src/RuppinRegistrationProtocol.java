import java.io.IOException;

public class RuppinRegistrationProtocol implements Protocol {

    private enum State {
        ASK_REGISTER_YN,

        // registration path
        REG_USERNAME,
        REG_PASSWORD,
        REG_STATUS,
        REG_YEARS,

        // login path
        LOGIN_USERNAME,
        LOGIN_PASSWORD,
        AFTER_LOGIN_MENU,

        // update path
        UPD_USERNAME_YN,
        UPD_USERNAME_VALUE,
        UPD_PASSWORD_YN,
        UPD_PASSWORD_VALUE,
        UPD_YEARS_YN,
        UPD_YEARS_VALUE,

        FINISH
    }

    private final ClientState stateList;
    private boolean close = false;

    private State state = State.ASK_REGISTER_YN;

    // temp inputs
    private String regUsername;
    private String regPassword;
    private String regStatus;
    private int regYears;

    private String loginUsername;
    private Client currentClient;

    public RuppinRegistrationProtocol(ClientState stateList) {
        this.stateList = stateList;
    }

    @Override
    public String processInput(String input) {

        if (state == State.ASK_REGISTER_YN) {
            state = State.ASK_REGISTER_YN;
            if (input == null) return "Do you want to register? (yes/no)";

            if (input.equalsIgnoreCase("yes")) {
                state = State.REG_USERNAME;
                return "Enter a username:";
            }
            if (input.equalsIgnoreCase("no")) {
                state = State.LOGIN_USERNAME;
                return "Username:";
            }
            return "Please answer yes or no.\nDo you want to register? (yes/no)";
        }

        // ===== Registration flow =====
        if (state == State.REG_USERNAME) {
            regUsername = (input == null) ? "" : input.trim();
            if (regUsername.isEmpty()) return "Enter a username:";

            // screenshot: "Checking name..." then OK
            if (stateList.usernameExists(regUsername)) {
                return "Checking name...\nName not OK. Username exists. Choose a different name:";
            }

            state = State.REG_PASSWORD;
            return "Checking name...\nOK. Enter a strong password:";
        }

        if (state == State.REG_PASSWORD) {
            regPassword = (input == null) ? "" : input.trim();
            if (!PasswordValidator.isValid(regPassword)) {
                return "Password not valid. Try again:";
            }
            state = State.REG_STATUS;
            return "Password accepted.\nWhat is your academic status? (student/teacher/other)";
        }

        if (state == State.REG_STATUS) {
            regStatus = (input == null) ? "" : input.trim().toLowerCase();
            if (!(regStatus.equals("student") || regStatus.equals("teacher") || regStatus.equals("other"))) {
                return "Please enter: student/teacher/other";
            }
            state = State.REG_YEARS;
            return "How many years have you been at Ruppin?";
        }

        if (state == State.REG_YEARS) {
            Integer years = parseInt(input);
            if (years == null || years < 0) return "Enter number of years:";
            regYears = years;

            Client newClient = new Client(regUsername, regPassword, regStatus, regYears);
            boolean added = stateList.addClient(newClient);
            if (!added) {
                // race-case: someone registered same username at same time
                state = State.REG_USERNAME;
                return "Name not OK. Username exists. Choose a different name:";
            }

            // backup each 3 clients
            try { BackupWriter.backupIfNeeded(stateList); } catch (IOException ignored) {}

            close = true;
            state = State.FINISH;
            return "Registration complete.";
        }

        // ===== Login flow =====
        if (state == State.LOGIN_USERNAME) {
            loginUsername = (input == null) ? "" : input.trim();
            state = State.LOGIN_PASSWORD;
            return "Password:";
        }

        if (state == State.LOGIN_PASSWORD) {
            String pass = (input == null) ? "" : input.trim();
            currentClient = stateList.authenticate(loginUsername, pass);

            if (currentClient == null) {
                // keep it simple: restart login
                state = State.LOGIN_USERNAME;
                return "Login failed. Username:";
            }

            state = State.AFTER_LOGIN_MENU;

            // screenshot shows 3 server lines in a row
            return "Welcome back, " + currentClient.getUsername() + ".\n"
                    + "Last time you defined yourself as " + currentClient.getAcademicStatus()
                    + " for " + currentClient.getYearsAtRuppin() + " years.\n"
                    + "Do you want to update your information? (yes/no)";
        }

        if (state == State.AFTER_LOGIN_MENU) {
            if (input == null) return "Do you want to update your information? (yes/no)";

            if (input.equalsIgnoreCase("no")) {
                close = true;
                state = State.FINISH;
                return "Bye.";
            }
            if (!input.equalsIgnoreCase("yes")) {
                return "Please answer yes or no.\nDo you want to update your information? (yes/no)";
            }

            state = State.UPD_USERNAME_YN;
            return "Do you want to change your username? (yes/no)";
        }

        // ===== Update flow =====
        if (state == State.UPD_USERNAME_YN) {
            if (input.equalsIgnoreCase("yes")) {
                state = State.UPD_USERNAME_VALUE;
                return "Enter new username:";
            }
            if (input.equalsIgnoreCase("no")) {
                state = State.UPD_PASSWORD_YN;
                return "Do you want to change your password? (yes/no)";
            }
            return "Please answer yes or no.\nDo you want to change your username? (yes/no)";
        }

        if (state == State.UPD_USERNAME_VALUE) {
            String newName = (input == null) ? "" : input.trim();
            if (newName.isEmpty()) return "Enter new username:";

            boolean ok = stateList.changeUsername(currentClient, newName);
            if (!ok) return "Name not OK. Username exists. Choose a different name:";

            state = State.UPD_PASSWORD_YN;
            return "Username updated successfully.\nDo you want to change your password? (yes/no)";
        }

        if (state == State.UPD_PASSWORD_YN) {
            if (input.equalsIgnoreCase("yes")) {
                state = State.UPD_PASSWORD_VALUE;
                return "Enter new password:";
            }
            if (input.equalsIgnoreCase("no")) {
                state = State.UPD_YEARS_YN;
                return "Do you want to update your years of study? (yes/no)";
            }
            return "Please answer yes or no.\nDo you want to change your password? (yes/no)";
        }

        if (state == State.UPD_PASSWORD_VALUE) {
            String newPass = (input == null) ? "" : input.trim();
            if (!PasswordValidator.isValid(newPass)) return "Password not valid. Try again:";
            currentClient.setPassword(newPass);

            state = State.UPD_YEARS_YN;
            return "Password updated successfully.\nDo you want to update your years of study? (yes/no)";
        }

        if (state == State.UPD_YEARS_YN) {
            if (input.equalsIgnoreCase("yes")) {
                state = State.UPD_YEARS_VALUE;
                return "Enter number of years:";
            }
            if (input.equalsIgnoreCase("no")) {
                close = true;
                state = State.FINISH;
                return "Thanks. Your information has been updated.";
            }
            return "Please answer yes or no.\nDo you want to update your years of study? (yes/no)";
        }

        if (state == State.UPD_YEARS_VALUE) {
            Integer years = parseInt(input);
            if (years == null || years < 0) return "Enter number of years:";
            currentClient.setYearsAtRuppin(years);

            close = true;
            state = State.FINISH;
            return "Years of study updated successfully.\nThanks. Your information has been updated.";
        }

        close = true;
        return "Bye.";
    }

    private Integer parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return null; }
    }

    @Override
    public boolean shouldClose() {
        return close;
    }
}
