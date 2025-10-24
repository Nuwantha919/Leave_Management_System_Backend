package com.example.leave_management_system.Repositories;

import com.example.leave_management_system.Entities.Leave;
import com.example.leave_management_system.Entities.User;
import com.example.leave_management_system.Enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByEmployee_Username(String username);

    List<Leave> findByEmployeeAndStatus(User employee, LeaveStatus status);

    /**
     * Find all leaves with pagination
     */
    Page<Leave> findAll(Pageable pageable);

    /**
     * Find leaves by employee username containing the search term (case-insensitive) with pagination
     */
    @Query("SELECT l FROM Leave l WHERE LOWER(l.employee.username) LIKE LOWER(CONCAT('%', :employeeName, '%'))")
    Page<Leave> findByEmployeeNameContaining(@Param("employeeName") String employeeName, Pageable pageable);

    /**
     * Find leaves by status with pagination
     */
    Page<Leave> findByStatus(LeaveStatus status, Pageable pageable);

    /**
     * Find leaves by employee username containing the search term and status with pagination
     */
    @Query("SELECT l FROM Leave l WHERE LOWER(l.employee.username) LIKE LOWER(CONCAT('%', :employeeName, '%')) AND l.status = :status")
    Page<Leave> findByEmployeeNameContainingAndStatus(@Param("employeeName") String employeeName, @Param("status") LeaveStatus status, Pageable pageable);

    /**
     * Finds any APPROVED leave requests for a given employee that overlap with the specified date range.
     * Overlap condition: (start1 <= end2) AND (end1 >= start2)
     * Here: (existingLeave.startDate <= newLeave.endDate) AND (existingLeave.endDate >= newLeave.startDate)
     */
    @Query("SELECT l FROM Leave l " +
            "WHERE l.employee = :employee " +
            "AND l.status = 'APPROVED' " +
            "AND l.startDate <= :endDate " +
            "AND l.endDate >= :startDate")
    List<Leave> findOverlappingApprovedLeaves(
            @Param("employee") User employee,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}