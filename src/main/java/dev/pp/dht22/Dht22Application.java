package dev.pp.dht22;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
@SpringBootApplication
@EnableScheduling
public class Dht22Application {
    public static void main(String[] args) {
        SpringApplication.run(Dht22Application.class, args);
        System.out.println("Springboot is runnig");
    }
}