package edu.regis.msds640.logprivacy;

/**
 * Fictional downstream failure used only for the logging study.
 */
public class DownstreamException extends RuntimeException {

    private final int downstreamStatus;

    public DownstreamException(String message, int downstreamStatus) {
        super(message);
        this.downstreamStatus = downstreamStatus;
    }

    public int downstreamStatus() {
        return downstreamStatus;
    }
}
