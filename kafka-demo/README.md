# Apache Kafka & Kafka Streams - Interview Study Guide & Flashcards

This repository contains a functional Java project demonstrating **Spring Boot Kafka Producer/Consumer APIs**, **Kafka Streams Processing**, and **Dead Letter Topic (DLT) Exception Handling**.

It includes theoretical review materials styled as **Interview Flashcards** covering internals (ZooKeeper vs. KRaft, rebalancing, and election algorithms).

---

## 📇 Part 1: Apache Kafka Architecture & Internals Flashcards

### Flashcard 1: ZooKeeper vs. KRaft (Metadata Management)
*   **Question:** How does metadata management differ between ZooKeeper mode and KRaft mode? Why was KRaft introduced?
*   **Answer:**
    *   **ZooKeeper Mode:** The metadata state of the cluster (topics, partitions, replicas, ACLs) is stored in ZooKeeper. One of the brokers is elected as the **Kafka Controller** to write to ZooKeeper and propagate updates to other brokers. 
        *   *Limitations:* Slow metadata changes, controller bottleneck (especially with >100,000 partitions), and dual-system split-brain risks.
    *   **KRaft Mode (Kafka Raft Metadata Mode):** Replaces ZooKeeper by running an event-driven consensus protocol (based on Raft) directly inside the Kafka cluster.
        *   Metadata is stored as a partitioned, replicated commit log called the **metadata topic** (`@metadata`).
        *   Instead of a single active controller fetching data from ZooKeeper, a dedicated quorum of brokers acts as **Controllers**. They elect a leader to read/write the metadata log.
        *   Other brokers read this log to get metadata changes instantly, allowing Kafka to scale to millions of partitions with near-instant controller failover.

---

### Flashcard 2: KRaft Controller Election (Raft Algorithm)
*   **Question:** How does leader election work inside a KRaft Quorum? How does it prevent split-brain issues?
*   **Answer:**
    *   **State Machine:** Each controller node in the quorum is in one of three states: **Leader**, **Follower**, or **Candidate**.
    *   **Elections:** KRaft uses **Terms** (monotonically increasing epoch numbers).
        1. When a follower stops receiving heartbeats from the Leader, its election timer expires.
        2. It transitions to **Candidate**, increments the term, votes for itself, and broadcasts a `RequestVote` RPC.
        3. Other controllers vote for the candidate if its log is at least as up-to-date as theirs and they haven't voted in that term yet.
        4. If a candidate receives votes from a **majority (quorum)** of the nodes (e.g., 2 out of 3, or 3 out of 5), it becomes the new Leader.
    *   **Split-Brain Prevention:** 
        *   Only one leader can exist per term because a node can cast only one vote per term, and a leader must win a strict majority of votes.
        *   If two candidates start an election simultaneously and split the votes, the term ends in a draw, the election timer expires, and a new term begins.

---

### Flashcard 3: Consumer Group Rebalancing Protocols
*   **Question:** What is partition rebalancing? Compare **Eager Rebalancing** with **Incremental Cooperative Rebalancing**.
*   **Answer:**
    *   **Rebalancing:** Triggered when a consumer joins/leaves the group, or topic partitions change, to redistribute partitions among consumers.
    *   **Eager Protocol (Stop-the-World):**
        *   All consumers revoke their assigned partitions, stop consuming messages, and rejoin the consumer group.
        *   The Group Coordinator assigns partitions, and consumers resume processing.
        *   *Drawback:* High latency. The entire group is paused during rebalancing.
    *   **Incremental Cooperative Protocol:**
        *   Instead of revoking all partitions, the group coordinator calculates the differences.
        *   Only the partitions that need to be relocated from one consumer to another are revoked and reassigned.
        *   Consumers that do not lose partitions continue processing messages uninterrupted.
        *   *Benefit:* Avoids "stop-the-world" pauses, greatly reducing partition lag during deployments or scaling.
    *   **Static Membership:** By setting `group.instance.id`, a consumer can leave and rejoin the group (e.g., during a quick restart) without triggering a rebalance.

---

### Flashcard 4: Delivery Semantics & Exactly-Once Semantics (EOS)
*   **Question:** What are the different message delivery guarantees in Kafka, and how does Exactly-Once Semantics (EOS) work?
*   **Answer:**
    1.  **At-Most-Once:** Messages may be lost but are never redelivered. (Offsets committed before processing).
    2.  **At-Least-Once:** Messages are never lost but may be duplicated. (Offsets committed after processing).
    3.  **Exactly-Once Semantics (EOS):** Messages are processed exactly once, ensuring no loss and no duplicates.
        *   **Idempotent Producer:** Prevents duplicate writes from network retries. Achieved by assigning a unique Producer ID (PID) and sequence numbers to messages. The broker discards any message with a sequence number it has already stored.
        *   **Transactional API:** Enables atomic writes across multiple partitions and topics. Uses a **Transaction Coordinator** and a `__transaction_state` topic. Write operations are written to the database/topic along with a commit marker. Consumers set their `isolation.level=read_committed` to read only committed transactions.

---

## 📇 Part 2: Kafka Exception Handling & Streams Flashcards

### Flashcard 5: Dead Letter Topic (DLT) Exception Handling
*   **Question:** How does Spring Kafka's DLT recovery mechanism work under the hood? What are its pros and cons?
*   **Answer:**
    *   **Mechanism:** When a listener throws an exception, Spring's `DefaultErrorHandler` intercepts it. It retries according to the `BackOff` configuration.
    *   If retries are exhausted, the `DeadLetterPublishingRecoverer` publishes the record to a DLT topic (by default, `<original-topic-name>.DLT`).
    *   It adds diagnostic headers (e.g., `exception_message`, `exception_stacktrace`, `original_topic`, `original_partition`, `original_offset`) to the record.
    *   **Pros:** Non-blocking error handling. The consumer can continue reading subsequent messages on the main topic without getting stuck on a single corrupt message (poison pill).
    *   **Cons:** Out-of-order processing. Because the failed message is redirected to a separate topic for later processing, later messages will be processed before the failed message is resolved.

---

### Flashcard 6: Kafka Streams - KStream vs. KTable vs. GlobalKTable
*   **Question:** Explain the difference between KStream, KTable, and GlobalKTable.
*   **Answer:**
    *   **KStream (Fact Stream):** Represents an append-only stream of key-value records. Every incoming record is treated as an independent event (e.g., order transactions, click events).
    *   **KTable (Changelog / State Stream):** Represents the latest state of a dataset. Incoming records with the same key overwrite the previous record (like a primary key upsert in a database table).
    *   **GlobalKTable:** Similar to a KTable, but instead of partitioning the data across stream instances, the entire dataset is populated locally on *every* instance. 
        *   *Use case:* Great for joining a partitioned KStream (e.g., orders) with static lookup data (e.g., user profiles or product catalogs) without requiring co-partitioning.

---

## 🛠️ Part 3: Demo Project Reference Map

The accompanying codebase implements these concepts:

### 1. Topic & DLQ Configuration
*   [KafkaConfig.java](file:///c:/Users/rajar/Downloads/jpa/kafka-demo/src/main/java/com/demo/kafka/config/KafkaConfig.java): Sets up `orders` and `processed-orders` topics, and builds a `DefaultErrorHandler` with a 2-retry `FixedBackOff` that forwards exhausted failures to `orders.DLT`.

### 2. Message Producers & Consumers
*   [OrderProducer.java](file:///c:/Users/rajar/Downloads/jpa/kafka-demo/src/main/java/com/demo/kafka/producer/OrderProducer.java): Demonstrates sending messages asynchronously using `CompletableFuture` callbacks.
*   [OrderConsumer.java](file:///c:/Users/rajar/Downloads/jpa/kafka-demo/src/main/java/com/demo/kafka/consumer/OrderConsumer.java): Listens to `orders` and simulates failures (poison pill) if a product matches "invalid-item".
*   [DltConsumer.java](file:///c:/Users/rajar/Downloads/jpa/kafka-demo/src/main/java/com/demo/kafka/consumer/DltConsumer.java): Consumes from `orders.DLT` and reads diagnostic exception headers injected by Spring Kafka.

### 3. Kafka Streams Pipeline
*   [OrderProcessingStreams.java](file:///c:/Users/rajar/Downloads/jpa/kafka-demo/src/main/java/com/demo/kafka/streams/OrderProcessingStreams.java): Configures an active `KStream` topology that:
    1. Consumes from `orders`.
    2. Filters out low-value orders (< $10.0).
    3. Maps values to status "PROCESSED".
    4. Routes the results to `processed-orders`.

---

## 🏃 Execution & Automated Tests

The project is fully integrated with **Embedded Kafka**. You can execute the test suite (which sets up an in-memory broker, streams topology, and DLT routing) using:

```bash
mvn clean test
```
