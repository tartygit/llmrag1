package com.example.tiplus.repository.ai;

import com.example.tiplus.model.ai.LabelingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabelingTaskRepository extends JpaRepository<LabelingTask, Long> {
}
