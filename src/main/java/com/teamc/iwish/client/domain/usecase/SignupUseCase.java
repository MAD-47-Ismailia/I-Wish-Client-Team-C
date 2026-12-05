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

    public SignupUseCase(AuthRepository authRepository) {         //constructor
        this.authRepo= authRepository;
    
    }  
    
  public  boolean  execute( String fullName,String userName,String email,String password){       // to validate  logic of the process that passed from controller
  
      Pattern emailPattern = Pattern.compile( "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
      Matcher emailMatcher=emailPattern.matcher(email);
      Pattern passwordPattern = Pattern.compile(  "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{8,32}$");
      Matcher passwordMatcher=passwordPattern.matcher(password);
      if (fullName ==null||fullName.isBlank()) return false;
      if(userName==null||userName.length()>25|| userName.isBlank()||userName.contains(" "))return false;
      if (!emailMatcher.matches()) return false ;
      if (!passwordMatcher.matches()) return false;
      
      if (authRepo.isEmailTaken(email))    return false;
           
        

       if (authRepo.isUsernameTaken(userName))   return false;
      
      authRepo.signup(fullName, userName, email, password);
      return true;
  }
}
