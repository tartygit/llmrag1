package com.example.tiplus.service.ai;

import com.example.tiplus.model.ai.Annotation;
import com.example.tiplus.model.ai.LabelingTask;
import com.example.tiplus.model.ai.Worker;
import com.example.tiplus.repository.ai.AnnotationRepository;
import com.example.tiplus.repository.ai.LabelingTaskRepository;
import com.example.tiplus.repository.ai.WorkerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConsensusServiceTest {

    @Mock
    private LabelingTaskRepository taskRepository;
    @Mock
    private AnnotationRepository annotationRepository;
    @Mock
    private WorkerRepository workerRepository;

    @InjectMocks
    private ConsensusService consensusService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testConsensusReachedWithMajority() {
        LabelingTask task = new LabelingTask();
        task.setId(1L);
        task.setStatus("PENDING");

        Worker w1 = new Worker(); w1.setId("w1"); w1.setReputationScore(1.0);
        Worker w2 = new Worker(); w2.setId("w2"); w2.setReputationScore(1.0);
        Worker w3 = new Worker(); w3.setId("w3"); w3.setReputationScore(1.0);

        Annotation a1 = new Annotation(); a1.setWorker(w1); a1.setLabel("CAT"); a1.setTask(task);
        Annotation a2 = new Annotation(); a2.setWorker(w2); a2.setLabel("CAT"); a2.setTask(task);
        Annotation a3 = new Annotation(); a3.setWorker(w3); a3.setLabel("DOG"); a3.setTask(task);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(annotationRepository.findByTask(task)).thenReturn(Arrays.asList(a1, a2, a3));

        consensusService.processConsensus(1L);

        assertEquals("CAT", task.getConsensusResult());
        assertEquals("COMPLETED", task.getStatus());
        verify(taskRepository).save(task);

        // Verify reputation updates
        assertTrue(w1.getReputationScore() > 1.0);
        assertTrue(w2.getReputationScore() > 1.0);
        assertTrue(w3.getReputationScore() < 1.0);
    }

    @Test
    void testConsensusNotReachedWhenFewAnnotations() {
        LabelingTask task = new LabelingTask();
        task.setId(1L);

        Annotation a1 = new Annotation();
        Annotation a2 = new Annotation();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(annotationRepository.findByTask(task)).thenReturn(Arrays.asList(a1, a2));

        consensusService.processConsensus(1L);

        assertNull(task.getConsensusResult());
        verify(taskRepository, never()).save(any());
    }

    @Test
    void testWeightedConsensus() {
        LabelingTask task = new LabelingTask();
        task.setId(1L);

        Worker expert = new Worker(); expert.setId("expert"); expert.setReputationScore(2.0);
        Worker novice1 = new Worker(); novice1.setId("n1"); novice1.setReputationScore(0.5);
        Worker novice2 = new Worker(); novice2.setId("n2"); novice2.setReputationScore(0.5);

        Annotation a1 = new Annotation(); a1.setWorker(expert); a1.setLabel("DOG"); a1.setTask(task);
        Annotation a2 = new Annotation(); a2.setWorker(novice1); a2.setLabel("CAT"); a2.setTask(task);
        Annotation a3 = new Annotation(); a3.setWorker(novice2); a3.setLabel("CAT"); a3.setTask(task);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(annotationRepository.findByTask(task)).thenReturn(Arrays.asList(a1, a2, a3));

        consensusService.processConsensus(1L);

        // Expert's vote (2.0) equals sum of novices' votes (0.5+0.5=1.0). DOG should win.
        assertEquals("DOG", task.getConsensusResult());
    }

    @Test
    void testConsensusIdempotency() {
        LabelingTask task = new LabelingTask();
        task.setId(1L);
        task.setStatus("COMPLETED");
        task.setConsensusResult("CAT");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        consensusService.processConsensus(1L);

        // Should return early and not call annotationRepository or save task again
        verify(annotationRepository, never()).findByTask(any());
        verify(taskRepository, never()).save(any());
    }
}
