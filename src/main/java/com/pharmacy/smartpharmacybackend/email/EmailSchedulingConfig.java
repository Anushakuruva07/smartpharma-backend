
package com.pharmacy.smartpharmacybackend.email;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(
    prefix = "smartpharma.email",
    name = "alerts.enabled",
    havingValue = "true"
)
public class EmailSchedulingConfig {

}

