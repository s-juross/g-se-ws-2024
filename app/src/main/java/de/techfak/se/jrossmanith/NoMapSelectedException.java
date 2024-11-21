package de.techfak.se.jrossmanith;

import android.content.Intent;

/**
 * class NoMapSelectedException extends from class RunTimeException
 */
public class NoMapSelectedException extends RuntimeException {
    /**
     * Constructor
     * @param message message
     */
    public NoMapSelectedException(String message) {
        super(message);
    }
}
