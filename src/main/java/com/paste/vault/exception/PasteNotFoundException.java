package com.paste.vault.exception;

public class PasteNotFoundException extends RuntimeException {

    public PasteNotFoundException(String id) {
        super("Paste not found: " + id);
    }

    public PasteNotFoundException() {
        super("Paste not found");
    }
}