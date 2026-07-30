package com.neeraj.rateguard.exception;

public class MissingClientIdException extends RuntimeException {
    public MissingClientIdException(String message) {
        super(message);
    }
}
