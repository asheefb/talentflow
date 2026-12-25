package com.asheef.talentflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TalentFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(TalentFlowApplication.class, args);
    }

}
