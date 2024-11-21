package de.techfak.se.jrossmanith;

/**
 * class for exception
 */
public class CorruptedMapException extends RuntimeException {
    /**
     * exception for corrupted map
     * @param message message
     */
    public CorruptedMapException(String message) {
        super(message);
    }
}
