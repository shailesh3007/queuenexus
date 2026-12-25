package io.queuenexus.shared;

public final class BusinessProblem extends RuntimeException {
    private final int status;
    private final String code;
    private final Integer retryAfterSeconds;

    public BusinessProblem(int status, String code, String detail) {
        this(status, code, detail, null);
    }

    public BusinessProblem(int status, String code, String detail, Integer retryAfterSeconds) {
        super(detail);
        this.status = status;
        this.code = code;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public int status() { return status; }
    public String code() { return code; }
    public Integer retryAfterSeconds() { return retryAfterSeconds; }

    public static BusinessProblem missing() {
        return new BusinessProblem(404, "RESOURCE_NOT_FOUND", "The requested resource is unavailable.");
    }

    public static BusinessProblem forbidden() {
        return new BusinessProblem(403, "ACCESS_DENIED", "Access denied.");
    }

    public static BusinessProblem conflict(String code, String detail) {
        return new BusinessProblem(409, code, detail);
    }

    public static BusinessProblem unavailable() {
        return new BusinessProblem(503, "SERVICE_UNAVAILABLE", "The operation is temporarily unavailable.");
    }
}
