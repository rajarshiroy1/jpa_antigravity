package com.hibernate.jpa.pk;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
interface IdentityRepository extends JpaRepository<IdentityEntity, Long> {
}

@Repository
interface SequenceRepository extends JpaRepository<SequenceEntity, Long> {
}

@Repository
interface TableRepository extends JpaRepository<TableEntity, Long> {
}

@Repository
interface UuidRepository extends JpaRepository<UuidEntity, UUID> {
}

@Repository
interface CompositeIdClassRepository extends JpaRepository<CompositeIdClassEntity, OrderIdClass> {
}

@Repository
interface CompositeEmbeddedIdRepository extends JpaRepository<CompositeEmbeddedIdEntity, OrderEmbeddedId> {
}
