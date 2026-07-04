package com.hibernate.jpa.pk;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PrimaryKeyDemoRunner implements CommandLineRunner {

    @Autowired
    private IdentityRepository identityRepository;

    @Autowired
    private SequenceRepository sequenceRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private UuidRepository uuidRepository;

    @Autowired
    private CompositeIdClassRepository compositeIdClassRepository;

    @Autowired
    private CompositeEmbeddedIdRepository compositeEmbeddedIdRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n============================================================");
        System.out.println("     STARTING PRIMARY KEY MAPPING STRATEGIES DEMO");
        System.out.println("============================================================\n");

        // 1. IDENTITY STRATEGY DEMO
        System.out.println(">>> 1. IDENTITY GENERATION STRATEGY <<<");
        System.out.println("---------------------------------------");
        IdentityEntity identityEntity = new IdentityEntity("Identity Item");
        System.out.println("[Identity] Entity state before save (ID): " + identityEntity.getId());
        
        // Save the entity
        identityEntity = identityRepository.save(identityEntity);
        System.out.println("[Identity] Entity state after save (ID): " + identityEntity.getId());
        System.out.println("[Identity] NOTE: Notice in the logs that Hibernate executes the INSERT statement");
        System.out.println("[Identity] IMMEDIATELY. This is because it must retrieve the auto-incremented ID");
        System.out.println("[Identity] from the database to populate the persistence context.");
        System.out.println();

        // 2. SEQUENCE STRATEGY DEMO
        System.out.println(">>> 2. SEQUENCE GENERATION STRATEGY <<<");
        System.out.println("---------------------------------------");
        SequenceEntity sequenceEntity1 = new SequenceEntity("Sequence Item 1");
        SequenceEntity sequenceEntity2 = new SequenceEntity("Sequence Item 2");
        System.out.println("[Sequence] Entity 1 state before save (ID): " + sequenceEntity1.getId());
        
        sequenceEntity1 = sequenceRepository.save(sequenceEntity1);
        sequenceEntity2 = sequenceRepository.save(sequenceEntity2);
        System.out.println("[Sequence] Entity 1 state after save (ID): " + sequenceEntity1.getId());
        System.out.println("[Sequence] Entity 2 state after save (ID): " + sequenceEntity2.getId());
        System.out.println("[Sequence] NOTE: Look for the sequence select/increment statements in the console.");
        System.out.println("[Sequence] With sequence generators, Hibernate can request a block of IDs in advance");
        System.out.println("[Sequence] and batch the actual inserts later (supporting batch insert optimization).");
        System.out.println();

        // 3. TABLE STRATEGY DEMO
        System.out.println(">>> 3. TABLE GENERATION STRATEGY <<<");
        System.out.println("------------------------------------");
        TableEntity tableEntity = new TableEntity("Table Item");
        System.out.println("[Table] Entity state before save (ID): " + tableEntity.getId());
        
        tableEntity = tableRepository.save(tableEntity);
        System.out.println("[Table] Entity state after save (ID): " + tableEntity.getId());
        System.out.println("[Table] NOTE: Hibernate reads from and updates the sequence helper table.");
        System.out.println("[Table] This requires separate database select and update operations for ID generation,");
        System.out.println("[Table] making it highly inefficient under concurrent loads.");
        System.out.println();

        // 4. UUID STRATEGY DEMO
        System.out.println(">>> 4. UUID GENERATION STRATEGY <<<");
        System.out.println("------------------------------------");
        UuidEntity uuidEntity = new UuidEntity("UUID Item");
        System.out.println("[UUID] Entity state before save (ID): " + uuidEntity.getId());
        
        uuidEntity = uuidRepository.save(uuidEntity);
        System.out.println("[UUID] Entity state after save (ID): " + uuidEntity.getId());
        System.out.println("[UUID] NOTE: The UUID is generated inside the JVM BEFORE Hibernate even executes the INSERT.");
        System.out.println("[UUID] This completely eliminates database roundtrips for ID generation.");
        System.out.println();

        // 5. COMPOSITE KEY - @IdClass DEMO
        System.out.println(">>> 5. COMPOSITE KEY VIA @IdClass <<<");
        System.out.println("--------------------------------------");
        CompositeIdClassEntity idClassEntity = new CompositeIdClassEntity(101L, 2001L, "Alice Miller", 250.0);
        compositeIdClassRepository.save(idClassEntity);
        
        // Find using IdClass
        OrderIdClass key = new OrderIdClass(101L, 2001L);
        CompositeIdClassEntity foundIdClassEntity = compositeIdClassRepository.findById(key).orElse(null);
        System.out.println("[IdClass] Saved and retrieved entity with composite key (IdClass):");
        if (foundIdClassEntity != null) {
            System.out.println("   Customer: " + foundIdClassEntity.getCustomerName() + 
                               ", Dept ID: " + foundIdClassEntity.getDepartmentId() + 
                               ", Order No: " + foundIdClassEntity.getOrderNumber());
        }
        System.out.println();

        // 6. COMPOSITE KEY - @EmbeddedId DEMO
        System.out.println(">>> 6. COMPOSITE KEY VIA @EmbeddedId <<<");
        System.out.println("-----------------------------------------");
        OrderEmbeddedId embeddedKey = new OrderEmbeddedId(102L, 3002L);
        CompositeEmbeddedIdEntity embeddedIdEntity = new CompositeEmbeddedIdEntity(embeddedKey, "Bob Smith", 450.0);
        compositeEmbeddedIdRepository.save(embeddedIdEntity);
        
        // Find using EmbeddedId
        CompositeEmbeddedIdEntity foundEmbeddedIdEntity = compositeEmbeddedIdRepository.findById(embeddedKey).orElse(null);
        System.out.println("[EmbeddedId] Saved and retrieved entity with composite key (EmbeddedId):");
        if (foundEmbeddedIdEntity != null) {
            System.out.println("   Customer: " + foundEmbeddedIdEntity.getCustomerName() + 
                               ", Dept ID: " + foundEmbeddedIdEntity.getId().getDepartmentId() + 
                               ", Order No: " + foundEmbeddedIdEntity.getId().getOrderNumber());
        }
        System.out.println();

        System.out.println("============================================================");
        System.out.println("     PRIMARY KEY MAPPING STRATEGIES DEMO COMPLETED");
        System.out.println("============================================================\n");
    }
}
