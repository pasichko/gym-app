package com.epam.trainerworkload.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "trainer_workload_summaries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(name = "idx_first_last_name",
                def = "{'trainerFirstName': 1, 'trainerLastName': 1}",
                unique = false)
public class TrainerWorkload {
    @Id
    private String id;
    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private Boolean trainerStatus;
    private List<YearSummary> years = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class YearSummary {
        private int year;
        private List<MonthSummary> months = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthSummary {
        private int month;
        private long totalDuration;
    }
}