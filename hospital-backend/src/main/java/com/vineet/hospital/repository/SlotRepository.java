package com.vineet.hospital.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vineet.hospital.model.Slot;
import com.vineet.hospital.model.SlotStatus;

import jakarta.persistence.LockModeType;

public interface SlotRepository extends JpaRepository<Slot, Long> {

    List<Slot> findByDoctorIdAndSlotDateAndStatus(Long doctorId, LocalDate date, SlotStatus status);
    
    boolean existsByDoctorIdAndSlotDateAndStartTime(Long doctorId, LocalDate slotDate, LocalTime startTime);

    // Pessimistic lock: row is locked in the DB from the moment it's read
    // until the transaction commits/rolls back. Any other transaction
    // trying to read this same row FOR UPDATE blocks until this one finishes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findByIdForUpdate(@Param("id") Long id);
    
    // Optimistic variant - no DB-level lock; relies on the @Version column.
    // A concurrent update between read and write throws
    // ObjectOptimisticLockingFailureException at flush/commit time.
    // Plain findById() already respects @Version once you save() - this
    // method just exists to make the optimistic-path intent explicit
    // in the service code that calls it.
    Optional<Slot> findById(Long id);
}
