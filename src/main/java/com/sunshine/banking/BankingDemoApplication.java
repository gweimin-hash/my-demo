package com.sunshine.banking;

import com.sunshine.banking.entities.Customer;
import com.sunshine.banking.repositories.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class }  )
public class BankingDemoApplication {
    private static final Logger logger = LoggerFactory.getLogger(BankingDemoApplication.class);
	public static void main(String[] args) {
		SpringApplication.run(BankingDemoApplication.class, args);
	}

    @Bean
    public CommandLineRunner demo(CustomerRepository repository, PasswordEncoder passwordEncoder) {
        return (args) -> {
            // save a few customers
            repository.save(Customer.builder().firstName("Jack1").lastName("Bauer").email("user1@testbanking.com").password(passwordEncoder.encode("password")).build());
            repository.save(Customer.builder().firstName("Jack2").lastName("Bauer").email("user2@testbanking.com").password(passwordEncoder.encode("password")).build());
            repository.save(Customer.builder().firstName("Jack3").lastName("Bauer").email("user3@testbanking.com").password(passwordEncoder.encode("password")).build());

            // fetch all customers
            logger.info("Customers found with findAll():");
            logger.info("-------------------------------");
            repository.findAll().forEach(customer -> {
                logger.info(customer.toString());
            });
            logger.info("");

            // fetch an individual customer by ID
            Optional<Customer> customer = repository.findById(1L);
            logger.info("Customer found with findById(1L):");
            logger.info("--------------------------------");
            logger.info(customer.isPresent() ? customer.get().toString() : "not found!");
            logger.info("");

            // fetch customers by last name
            logger.info("Customer found with findByLastName('Bauer'):");
            logger.info("--------------------------------------------");
            repository.findByLastName("Bauer").forEach(bauer -> {
                logger.info(bauer.toString());
            });
            logger.info("");
        };
    }
}
