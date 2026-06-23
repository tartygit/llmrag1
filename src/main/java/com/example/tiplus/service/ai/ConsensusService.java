package com.example.tiplus.service.ai;

import com.example.tiplus.model.ai.Annotation;
import com.example.tiplus.model.ai.LabelingTask;
import com.example.tiplus.model.ai.Worker;
import com.example.tiplus.repository.ai.AnnotationRepository;
import com.example.tiplus.repository.ai.LabelingTaskRepository;
import com.example.tiplus.repository.ai.WorkerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConsensusService {

    private final LabelingTaskRepository taskRepository;
    private final AnnotationRepository annotationRepository;
    private final WorkerRepository workerRepository;

    @Autowired
    public ConsensusService(LabelingTaskRepository taskRepository,
                            AnnotationRepository annotationRepository,
                            WorkerRepository workerRepository) {
        this.taskRepository = taskRepository;
        this.annotationRepository = annotationRepository;
        this.workerRepository = workerRepository;
    }

    @Transactional
    public void processConsensus(Long taskId) {
        LabelingTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if ("COMPLETED".equals(task.getStatus())) {
            return;
        }

        List<Annotation> annotations = annotationRepository.findByTask(task);

        if (annotations.size() < 3) {
            // Need at least 3 annotations to reach a meaningful consensus in this simple model
            return;
        }

        // Weighted majority vote based on worker reputation
        Map<String, Double> weightedVotes = new HashMap<>();
        for (Annotation annotation : annotations) {
            String label = annotation.getLabel();
            double weight = annotation.getWorker().getReputationScore();
            weightedVotes.put(label, weightedVotes.getOrDefault(label, 0.0) + weight);
        }

        String winner = null;
        double maxWeight = -1.0;

        for (Map.Entry<String, Double> entry : weightedVotes.entrySet()) {
            if (entry.getValue() > maxWeight) {
                maxWeight = entry.getValue();
                winner = entry.getKey();
            }
        }

        if (winner != null) {
            task.setConsensusResult(winner);
            task.setStatus("COMPLETED");
            taskRepository.save(task);

            updateWorkerReputations(annotations, winner);
        }
    }

    private void updateWorkerReputations(List<Annotation> annotations, String consensusResult) {
        for (Annotation annotation : annotations) {
            Worker worker = annotation.getWorker();
            worker.setCompletedTasks(worker.getCompletedTasks() + 1);

            if (annotation.getLabel().equals(consensusResult)) {
                // Correct label according to consensus, increase reputation slightly
                worker.setReputationScore(Math.min(2.0, worker.getReputationScore() + 0.05));
            } else {
                // Incorrect label, decrease reputation
                worker.setReputationScore(Math.max(0.1, worker.getReputationScore() - 0.1));
            }
            workerRepository.save(worker);
        }
    }
}
