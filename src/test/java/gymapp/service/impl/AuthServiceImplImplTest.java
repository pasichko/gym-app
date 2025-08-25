package gymapp.service.impl;


import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.dto.rest.LoginDto;
import com.epam.gymapp.entity.User;
import com.epam.gymapp.exception.BadCredentialsException;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.UserRepository;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceImplImplTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthServiceImpl authServiceImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testChangePassword_Success() {
        ChangePasswordDto dto = new ChangePasswordDto("user1", "oldPass", "newPass");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("oldPass");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        authServiceImpl.changePassword(dto);
        assertEquals("newPass", user.getPassword());
        verify(userRepository, times(1)).findByUsername("user1");
    }

    @Test
    void testChangePassword_UserNotFound() {
        ChangePasswordDto dto = new ChangePasswordDto("nonexistent", "old", "new");
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> authServiceImpl.changePassword(dto));
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void testChangePassword_WrongOldPassword() {
        ChangePasswordDto dto = new ChangePasswordDto("user1", "wrongOld", "newPass");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("correctOld");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        assertThrows(BadCredentialsException.class, () -> authServiceImpl.changePassword(dto));
    }

    @Test
    void testLoginUser_Success() {
        LoginDto dto = new LoginDto("user1", "password");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("password");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        assertDoesNotThrow(() -> authServiceImpl.loginUser(dto));
        verify(userRepository).findByUsername("user1");
    }

    @Test
    void testLoginUser_UserNotFound() {
        LoginDto dto = new LoginDto("ghost", "pass");
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> authServiceImpl.loginUser(dto));
    }

    @Test
    void testLoginUser_InvalidPassword() {
        LoginDto dto = new LoginDto("user1", "wrongPass");
        User user = new User();
        user.setUsername("user1");
        user.setPassword("correctPass");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        assertThrows(BadCredentialsException.class, () -> authServiceImpl.loginUser(dto));
    }
}
