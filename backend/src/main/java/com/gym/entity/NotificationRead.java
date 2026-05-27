package com.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification_read")
public class NotificationRead {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long notificationId;
    private Long memberId;
    private Boolean isRead;
    private LocalDateTime readTime;
}
