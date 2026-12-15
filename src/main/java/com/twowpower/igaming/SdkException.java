package com.twowpower.igaming;

/** Base failure for client operations. Messages omit request and response data. */
public abstract class SdkException extends RuntimeException {
    private SdkException(String message) { super(message); }

    /** Invalid configuration or request. */
    public static final class Input extends SdkException {
        Input() { super("Invalid SDK input"); }
    }
    /** Invalid response metadata, size or content. */
    public static final class Response extends SdkException {
        Response() { super("Invalid API response"); }
    }
    /** Connection, protocol or interruption failure. */
    public static final class Network extends SdkException {
        Network() { super("Network operation failed"); }
    }
    /** Network deadline exceeded. */
    public static final class Timeout extends SdkException {
        Timeout() { super("Network deadline exceeded"); }
    }
    /** Unexpected HTTP status, including redirects. */
    public static final class Http extends SdkException {
        /** HTTP response status. */
        private final int status;
        Http(int status) {
            super("HTTP " + status);
            this.status = status;
        }
        /** @return HTTP status code */
        public int status() { return status; }
    }
}
