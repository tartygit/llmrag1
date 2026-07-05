package com.example.tiplus.model.ai;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "AI_WORKERS")
@Data
public class Worker {
    @Id
    private String id;
    private String name;
    private double reputationScore = 1.0; // Initial score
    private int completedTasks = 0;
}
