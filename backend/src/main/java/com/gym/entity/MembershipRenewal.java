package com.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("membership_renewal")
public class MembershipRenewal {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private String oldCardType;
    private String newCardType;
    private Integer renewDuration;
    private BigDecimal amount;
    private String status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String memberName;
}
