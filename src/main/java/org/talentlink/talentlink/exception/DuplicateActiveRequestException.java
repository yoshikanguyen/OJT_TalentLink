package org.talentlink.talentlink.exception;

public class DuplicateActiveRequestException extends RuntimeException {

    public DuplicateActiveRequestException(String message) {
        super(message);
    }
}