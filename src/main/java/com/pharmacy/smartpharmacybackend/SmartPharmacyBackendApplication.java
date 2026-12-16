//package com.pharmacy.smartpharmacybackend;
//
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//
//@SpringBootApplication
//public class SmartPharmacyBackendApplication {
//
//	public static void main(String[] args) {
//		SpringApplication.run(SmartPharmacyBackendApplication.class, args);
//	}
//
//}


package com.pharmacy.smartpharmacybackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;

import com.pharmacy.smartpharmacybackend.email.EmailService;

@SpringBootApplication
public class SmartPharmacyBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                SmartPharmacyBackendApplication.class, args);
    }

    // Temporary Gmail connection test
    @Bean
    CommandLineRunner temporaryEmailTest(
            EmailService emailService,
            @Value("${smartpharma.email.test.enabled:false}")
            boolean testEnabled,
            @Value("${spring.mail.username}")
            String senderEmail) {

        return args -> {

            if (!testEnabled) {
                return;
            }

            try {
                emailService.sendEmail(
                        senderEmail,
                        "SmartPharma Test Email",
                        "Hello! SmartPharma Gmail configuration "
                        + "is working successfully.");

                System.out.println(
                        "SMARTPHARMA TEST EMAIL SENT SUCCESSFULLY");

            } catch (Exception exception) {

                System.err.println(
                        "SMARTPHARMA TEST EMAIL FAILED");

                exception.printStackTrace();
            }
        };
    }
}
