package com.atwang.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = {"com.atwang.auth"})
@EnableFeignClients
@EnableJpaRepositories(basePackages = {"com.atwang.auth.repository"})
@EntityScan(basePackages = {"com.atwang.user.bean"})
public class AuthMainApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthMainApplication.class, args);
    }
}
