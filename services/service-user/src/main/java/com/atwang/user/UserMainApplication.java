package com.atwang.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = {"com.atwang.user", "com.atwang.product"})
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaRepositories(basePackages = {"com.atwang.user.repository"})
@EntityScan(basePackages = {"com.atwang.product.bean", "com.atwang.user.bean"})
public class UserMainApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserMainApplication.class, args);
    }
}