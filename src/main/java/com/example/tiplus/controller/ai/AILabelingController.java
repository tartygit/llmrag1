package com.example.tiplus.controller.ai;

import com.example.tiplus.model.ai.Annotation;
import com.example.tiplus.model.ai.LabelingTask;
import com.example.tiplus.model.ai.Worker;
import com.example.tiplus.repository.ai.AnnotationRepository;
import com.example.tiplus.repository.ai.LabelingTaskRepository;
import com.example.tiplus.repository.ai.WorkerRepository;
import com.example.tiplus.service.ai.ConsensusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AILabelingController {

    @Autowired
    private LabelingTaskRepository taskRepository;

    @Autowired
    private AnnotationRepository annotationRepository;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private ConsensusService consensusService;

    @PostMapping("/workers")
    public Worker createWorker(@RequestBody Worker worker) {
        return workerRepository.save(worker);
    }

    @PostMapping("/tasks")
    public LabelingTask createTask(@RequestBody LabelingTask task) {
        task.setStatus("PENDING");
        return taskRepository.save(task);
    }

    @PostMapping("/tasks/{taskId}/annotations")
    public Annotation submitAnnotation(@PathVariable Long taskId, @RequestParam String workerId, @RequestParam String label) {
        LabelingTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new RuntimeException("Worker not found"));

        if (annotationRepository.existsByTaskAndWorker(task, worker)) {
            throw new RuntimeException("Worker has already submitted an annotation for this task");
        }

        Annotation annotation = new Annotation();
        annotation.setTask(task);
        annotation.setWorker(worker);
        annotation.setLabel(label);

        Annotation savedAnnotation = annotationRepository.save(annotation);

        // After each submission, we try to see if we reached consensus
        consensusService.processConsensus(taskId);

        return savedAnnotation;
    }

    @GetMapping("/tasks/{taskId}")
    public LabelingTask getTask(@PathVariable Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    @GetMapping("/workers/{workerId}")
    public Worker getWorker(@PathVariable String workerId) {
        return workerRepository.findById(workerId)
                .orElseThrow(() -> new RuntimeException("Worker not found"));
    }
}
