package io.github.mrmtd.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HybridRagApplication {
    public static void main(String[] args) {
        SpringApplication.run(HybridRagApplication.class, args);
    }
}
