package com.portfolio.usermanagement.service;

import com.portfolio.usermanagement.dto.request.UpdateUserRequest;
import com.portfolio.usermanagement.dto.response.UserResponse;
import com.portfolio.usermanagement.entity.User;
import com.portfolio.usermanagement.exception.DuplicateResourceException;
import com.portfolio.usermanagement.exception.UserNotFoundException;
import com.portfolio.usermanagement.repository.UserRepository;
import com.portfolio.usermanagement.websocket.NotificationEvent;
import com.portfolio.usermanagement.websocket.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (request.getUserPhone() != null
                && !request.getUserPhone().equals(user.getUserPhone())
                && userRepository.existsByUserPhone(request.getUserPhone())) {
            throw new DuplicateResourceException("Phone number already in use: " + request.getUserPhone());
        }

        if (request.getUserFirstname() != null) user.setUserFirstname(request.getUserFirstname());
        if (request.getUserSurname() != null)   user.setUserSurname(request.getUserSurname());
        if (request.getUserPhone() != null)      user.setUserPhone(request.getUserPhone());

        User updated = userRepository.save(user);

        // Broadcast update notification to all connected WebSocket clients
        notificationService.broadcast(NotificationEvent.userUpdated(
                updated.getUserId().toString(),
                updated.getUserFirstname() + " " + updated.getUserSurname()
        ));

        return UserResponse.from(updated);
    }

    @Transactional
    public void deleteUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }
        userRepository.deleteById(userId);

        // Broadcast delete notification to all connected WebSocket clients
        notificationService.broadcast(NotificationEvent.userDeleted(userId.toString()));
    }
}
