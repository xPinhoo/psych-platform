package com.psychplatform.auth;

/** Thrown for BOTH unknown email and wrong password, so the API never reveals which emails exist. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
