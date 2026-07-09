package com.ExamPlatform.ExamPlatform.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ExamPlatform.ExamPlatform.Entity.OtpVerification;
import com.ExamPlatform.ExamPlatform.Repository.OtpVerificationRepository;

@Service
public class AuthService {

    @Autowired
    private OtpVerificationRepository otpVerificationRepo;

    @Autowired
    private JavaMailSender mailSender;

    private SecureRandom random = new SecureRandom();

    @Transactional
    public void generateAndSendOtp(String email) {
      String otp = String.format("%06d",random.nextInt(1000000));

      LocalDateTime expiry = LocalDateTime.now().plusMinutes(15);

      otpVerificationRepo.deleteByEmail(email); 
      OtpVerification verification = new OtpVerification(null,email,otp,expiry);
      otpVerificationRepo.save(verification);

      SimpleMailMessage message = new SimpleMailMessage();
      message.setTo(email);
      message.setSubject("OTP for Email Verification");
      message.setText("Otp will be expiry in 10 minutes. ");
      message.setText("Your OTP is: " + otp);
      mailSender.send(message);

    }

    public boolean verifyOtp(String email, String otp){
        
        Optional<OtpVerification> record = otpVerificationRepo.findByEmailAndOtp(email, otp);
        if (record.isPresent() && record.get().getExpiryTime().isAfter(LocalDateTime.now())) {
            otpVerificationRepo.delete(record.get());   
            return true;
        }
        return false;
    }

     
    


    
}


    
