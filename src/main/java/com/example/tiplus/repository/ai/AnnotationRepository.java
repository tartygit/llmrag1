package com.example.tiplus.repository.ai;

import com.example.tiplus.model.ai.Annotation;
import com.example.tiplus.model.ai.LabelingTask;
import com.example.tiplus.model.ai.Worker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnnotationRepository extends JpaRepository<Annotation, Long> {
    List<Annotation> findByTask(LabelingTask task);
    boolean existsByTaskAndWorker(LabelingTask task, Worker worker);
}
