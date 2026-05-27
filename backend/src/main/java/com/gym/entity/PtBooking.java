package com.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pt_booking")
public class PtBooking {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private Long coachId;
    private LocalDate bookingDate;
    private String timeSlot;
    private String status;
    private String notes;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String coachName;
}
