package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.user.request.UpdateProfileRequest;
import com.traveltour.traveltour2.dto.user.request.UpdateUserRequest;
import com.traveltour.traveltour2.dto.user.response.UserResponse;
import com.traveltour.traveltour2.dto.user.response.UserStatsResponse;
import com.traveltour.traveltour2.entity.User;
import com.traveltour.traveltour2.exception.BadRequestException;
import com.traveltour.traveltour2.exception.DuplicateResourceException;
import com.traveltour.traveltour2.exception.ResourceNotFoundException;
import com.traveltour.traveltour2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditLogService auditLogService;

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return UserResponse.fromEntity(user);
    }

    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return UserResponse.fromEntity(user);
    }

    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserResponse> responses = new ArrayList<>();
        for (User user : users) {
            responses.add(UserResponse.fromEntity(user));
        }
        return responses;
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (StringUtils.hasText(request.getFullName())) {
            user.setFullName(request.getFullName());
        }

        if (StringUtils.hasText(request.getEmail())) {
            if (!user.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("User", "email", request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (StringUtils.hasText(request.getPhoneNumber())) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!user.getUsername().equals(request.getUsername()) &&
            userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        user.setUsername(request.getUsername());

        if (!user.getEmail().equals(request.getEmail()) &&
            userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        user.setEmail(request.getEmail());

        user.setFullName(request.getFullName());

        if (StringUtils.hasText(request.getPhoneNumber())) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }

        User updatedUser = userRepository.save(user);
        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        auditLogService.log("User", userId.toString(), "DELETE", userId, user.getUsername(),
                user, null, "User deleted: " + user.getUsername());

        userRepository.delete(user);
    }

    @Transactional
    public UserResponse changeRole(Long userId, User.Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        User.Role oldRole = user.getRole();
        user.setRole(newRole);
        User updatedUser = userRepository.save(user);

        auditLogService.log("User", userId.toString(), "CHANGE_ROLE", userId, user.getUsername(),
                oldRole, newRole, "User role changed from " + oldRole + " to " + newRole);

        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    public UserResponse toggleUserStatus(Long userId, Boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Boolean oldStatus = user.isEnabled();
        user.setEnabled(enabled);
        User updatedUser = userRepository.save(user);

        auditLogService.log("User", userId.toString(), "TOGGLE_STATUS", userId, user.getUsername(),
                oldStatus, enabled, "User status changed from " + oldStatus + " to " + enabled);

        return UserResponse.fromEntity(updatedUser);
    }

    public List<UserResponse> getUsersByRole(User.Role role) {
        List<User> users = userRepository.findAll();
        List<UserResponse> responses = new ArrayList<>();
        for (User user : users) {
            if (user.getRole() == role) {
                responses.add(UserResponse.fromEntity(user));
            }
        }
        return responses;
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadRequestException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public void deleteOwnAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        userRepository.delete(user);
    }

    public Page<UserResponse> getUsersWithPagination(Pageable pageable) {
        Page<User> userPage = userRepository.findAll(pageable);
        List<UserResponse> responses = new ArrayList<>();
        for (User user : userPage.getContent()) {
            responses.add(UserResponse.fromEntity(user));
        }
        return new PageImpl<>(responses, pageable, userPage.getTotalElements());
    }

    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        Page<User> userPage = userRepository.searchUsers(keyword, pageable);
        List<UserResponse> responses = new ArrayList<>();
        for (User user : userPage.getContent()) {
            responses.add(UserResponse.fromEntity(user));
        }
        return new PageImpl<>(responses, pageable, userPage.getTotalElements());
    }

    public UserStatsResponse getUserStats() {
        List<User> allUsers = userRepository.findAll();

        long totalUsers = allUsers.size();
        long activeUsers = 0;
        for (User user : allUsers) {
            if (user.isEnabled()) {
                activeUsers++;
            }
        }
        long inactiveUsers = totalUsers - activeUsers;

        Map<String, Long> usersByRole = new HashMap<>();
        for (User.Role role : User.Role.values()) {
            long count = 0;
            for (User user : allUsers) {
                if (user.getRole() == role) {
                    count++;
                }
            }
            usersByRole.put(role.name(), count);
        }

        return UserStatsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .inactiveUsers(inactiveUsers)
                .usersByRole(usersByRole)
                .build();
    }
}
