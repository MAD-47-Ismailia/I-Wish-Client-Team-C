/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.usecase;

import com.teamc.iwish.client.domain.repository.AuthRepository;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 *
 * @author DAR_MR
 */
public class SignupUseCase {
      private final AuthRepository authRepo;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
            );

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile(
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{8,32}$"
            );

    public SignupUseCase(AuthRepository authRepository) {
        this.authRepo = authRepository;
    }

    public String validate(
            String fullName,
            String userName,
            String email,
            String password) {

        if (fullName == null || fullName.isBlank()) {
            return "Full name is required.";
        }

        if (userName == null || userName.isBlank()) {
            return "Username is required.";
        }

        if (userName.length() > 25 || userName.contains(" ")) {
            return "Username must be at most 25 characters and contain no spaces.";
        }

        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Please enter a valid email address.";
        }

        if (password == null || !PASSWORD_PATTERN.matcher(password).matches()) {
            return "Password must contain 8-32 characters, including uppercase, lowercase, a number, and a special character.";
        }

        if (authRepo.isEmailTaken(email.trim())) {
            return "Email already exists. Please enter another email.";
        }

        if (authRepo.isUsernameTaken(userName)) {
            return "Username already exists. Please enter another username.";
        }

        return null;
    }

    public void signup(
            String fullName,
            String userName,
            String email,
            String password) {

        authRepo.signup(fullName, userName, email, password);
    }
}