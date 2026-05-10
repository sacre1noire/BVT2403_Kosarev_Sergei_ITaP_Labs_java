package org.example.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.model.enums.NotificationChannel;
import org.example.model.enums.NotificationStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    @NotBlank(message = "Заголовок не должен быть пустым")
    @Size(max = 255, message = "Заголовок не должен быть длиннее 255 символов")
    private String title;

    @NotBlank(message = "Текст сообщения не должен быть пустым")
    @Size(max = 5000, message = "Сообщение не должно быть длиннее 5000 символов")
    private String message;

    @NotNull(message = "Канал обязателен")
    private NotificationChannel channel;

    private NotificationStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime sentAt;

    @NotNull(message = "Идентификатор получателя обязателен")
    private Long recipientId;

}

