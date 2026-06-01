package com.simulator;

import com.simulator.repository.SimulatedSystemRepository;
import com.simulator.service.SystemService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimulatorApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedData(SystemService systemService, SimulatedSystemRepository systemRepository) {
        return args -> {
            if (systemRepository.count() == 0) {
                systemService.createSystem("Authentication Service");
                systemService.createSystem("Payment Service");
                systemService.createSystem("Order Service");
            }
        };
    }
}
