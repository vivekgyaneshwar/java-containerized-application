package wealthmanagement.client;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A client with this email already exists: " + email);
    }
}
