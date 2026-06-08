package org.example.controller;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.example.model.dto.NotificationDto;
import org.example.model.entity.Notification;
import org.example.model.entity.User;
import org.example.model.enums.NotificationChannel;
import org.example.model.enums.NotificationStatus;
import org.example.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@SpringJUnitConfig
class NotificationControllerTest {

    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new NotificationController(notificationService)).build();
    }

    @Test
    void shouldCreateNotification() throws Exception {
        NotificationDto request = new NotificationDto();
        request.setTitle("Test Notification");
        request.setMessage("This is a test notification");
        request.setChannel(NotificationChannel.EMAIL);
        request.setRecipientId(1L);

        Notification notification = new Notification();
        notification.setId(1L);
        notification.setTitle("Test Notification");
        notification.setMessage("This is a test notification");
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setStatus(NotificationStatus.CREATED);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRecipient(new User());

        when(notificationService.createNotification(any(NotificationDto.class))).thenReturn(notification);

        mockMvc.perform(post("/notifications/add")
                        .contentType("application/json")
                        .content("{\"title\":\"Test Notification\",\"message\":\"This is a test notification\",\"channel\":\"EMAIL\",\"recipientId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Notification"));
    }

    @Test
    void shouldGetAllNotifications() throws Exception {
        Notification notification1 = new Notification();
        notification1.setId(1L);
        notification1.setTitle("Notification 1");
        notification1.setMessage("Message 1");
        notification1.setChannel(NotificationChannel.EMAIL);
        notification1.setStatus(NotificationStatus.CREATED);
        notification1.setCreatedAt(LocalDateTime.now());
        notification1.setRecipient(new User());

        Notification notification2 = new Notification();
        notification2.setId(2L);
        notification2.setTitle("Notification 2");
        notification2.setMessage("Message 2");
        notification2.setChannel(NotificationChannel.SMS);
        notification2.setStatus(NotificationStatus.SENT);
        notification2.setCreatedAt(LocalDateTime.now());
        notification2.setRecipient(new User());

        List<Notification> notifications = Arrays.asList(notification1, notification2);

        when(notificationService.getAllNotifications()).thenReturn(notifications);

        mockMvc.perform(get("/notifications/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }

    @Test
    void shouldGetNotificationById() throws Exception {
        Long notificationId = 1L;
        Notification notification = new Notification();
        notification.setId(notificationId);
        notification.setTitle("Test Notification");
        notification.setMessage("This is a test notification");
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setStatus(NotificationStatus.CREATED);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRecipient(new User());

        when(notificationService.getNotificationById(notificationId)).thenReturn(notification);

        mockMvc.perform(get("/notifications/{id}", notificationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Notification"));
    }

    @Test
    void shouldDeleteNotification() throws Exception {
        Long notificationId = 1L;

        mockMvc.perform(delete("/notifications/{id}", notificationId))
                .andExpect(status().isOk())
                .andExpect(content().string("Notification deleted"));
    }
}