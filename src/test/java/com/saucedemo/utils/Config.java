package com.saucedemo.utils;

/** Centralised configuration constants. */
public final class Config {

    private Config() {}

    public static final String BASE_URL = "https://www.saucedemo.com";

    /** Standard test user credentials. */
    public static final String STD_USER     = "standard_user";
    public static final String STD_PASSWORD = "secret_sauce";

    /** All valid users and their shared password. */
    public static final String[] VALID_USERS = {
        "standard_user",
        "visual_user",
        "error_user",
        "performance_glitch_user",
        "problem_user"
    };

    /** The locked-out user (produces a specific error). */
    public static final String LOCKED_USER = "locked_out_user";

    /** Expected error messages surfaced by the app. */
    public static final String ERR_WRONG_CREDS   = "Epic sadface: Username and password do not match any user in this service";
    public static final String ERR_USER_REQUIRED  = "Epic sadface: Username is required";
    public static final String ERR_PASS_REQUIRED  = "Epic sadface: Password is required";
    public static final String ERR_LOCKED_OUT     = "Epic sadface: Sorry, this user has been locked out.";
}
