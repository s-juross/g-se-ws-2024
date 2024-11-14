package de.techfak.se.jrossmanith;

import android.content.Intent;

public class NoMapSelectedException extends RuntimeException {
    public NoMapSelectedException(String message) {
        super(message);
    }
}
