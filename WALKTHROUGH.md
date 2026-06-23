# AI Labeling System (Scale AI Style) - Walkthrough

This system implements a high-quality data labeling pipeline using a **Weighted Consensus Algorithm**. It ensures data accuracy by aggregating responses from multiple human (or AI) workers and weighting their input based on their historical performance (Reputation Score).

## Core Components

### 1. Data Models (`com.example.tiplus.model.ai`)
- **Worker**: Represents a labeler. It tracks their `reputationScore` (starting at 1.0) and `completedTasks`.
- **LabelingTask**: The unit of work (e.g., "Is this an image of a cat?"). Tracks the `consensusResult` and `status`.
- **Annotation**: A specific label submitted by a worker for a specific task.

### 2. Consensus Algorithm (`ConsensusService.java`)
The heart of the system is the weighted majority vote. Instead of a simple "most votes win", it calculates:
$$ \text{Score}(L) = \sum_{i \in \text{Workers who chose } L} \text{Reputation}_i $$
The label $L$ with the highest total weight is selected as the winner.

#### Quality Control (Reputation System)
- **Reward**: If a worker's label matches the final consensus, their reputation score increases by `0.05` (capped at `2.0`).
- **Penalty**: If their label disagrees with the consensus, their reputation score decreases by `0.1` (floor at `0.1`).
- **Idempotency**: Once a task reaches consensus and is marked as `COMPLETED`, no further reputation changes occur for that task.
- **Sybil Protection**: A worker can only submit one annotation per task.

## API Usage Walkthrough

### Step 1: Create Workers
Create a few workers with different profiles.
```bash
curl -X POST http://localhost:8080/api/ai/workers \
     -H "Content-Type: application/json" \
     -d '{"id": "expert_01", "name": "Alice", "reputationScore": 2.0}'

curl -X POST http://localhost:8080/api/ai/workers \
     -H "Content-Type: application/json" \
     -d '{"id": "novice_01", "name": "Bob", "reputationScore": 1.0}'
```

### Step 2: Create a Labeling Task
```bash
curl -X POST http://localhost:8080/api/ai/tasks \
     -H "Content-Type: application/json" \
     -d '{"content": "https://example.com/images/cat_01.jpg", "taskType": "IMAGE_CLASSIFICATION"}'
```
Assume this returns `{"id": 1, ...}`.

### Step 3: Submit Annotations
The system requires at least 3 annotations to trigger consensus (configurable).

```bash
# Alice (Expert) labels as CAT
curl -X POST "http://localhost:8080/api/ai/tasks/1/annotations?workerId=expert_01&label=CAT"

# Bob (Novice) labels as DOG
curl -X POST "http://localhost:8080/api/ai/tasks/1/annotations?workerId=novice_01&label=DOG"

# Charlie (another Novice) labels as DOG
curl -X POST "http://localhost:8080/api/ai/tasks/1/annotations?workerId=novice_02&label=DOG"
```

### Step 4: Check Consensus
Even though 2 novices voted DOG and 1 expert voted CAT, the expert's weight (2.0) is equal to or greater than the combined weight of the novices (1.0 + 1.0). In our implementation, the first one hitting the max weight or a tie-break logic applies.

```bash
curl http://localhost:8080/api/ai/tasks/1
```

## Testing
The algorithm is verified via JUnit tests in `ConsensusServiceTest.java`. It covers:
1. Majority vote success.
2. Weighted consensus where an expert overrides multiple novices.
3. Reputation score increments and decrements.
