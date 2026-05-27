package com.gym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.entity.OperationLog;

public interface OperationLogService {
    void log(Long adminId, String adminName, String action, String targetType, Long targetId, String detail, String ip);
    Page<OperationLog> getPage(int page, int pageSize, String action, String startDate, String endDate);
}
