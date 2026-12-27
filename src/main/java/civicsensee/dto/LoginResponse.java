package civicsensee.dto;

public class LoginResponse {

    private String message;
    private boolean success;
    private Long userId;
    private String fullName;

    public LoginResponse() {
    }

    public LoginResponse(String message, boolean success, Long userId, String fullName) {
        this.message = message;
        this.success = success;
        this.userId = userId;
        this.fullName = fullName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
