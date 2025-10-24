package com.example.leave_management_system.Services;

import com.example.leave_management_system.DTO.LeaveRequestDto;
import com.example.leave_management_system.DTO.LeaveResponseDto;
import com.example.leave_management_system.DTO.PagedResponse;
import com.example.leave_management_system.Entities.Leave;
import com.example.leave_management_system.Entities.User;
import com.example.leave_management_system.Enums.LeaveStatus;
import com.example.leave_management_system.Repositories.LeaveRepository;
import com.example.leave_management_system.Repositories.UserRepository;
import com.example.leave_management_system.Utility.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ILeaveService.
 * Handles all leave management operations with proper authorization.
 */
@Service
@RequiredArgsConstructor
public class LeaveService implements ILeaveService {

    private final LeaveRepository leaveRepository;
    private final UserRepository userRepository;

    @Override
    public LeaveResponseDto createLeave(LeaveRequestDto leaveRequestDto, Authentication authentication) {
        String username = authentication.getName();
        User employee = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found in database: " + username));

        if (leaveRequestDto.getEndDate().isBefore(leaveRequestDto.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        List<Leave> overlappingLeaves = leaveRepository.findOverlappingApprovedLeaves(
                employee,
                leaveRequestDto.getStartDate(),
                leaveRequestDto.getEndDate()
        );

        if (!overlappingLeaves.isEmpty()) {
            Leave conflict = overlappingLeaves.get(0);
            throw new IllegalStateException("Leave request conflicts with an existing APPROVED leave from " +
                    conflict.getStartDate() +
                    " to " + conflict.getEndDate());
        }

        Leave leave = Leave.builder()
                .employee(employee)
                .startDate(leaveRequestDto.getStartDate())
                .endDate(leaveRequestDto.getEndDate())
                .reason(leaveRequestDto.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        Leave savedLeave = leaveRepository.save(leave);
        return mapToDto(savedLeave);
    }

    @Override
    public LeaveResponseDto getLeaveById(Long id, Authentication authentication) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with ID: " + id));
        authorizeAccess(authentication, leave);
        return mapToDto(leave);
    }

    @Override
    public List<LeaveResponseDto> getAllLeaves(String employeeName, Authentication authentication) {
        String loggedInUsername = authentication.getName();
        boolean isAdmin = isAdmin(authentication);

        // Business logic: Determine which leaves to return based on role
        if (isAdmin) {
            // Admin can filter by employee name or see all
            if (employeeName != null && !employeeName.isEmpty()) {
                return getLeavesByEmployeeName(employeeName);
            } else {
                return getAllLeavesFromRepository();
            }
        } else {
            // Regular users can only see their own leaves
            return getLeavesByEmployeeName(loggedInUsername);
        }
    }

    @Override
    public PagedResponse<LeaveResponseDto> getAllLeavesPaginated(String employeeName, String status, int page, int size, Authentication authentication) {
        String loggedInUsername = authentication.getName();
        boolean isAdmin = isAdmin(authentication);

        // Create pageable with sorting by ID descending (newest first)
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<Leave> leavePage;

        if (isAdmin) {
            // Admin can see all leaves with optional filters
            if (employeeName != null && !employeeName.isEmpty() && status != null && !status.isEmpty() && !status.equalsIgnoreCase("ALL")) {
                // Filter by both employee name and status
                LeaveStatus leaveStatus = LeaveStatus.valueOf(status.toUpperCase());
                leavePage = leaveRepository.findByEmployeeNameContainingAndStatus(employeeName, leaveStatus, pageable);
            } else if (employeeName != null && !employeeName.isEmpty()) {
                // Filter by employee name only
                leavePage = leaveRepository.findByEmployeeNameContaining(employeeName, pageable);
            } else if (status != null && !status.isEmpty() && !status.equalsIgnoreCase("ALL")) {
                // Filter by status only
                LeaveStatus leaveStatus = LeaveStatus.valueOf(status.toUpperCase());
                leavePage = leaveRepository.findByStatus(leaveStatus, pageable);
            } else {
                // No filters
                leavePage = leaveRepository.findAll(pageable);
            }
        } else {
            // Regular users can only see their own leaves
            // For non-admin users, we'll filter by their username
            leavePage = leaveRepository.findByEmployeeNameContaining(loggedInUsername, pageable);
        }

        // Convert to DTOs
        List<LeaveResponseDto> leaveDtos = leavePage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        // Build paginated response
        return PagedResponse.<LeaveResponseDto>builder()
                .content(leaveDtos)
                .currentPage(leavePage.getNumber())
                .totalPages(leavePage.getTotalPages())
                .totalElements(leavePage.getTotalElements())
                .pageSize(leavePage.getSize())
                .first(leavePage.isFirst())
                .last(leavePage.isLast())
                .build();
    }

    /**
     * Internal method to get all leaves from repository
     * @return List of all leaves
     */
    private List<LeaveResponseDto> getAllLeavesFromRepository() {
        return leaveRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Internal method to get leaves by employee username
     * @param employeeName Username of the employee
     * @return List of leaves for that employee
     */
    private List<LeaveResponseDto> getLeavesByEmployeeName(String employeeName) {
        return leaveRepository.findByEmployee_Username(employeeName).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public LeaveResponseDto updateLeave(Long id, LeaveRequestDto leaveRequestDto, Authentication authentication) {
        Leave existingLeave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with ID: " + id));
        authorizeAccess(authentication, existingLeave);

        if (!isAdmin(authentication) && existingLeave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("You can only update leaves that are in PENDING status.");
        }

        existingLeave.setStartDate(leaveRequestDto.getStartDate());
        existingLeave.setEndDate(leaveRequestDto.getEndDate());
        existingLeave.setReason(leaveRequestDto.getReason());

        if (isAdmin(authentication) && leaveRequestDto.getStatus() != null && !leaveRequestDto.getStatus().isEmpty()) {
            try {
                LeaveStatus newStatus = LeaveStatus.valueOf(leaveRequestDto.getStatus().toUpperCase());
                existingLeave.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid leave status: " + leaveRequestDto.getStatus());
            }
        }

        Leave updatedLeave = leaveRepository.save(existingLeave);
        return mapToDto(updatedLeave);
    }

    @Override
    public void deleteLeave(Long id, Authentication authentication) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with ID: " + id));
        authorizeAccess(authentication, leave);

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Cannot delete a leave that is not in PENDING status.");
        }

        leaveRepository.delete(leave);
    }

    @Override
    public LeaveResponseDto updateLeaveStatus(Long id, String newStatusString) {
        Leave existingLeave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with ID: " + id));

        try {
            LeaveStatus newStatus = LeaveStatus.valueOf(newStatusString.toUpperCase());
            existingLeave.setStatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid leave status: " + newStatusString);
        }

        Leave updatedLeave = leaveRepository.save(existingLeave);
        return mapToDto(updatedLeave);
    }

    @Override
    public long calculateLeavesTaken(User user) {
        List<Leave> approvedLeaves = leaveRepository.findByEmployeeAndStatus(user, LeaveStatus.APPROVED);
        long totalDaysTaken = 0;
        for (Leave leave : approvedLeaves) {
            totalDaysTaken += ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
        }
        return totalDaysTaken;
    }

    // --- Helper Methods ---
    private void authorizeAccess(Authentication authentication, Leave leave) {
        String loggedInUsername = authentication.getName();
        String leaveOwnerUsername = leave.getEmployee().getUsername();

        if (!isAdmin(authentication) && !loggedInUsername.equals(leaveOwnerUsername)) {
            throw new AccessDeniedException("You do not have permission to access this resource.");
        }
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ADMIN"));
    }

    private LeaveResponseDto mapToDto(Leave leave) {
        return LeaveResponseDto.builder()
                .id(leave.getId())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .reason(leave.getReason())
                .status(leave.getStatus())
                .employeeId(leave.getEmployee().getId())
                .employeeName(leave.getEmployee().getUsername())
                .build();
    }
}