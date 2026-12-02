package com.zeldev.delivery_service.config;

import com.zeldev.delivery_service.entity.CourierEntity;
import com.zeldev.delivery_service.repository.CourierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

@Configuration
@RequiredArgsConstructor
public class CourierDataInitializer {
    private final CourierRepository courierRepository;

    @Bean
    CommandLineRunner seedCouriers() {
        return args -> {
            if (courierRepository.count() != 0) return;

            List<CourierEntity> couriers = IntStream.range(0, 15)
                    .mapToObj(index -> CourierEntity.builder()
                            .userId(UUID.randomUUID().toString())
                            .available(true)
                            .build())
                    .toList();

            courierRepository.saveAll(couriers);
        };
    }
}
