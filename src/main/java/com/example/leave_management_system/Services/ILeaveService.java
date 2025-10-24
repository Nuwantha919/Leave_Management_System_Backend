package com.example.leave_management_system.Services;

import com.example.leave_management_system.DTO.LeaveRequestDto;
import com.example.leave_management_system.DTO.LeaveResponseDto;
import com.example.leave_management_system.DTO.PagedResponse;
import com.example.leave_management_system.Entities.User;
import org.springframework.security.core.Authentication;

import java.util.List;

/**
 * Interface for Leave Management Service.
 * Defines contract for all leave-related operations.
 * Following Interface Segregation Principle - clients depend only on methods they use.
 */
public interface ILeaveService {

    /**
     * Creates a new leave request for the authenticated user
     * @param leaveRequestDto Leave request data
     * @param authentication Current user's authentication object
     * @return Created leave as DTO
     * @throws IllegalArgumentException if dates are invalid
     * @throws IllegalStateException if leave conflicts with existing approved leaves
     */
    LeaveResponseDto createLeave(LeaveRequestDto leaveRequestDto, Authentication authentication);

    /**
     * Retrieves a specific leave by ID
     * @param id Leave ID
     * @param authentication Current user's authentication object
     * @return Leave details as DTO
     * @throws com.example.leave_management_system.Utility.ResourceNotFoundException if leave not found
     * @throws org.springframework.security.access.AccessDeniedException if user lacks permission
     */
    LeaveResponseDto getLeaveById(Long id, Authentication authentication);

    /**
     * Retrieves leaves based on user role and optional filter.
     * - Admins can see all leaves or filter by employee name
     * - Regular users can only see their own leaves
     * 
     * @param employeeName Optional employee name filter (Admin only)
     * @param authentication Current user's authentication object
     * @return List of leaves based on permissions
     */
    List<LeaveResponseDto> getAllLeaves(String employeeName, Authentication authentication);

    /**
     * Retrieves paginated leaves based on user role and optional filters.
     * - Admins can see all leaves or filter by employee name and status
     * - Regular users can only see their own leaves
     * 
     * @param employeeName Optional employee name filter (Admin only)
     * @param status Optional status filter
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @param authentication Current user's authentication object
     * @return Paginated response containing leaves
     */
    PagedResponse<LeaveResponseDto> getAllLeavesPaginated(String employeeName, String status, int page, int size, Authentication authentication);

    /**
     * Updates an existing leave request
     * @param id Leave ID
     * @param leaveRequestDto Updated leave data
     * @param authentication Current user's authentication object
     * @return Updated leave as DTO
     * @throws com.example.leave_management_system.Utility.ResourceNotFoundException if leave not found
     * @throws org.springframework.security.access.AccessDeniedException if user lacks permission
     * @throws IllegalStateException if leave cannot be updated (e.g., already approved)
     */
    LeaveResponseDto updateLeave(Long id, LeaveRequestDto leaveRequestDto, Authentication authentication);

    /**
     * Deletes a leave request
     * @param id Leave ID
     * @param authentication Current user's authentication object
     * @throws com.example.leave_management_system.Utility.ResourceNotFoundException if leave not found
     * @throws org.springframework.security.access.AccessDeniedException if user lacks permission
     * @throws IllegalStateException if leave is not in PENDING status
     */
    void deleteLeave(Long id, Authentication authentication);

    /**
     * Updates the status of a leave request (Admin only)
     * @param id Leave ID
     * @param newStatusString New status as string ("APPROVED", "REJECTED", "PENDING")
     * @return Updated leave as DTO
     * @throws com.example.leave_management_system.Utility.ResourceNotFoundException if leave not found
     * @throws IllegalArgumentException if status is invalid
     */
    LeaveResponseDto updateLeaveStatus(Long id, String newStatusString);

    /**
     * Calculates the total number of approved leave days taken by a user
     * @param user The user to calculate leaves for
     * @return Total days of approved leaves taken
     */
    long calculateLeavesTaken(User user);
}
