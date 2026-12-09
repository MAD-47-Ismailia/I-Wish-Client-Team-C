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

    public SignupUseCase(AuthRepository authRepository) {         
        this.authRepo= authRepository;
    
    }  
    
public boolean execute(String fullName, String userName, String email, String password) {

    String errorMessage = null;

    if (!isFullNameValid(fullName)) {
        errorMessage = "Invalid Full Name";
        return false;
    }

    if (!isUserNameValid(userName)) {
        errorMessage = "Invalid Username";
        return false;
    }

    if (!isEmailValid(email)) {
        errorMessage = "Invalid Email";
        return false;
    }

    if (!isPssswordValid(password)) {
        errorMessage = "Invalid Password";
        return false;
    }

    if (authRepo.isEmailTaken(email)) {
        errorMessage = "Email already exists. Please enter another email.";
        return false;
    }

    if (authRepo.isUsernameTaken(userName)) {
        errorMessage = "Username already exists. Please enter another username.";
        return false;
    }

    return true;
}


public void signup(String fullName, String userName, String email, String password) {
    authRepo.signup(fullName, userName, email, password);
        
}
    private boolean isFullNameValid(String fullName) {
        System.out.println(fullName + " fullname");
    return fullName != null && !fullName.isBlank();
}

    private boolean isUserNameValid(String userName) {
        System.out.println(userName + " username");
    return userName != null && !userName.isBlank()&& userName.length() <= 25 && !userName.contains(" ");
}
    private boolean isEmailValid(String email) {
    if (email == null) return false;
    Pattern emailPattern = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    Matcher emailMatcher = emailPattern.matcher(email);
        System.out.println(email + " email");
    return emailMatcher.matches();
}

    private boolean isPssswordValid(String password) {
    if (password == null) return false;
    Pattern passwordPattern = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{8,32}$");
    Matcher passwordMatcher = passwordPattern.matcher(password);
        System.out.println(password + " password");
    return passwordMatcher.matches();
}
}
