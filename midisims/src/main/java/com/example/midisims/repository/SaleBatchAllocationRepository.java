package com.example.midisims.repository;

import com.example.midisims.model.SaleBatchAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleBatchAllocationRepository
        extends JpaRepository<SaleBatchAllocation, Long> {
}