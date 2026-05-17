package com.portfolio.usermanagement.service;

import com.portfolio.usermanagement.dto.request.UpdateUserRequest;
import com.portfolio.usermanagement.dto.response.UserResponse;
import com.portfolio.usermanagement.entity.User;
import com.portfolio.usermanagement.exception.DuplicateResourceException;
import com.portfolio.usermanagement.exception.UserNotFoundException;
import com.portfolio.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testUser = User.builder()
                .userId(testUserId)
                .userFirstname("John")
                .userSurname("Doe")
                .userEmail("john.doe@example.com")
                .userPhone("+447911123456")
                .password("hashed_password")
                .role(User.Role.USER)
                .build();
    }

    @Test
    @DisplayName("getUserById - should return user when found")
    void getUserById_shouldReturnUser_whenFound() {
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        UserResponse response = userService.getUserById(testUserId);

        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(testUserId);
        assertThat(response.getUserEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getUserFirstname()).isEqualTo("John");
        verify(userRepository, times(1)).findById(testUserId);
    }

    @Test
    @DisplayName("getUserById - should throw UserNotFoundException when not found")
    void getUserById_shouldThrow_whenNotFound() {
        when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(testUserId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining(testUserId.toString());
    }

    @Test
    @DisplayName("updateUser - should update fields when valid")
    void updateUser_shouldUpdateFields_whenValid() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUserFirstname("Jane");
        request.setUserSurname("Smith");

        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponse response = userService.updateUser(testUserId, request);

        assertThat(response).isNotNull();
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("updateUser - should throw DuplicateResourceException when phone already in use")
    void updateUser_shouldThrow_whenPhoneDuplicated() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUserPhone("+447911999999");

        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByUserPhone("+447911999999")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(testUserId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("+447911999999");
    }

    @Test
    @DisplayName("deleteUser - should delete when user exists")
    void deleteUser_shouldDelete_whenExists() {
        when(userRepository.existsById(testUserId)).thenReturn(true);

        userService.deleteUser(testUserId);

        verify(userRepository, times(1)).deleteById(testUserId);
    }

    @Test
    @DisplayName("deleteUser - should throw UserNotFoundException when user does not exist")
    void deleteUser_shouldThrow_whenNotFound() {
        when(userRepository.existsById(testUserId)).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUser(testUserId))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).deleteById(any());
    }
}
