package com.epam.gymapp.client;

import com.epam.gymapp.dto.WorkloadRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "trainer-workload", url = "http://localhost:8082")  // имя сервиса из Eureka
public interface TrainerWorkloadClient {

    @PostMapping("/api/workload")
    void sendWorkload(@RequestBody WorkloadRequest request,
                      @RequestHeader("Authorization") String bearerToken);

    @DeleteMapping("/api/workload/{id}")
    void deleteWorkload(@PathVariable Long id,
                        @RequestHeader("Authorization") String bearerToken);
}
