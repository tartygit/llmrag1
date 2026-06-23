package com.example.tiplus.model.ai;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "AI_ANNOTATIONS")
@Data
public class Annotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id")
    private LabelingTask task;

    @ManyToOne
    @JoinColumn(name = "worker_id")
    private Worker worker;

    private String label; // The worker's response
    private LocalDateTime submittedAt = LocalDateTime.now();
}
