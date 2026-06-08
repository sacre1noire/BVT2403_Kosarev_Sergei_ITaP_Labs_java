package org.example.service;

import java.util.Optional;

import org.example.model.dto.NotificationDto;
import org.example.model.entity.Notification;
import org.example.model.entity.User;
import org.example.model.enums.NotificationChannel;
import org.example.repository.NotificationRepository;
import org.example.repository.UserRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldCreateNotification() {

        User user = new User();
        user.setId(1L);
        user.setEmail("ivan@example.com");

        NotificationDto dto = NotificationDto.builder()
                .title("Напоминание")
                .message("Завтра пара по Spring")
                .channel(NotificationChannel.EMAIL)
                .recipientId(1L)
                .build();

        Notification savedNotification = new Notification();
        savedNotification.setTitle(dto.getTitle());
        savedNotification.setMessage(dto.getMessage());
        savedNotification.setChannel(dto.getChannel());
        savedNotification.setRecipient(user);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(savedNotification);

        Notification result = notificationService.createNotification(dto);

        assertNotNull(result);
        assertEquals("Напоминание", result.getTitle());
        assertEquals(NotificationChannel.EMAIL, result.getChannel());
        assertEquals(user, result.getRecipient());
    }

    @Test
    void shouldGetNotificationByIdWhenNotificationExists() {
        Long notificationId = 1L;
        Notification expectedNotification = new Notification();
        expectedNotification.setId(notificationId);
        expectedNotification.setTitle("Напоминание");
        expectedNotification.setMessage("Завтра пара по Spring");
        expectedNotification.setChannel(NotificationChannel.EMAIL);

        when(notificationRepository.findById(notificationId))
                .thenReturn(Optional.of(expectedNotification));

        Notification result = notificationService.getNotificationById(notificationId);

        assertNotNull(result);
        assertEquals(notificationId, result.getId());
        assertEquals("Напоминание", result.getTitle());
        assertEquals("Завтра пара по Spring", result.getMessage());
        assertEquals(NotificationChannel.EMAIL, result.getChannel());
    }

    @Test
    void shouldThrowExceptionWhenNotificationNotFound() {
        Long nonExistentNotificationId = 999L;

        when(notificationRepository.findById(nonExistentNotificationId))
                .thenReturn(Optional.empty());

        org.junit.jupiter.api.Assertions.assertThrows(
            RuntimeException.class,
            () -> notificationService.getNotificationById(nonExistentNotificationId)
        );
    }
}
