package com.example.ss8bt2;

import com.example.ss8bt2.entity.Flight;
import com.example.ss8bt2.repository.FlightRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.LocalDateTime;

@SpringBootApplication
@EnableAspectJAutoProxy
public class Ss8Bt2Application {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(Ss8Bt2Application.class, args);

        // Initialize sample data
        FlightRepository flightRepository = context.getBean(FlightRepository.class);

        // Check if data already exists
        if (flightRepository.findByFlightNumber("VN123") == null) {
            // Create sample flights
            Flight flight1 = new Flight("VN123", LocalDateTime.now().plusHours(48), 100);
            Flight flight2 = new Flight("VN456", LocalDateTime.now().plusHours(72), 150);
            Flight flight3 = new Flight("VN789", LocalDateTime.now().plusHours(6), 50); // This one is close to departure

            flightRepository.save(flight1);
            flightRepository.save(flight2);
            flightRepository.save(flight3);

            System.out.println("Sample flights created successfully!");
        }
    }
}
