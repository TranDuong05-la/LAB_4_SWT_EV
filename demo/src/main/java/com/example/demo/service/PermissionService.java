package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Group;
import com.example.demo.entity.Role;
import com.example.demo.exception.exceptions.ResourceNotFoundException;
import com.example.demo.exception.exceptions.UnauthorizedException;
import com.example.demo.reponsitory.AuthenticationRepository;
import com.example.demo.reponsitory.BookingRepository;
import com.example.demo.reponsitory.GroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionService {

    @Autowired
    private final AuthenticationRepository authenticationRepository;
    @Autowired
    private final BookingRepository bookingRepository; // ← THÊM DÒNG NÀY
    @Autowired
    private final GroupRepository groupRepository;

    /**
     * Lấy Account từ database
     */
    private Account getAccount(Long accountId) {
        Account account = authenticationRepository.findAccountById(accountId);
        if (account == null) {
            throw new ResourceNotFoundException("Account not found with id: " + accountId);
        }
        return account;
    }

    /**
     * Kiểm tra account có role cụ thể không
     */
    public boolean hasRole(Long accountId, Role role) {
        Account account = authenticationRepository.findAccountById(accountId);
        if (account == null) {
            return false;
        }
        return account.getRoles().contains(role);
    }

    /**
     * Kiểm tra account có một trong các roles không
     */
    public boolean hasAnyRole(Long accountId, Role... roles) {
        Account account = authenticationRepository.findAccountById(accountId);
        if (account == null) {
            return false;
        }
        for (Role role : roles) {
            if (account.getRoles().contains(role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Kiểm tra account có phải ADMIN không
     */
    public boolean isAdmin(Long accountId) {
        return hasRole(accountId, Role.ADMIN);
    }

    /**
     * Kiểm tra account có phải STAFF không
     */
    public boolean isStaff(Long accountId) {
        return hasRole(accountId, Role.STAFF);
    }

    /**
     * Kiểm tra account có phải ADMIN hoặc STAFF không
     */
    public boolean isStaffOrAdmin(Long accountId) {
        return hasAnyRole(accountId, Role.STAFF, Role.ADMIN);
    }

    /**
     * Kiểm tra account có phải CO_OWNER không
     */
    public boolean isCoOwner(Long accountId) {
        return hasRole(accountId, Role.CO_OWNER);
    }

    /**
     * Kiểm tra account có phải GROUP_ADMIN không
     */
    public boolean isGroupAdmin(Long accountId) {
        return hasRole(accountId, Role.GROUP_ADMIN);
    }

    /**
     * Kiểm tra account có quyền xem booking không
     */
    public boolean canViewBooking(Long accountId, Long bookingId) {
        // ADMIN và STAFF có thể xem tất cả
        if (isStaffOrAdmin(accountId)) {
            return true;
        }

        // Account chỉ có thể xem booking của mình
        Booking booking = bookingRepository.findByIdAndIsDeletedFalse(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        return Objects.equals(booking.getUser().getId(), accountId);
    }

    /**
     * Kiểm tra account có quyền cập nhật booking không
     */
    public boolean canUpdateBooking(Long accountId, Long bookingId) {
        // ADMIN và STAFF có thể cập nhật tất cả
        if (isStaffOrAdmin(accountId)) {
            return true;
        }

        // Account chỉ có thể cập nhật booking của mình
        Booking booking = bookingRepository.findByIdAndIsDeletedFalse(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        return Objects.equals(booking.getUser().getId(), accountId);
    }

    /**
     * Kiểm tra account có quyền xóa booking không
     */
    public boolean canDeleteBooking(Long accountId, Long bookingId) {
        // ADMIN và STAFF có thể xóa tất cả
        if (isStaffOrAdmin(accountId)) {
            return true;
        }

        // Account chỉ có thể xóa booking của mình
        Booking booking = bookingRepository.findByIdAndIsDeletedFalse(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        return Objects.equals(booking.getUser().getId(), accountId);
    }

    /**
     * Kiểm tra account có phải Group Admin của group không
     */
    public boolean isGroupAdminOf(Long accountId, Long groupId) {
        // ADMIN có quyền trên tất cả groups
        if (isAdmin(accountId)) {
            return true;
        }

        Group group = groupRepository.findByIdAndIsDeletedFalse(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + groupId));

        // Kiểm tra account có phải creator của group không
        if (Objects.equals(group.getCreator().getId(), accountId)) {
            return true;
        }

        // Kiểm tra account có role GROUP_ADMIN không
        Account account = authenticationRepository.findAccountById(accountId);
        if (account != null && account.getRoles().contains(Role.GROUP_ADMIN)) {
            // TODO: Kiểm tra account có phải member của group không
            return isGroupMember(accountId, groupId);
        }

        return false;
    }

    /**
     * Kiểm tra account có quyền quản lý group không
     */
    public boolean canManageGroup(Long accountId, Long groupId) {
        // ADMIN và STAFF có quyền quản lý tất cả groups
        if (isStaffOrAdmin(accountId)) {
            return true;
        }

        // Group Admin có quyền quản lý group
        return isGroupAdminOf(accountId, groupId);
    }

    /**
     * Kiểm tra account có phải CO_OWNER của vehicle không
     */
    public boolean isCoOwnerOf(Long accountId, Long vehicleId) {
        // ADMIN có quyền trên tất cả
        if (isAdmin(accountId)) {
            return true;
        }

        Account account = authenticationRepository.findAccountById(accountId);
        if (account == null) {
            return false;
        }

        // Kiểm tra account có role CO_OWNER và có group liên kết với vehicle không
        if (account.getRoles().contains(Role.CO_OWNER)) {
            // TODO: Implement logic kiểm tra account có phải co-owner của vehicle không
            // Cần kiểm tra trong bảng Groups và GroupMembers
            return hasVehicleAccess(accountId, vehicleId);
        }

        return false;
    }

    /**
     * Kiểm tra account có quyền truy cập vehicle không
     */
    public boolean canAccessVehicle(Long accountId, Long vehicleId) {
        // ADMIN và STAFF có quyền truy cập tất cả vehicles
        if (isStaffOrAdmin(accountId)) {
            return true;
        }

        // CO_OWNER có quyền truy cập vehicle của họ
        return isCoOwnerOf(accountId, vehicleId);
    }

    /**
     * Kiểm tra account có phải member của group không
     */
    private boolean isGroupMember(Long accountId, Long groupId) {
        // TODO: Implement logic kiểm tra GroupMembers
        // SELECT * FROM GroupMembers WHERE user_id = accountId AND group_id = groupId
        return false; // Placeholder
    }

    /**
     * Kiểm tra account có quyền truy cập vehicle thông qua group không
     */
    private boolean hasVehicleAccess(Long accountId, Long vehicleId) {
        // TODO: Implement logic kiểm tra Groups và GroupMembers
        // Kiểm tra account có trong group nào liên kết với vehicle không
        return false; // Placeholder
    }

    /**
     * Validate quyền truy cập - Throw exception nếu không có quyền
     */
    public void validateAccess(Long accountId, String action, Object resource) {
        Account account = authenticationRepository.findAccountById(accountId);
        if (account == null) {
            throw new ResourceNotFoundException("Account not found with id: " + accountId);
        }

        log.info("Validating access for account {} ({}) to perform action: {}",
                accountId, account.getUsername(), action);

        // Logic validation dựa trên action
        switch (action) {
            case "VIEW_ALL_BOOKINGS":
                if (!isStaffOrAdmin(accountId)) {
                    throw new UnauthorizedException("Only STAFF or ADMIN can view all bookings");
                }
                break;
            case "MANAGE_ACCOUNTS":
                if (!isAdmin(accountId)) {
                    throw new UnauthorizedException("Only ADMIN can manage accounts");
                }
                break;
            case "MANAGE_VEHICLES":
                if (!isStaffOrAdmin(accountId)) {
                    throw new UnauthorizedException("Only STAFF or ADMIN can manage vehicles");
                }
                break;
            case "MANAGE_GROUPS":
                if (!isStaffOrAdmin(accountId) && !isGroupAdmin(accountId)) {
                    throw new UnauthorizedException("Only STAFF, ADMIN or GROUP_ADMIN can manage groups");
                }
                break;
            default:
                log.warn("Unknown action: {}", action);
        }
    }

    /**
     * Thêm role cho account (Only ADMIN)
     */
    public void addRoleToAccount(Long adminId, Long accountId, Role role) {
        // Chỉ ADMIN mới có quyền thêm role
        if (!isAdmin(adminId)) {
            throw new UnauthorizedException("Only ADMIN can add roles to accounts");
        }

        Account account = getAccount(accountId);
        account.addRole(role);
        authenticationRepository.save(account);

        log.info("Admin {} added role {} to account {}", adminId, role, accountId);
    }

    /**
     * Xóa role khỏi account (Only ADMIN)
     */
    public void removeRoleFromAccount(Long adminId, Long accountId, Role role) {
        // Chỉ ADMIN mới có quyền xóa role
        if (!isAdmin(adminId)) {
            throw new UnauthorizedException("Only ADMIN can remove roles from accounts");
        }

        Account account = getAccount(accountId);
        account.removeRole(role);
        authenticationRepository.save(account);

        log.info("Admin {} removed role {} from account {}", adminId, role, accountId);
    }
}