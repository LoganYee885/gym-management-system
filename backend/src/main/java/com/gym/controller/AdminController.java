package com.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.DashboardCharts;
import com.gym.dto.DashboardStats;
import com.gym.dto.Result;
import com.gym.entity.*;
import com.gym.service.AdminService;
import com.gym.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final OperationLogService operationLogService;
    private final HttpServletRequest request;

    private Long getAdminId() { return (Long) request.getAttribute("userId"); }
    private String getAdminName() { return (String) request.getAttribute("role"); }
    private String getIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        return ip;
    }

    private void logOp(String action, String targetType, Long targetId, String detail) {
        try {
            operationLogService.log(getAdminId(), "admin", action, targetType, targetId, detail, getIp());
        } catch (Exception ignored) {}
    }

    // ============ Dashboard ============
    @GetMapping("/dashboard/stats")
    public Result<DashboardStats> getStats() {
        return Result.ok(adminService.getDashboardStats());
    }

    @GetMapping("/dashboard/charts")
    public Result<DashboardCharts> getCharts() {
        return Result.ok(adminService.getDashboardCharts());
    }

    // ============ Member Management ============
    @GetMapping("/members")
    public Result<Page<Member>> getMembers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.getMemberPage(page, pageSize, keyword));
    }

    @GetMapping("/members/{id}")
    public Result<Member> getMember(@PathVariable Long id) {
        return Result.ok(adminService.getMemberById(id));
    }

    @PostMapping("/members")
    public Result<?> addMember(@RequestBody Member member) {
        adminService.addMember(member);
        logOp("CREATE", "MEMBER", member.getId(), "添加会员: " + member.getName());
        return Result.ok();
    }

    @PutMapping("/members")
    public Result<?> updateMember(@RequestBody Member member) {
        adminService.updateMember(member);
        logOp("UPDATE", "MEMBER", member.getId(), "编辑会员: " + member.getName());
        return Result.ok();
    }

    @DeleteMapping("/members/{id}")
    public Result<?> deleteMember(@PathVariable Long id) {
        adminService.deleteMember(id);
        logOp("DELETE", "MEMBER", id, "删除会员 ID=" + id);
        return Result.ok();
    }

    // ============ Employee Management ============
    @GetMapping("/employees")
    public Result<Page<Employee>> getEmployees(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.getEmployeePage(page, pageSize, keyword));
    }

    @GetMapping("/employees/{id}")
    public Result<Employee> getEmployee(@PathVariable Long id) {
        return Result.ok(adminService.getEmployeeById(id));
    }

    @PostMapping("/employees")
    public Result<?> addEmployee(@RequestBody Employee employee) {
        adminService.addEmployee(employee);
        logOp("CREATE", "EMPLOYEE", employee.getId(), "添加员工: " + employee.getName());
        return Result.ok();
    }

    @PutMapping("/employees")
    public Result<?> updateEmployee(@RequestBody Employee employee) {
        adminService.updateEmployee(employee);
        logOp("UPDATE", "EMPLOYEE", employee.getId(), "编辑员工: " + employee.getName());
        return Result.ok();
    }

    @DeleteMapping("/employees/{id}")
    public Result<?> deleteEmployee(@PathVariable Long id) {
        adminService.deleteEmployee(id);
        logOp("DELETE", "EMPLOYEE", id, "删除员工 ID=" + id);
        return Result.ok();
    }

    // ============ Equipment Management ============
    @GetMapping("/equipment")
    public Result<Page<Equipment>> getEquipment(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.getEquipmentPage(page, pageSize, keyword));
    }

    @GetMapping("/equipment/{id}")
    public Result<Equipment> getEquipmentById(@PathVariable Long id) {
        return Result.ok(adminService.getEquipmentById(id));
    }

    @PostMapping("/equipment")
    public Result<?> addEquipment(@RequestBody Equipment equipment) {
        adminService.addEquipment(equipment);
        logOp("CREATE", "EQUIPMENT", equipment.getId(), "添加器材: " + equipment.getName());
        return Result.ok();
    }

    @PutMapping("/equipment")
    public Result<?> updateEquipment(@RequestBody Equipment equipment) {
        adminService.updateEquipment(equipment);
        logOp("UPDATE", "EQUIPMENT", equipment.getId(), "编辑器材: " + equipment.getName());
        return Result.ok();
    }

    @DeleteMapping("/equipment/{id}")
    public Result<?> deleteEquipment(@PathVariable Long id) {
        adminService.deleteEquipment(id);
        logOp("DELETE", "EQUIPMENT", id, "删除器材 ID=" + id);
        return Result.ok();
    }

    // ============ Course Management ============
    @GetMapping("/courses")
    public Result<Page<Course>> getCourses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.getCoursePage(page, pageSize, keyword));
    }

    @GetMapping("/courses/{id}")
    public Result<Course> getCourse(@PathVariable Long id) {
        return Result.ok(adminService.getCourseById(id));
    }

    @PostMapping("/courses")
    public Result<?> addCourse(@RequestBody Course course) {
        adminService.addCourse(course);
        logOp("CREATE", "COURSE", course.getId(), "添加课程: " + course.getName());
        return Result.ok();
    }

    @PutMapping("/courses")
    public Result<?> updateCourse(@RequestBody Course course) {
        adminService.updateCourse(course);
        logOp("UPDATE", "COURSE", course.getId(), "编辑课程: " + course.getName());
        return Result.ok();
    }

    @DeleteMapping("/courses/{id}")
    public Result<?> deleteCourse(@PathVariable Long id) {
        adminService.deleteCourse(id);
        logOp("DELETE", "COURSE", id, "删除课程 ID=" + id);
        return Result.ok();
    }

    // ============ Enrollment Management ============
    @GetMapping("/enrollments")
    public Result<Page<Enrollment>> getEnrollments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(adminService.getEnrollmentPage(page, pageSize));
    }

    @PutMapping("/enrollments/{id}/status")
    public Result<?> updateEnrollmentStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.updateEnrollmentStatus(id, body.get("status"));
        logOp("UPDATE", "ENROLLMENT", id, "更新报名状态: " + body.get("status"));
        return Result.ok();
    }

    // ============ Check-in Management ============
    @GetMapping("/checkins")
    public Result<Page<CheckIn>> getCheckIns(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.getCheckInPage(page, pageSize, date, keyword));
    }

    // ============ Training Record Management ============
    @GetMapping("/training-records")
    public Result<Page<TrainingRecord>> getTrainingRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long memberId) {
        return Result.ok(adminService.getTrainingRecordPage(page, pageSize, memberId));
    }

    // ============ Renewal Management ============
    @GetMapping("/renewals")
    public Result<Page<MembershipRenewal>> getRenewals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        return Result.ok(adminService.getRenewalPage(page, pageSize, status));
    }

    @PutMapping("/renewals/{id}/approve")
    public Result<?> approveRenewal(@PathVariable Long id) {
        adminService.approveRenewal(id);
        logOp("UPDATE", "RENEWAL", id, "批准续费申请");
        return Result.ok();
    }

    @PutMapping("/renewals/{id}/reject")
    public Result<?> rejectRenewal(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.rejectRenewal(id, body.get("remark"));
        logOp("UPDATE", "RENEWAL", id, "拒绝续费申请");
        return Result.ok();
    }

    // ============ PT Booking Management ============
    @GetMapping("/pt-bookings")
    public Result<Page<PtBooking>> getPtBookings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String status) {
        return Result.ok(adminService.getPtBookingPage(page, pageSize, coachId, date, status));
    }

    // ============ Notification Management ============
    @PostMapping("/notifications")
    public Result<?> sendNotification(@RequestBody Notification notification) {
        adminService.sendNotification(notification);
        logOp("CREATE", "NOTIFICATION", notification.getId(), "发送通知: " + notification.getTitle());
        return Result.ok();
    }

    @GetMapping("/notifications")
    public Result<Page<Notification>> getNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(adminService.getNotificationPage(page, pageSize));
    }

    // ============ Avatar ============
    @PostMapping("/employees/{id}/avatar")
    public Result<?> uploadEmployeeAvatar(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.uploadEmployeeAvatar(id, body.get("avatar"));
        return Result.ok();
    }
}
