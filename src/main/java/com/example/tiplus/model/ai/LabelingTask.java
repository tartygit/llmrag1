package com.example.tiplus.model.ai;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "AI_LABELING_TASKS")
@Data
public class LabelingTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content; // The data to be labeled (e.g., an image URL or text)
    private String taskType; // e.g., "IMAGE_CLASSIFICATION", "TEXT_SENTIMENT"
    private String status; // "PENDING", "COMPLETED"
    private String consensusResult;
    private LocalDateTime createdAt = LocalDateTime.now();
}
