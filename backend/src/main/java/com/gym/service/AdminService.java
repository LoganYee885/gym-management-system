package com.gym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.DashboardCharts;
import com.gym.dto.DashboardStats;
import com.gym.entity.*;

public interface AdminService {
    // Dashboard
    DashboardStats getDashboardStats();
    DashboardCharts getDashboardCharts();

    // Member management
    Page<Member> getMemberPage(int page, int pageSize, String keyword);
    Member getMemberById(Long id);
    void addMember(Member member);
    void updateMember(Member member);
    void deleteMember(Long id);

    // Employee management
    Page<Employee> getEmployeePage(int page, int pageSize, String keyword);
    Employee getEmployeeById(Long id);
    void addEmployee(Employee employee);
    void updateEmployee(Employee employee);
    void deleteEmployee(Long id);

    // Equipment management
    Page<Equipment> getEquipmentPage(int page, int pageSize, String keyword);
    Equipment getEquipmentById(Long id);
    void addEquipment(Equipment equipment);
    void updateEquipment(Equipment equipment);
    void deleteEquipment(Long id);

    // Course management
    Page<Course> getCoursePage(int page, int pageSize, String keyword);
    Course getCourseById(Long id);
    void addCourse(Course course);
    void updateCourse(Course course);
    void deleteCourse(Long id);

    // Enrollment management
    Page<Enrollment> getEnrollmentPage(int page, int pageSize);
    void updateEnrollmentStatus(Long id, String status);

    // Check-in management
    Page<CheckIn> getCheckInPage(int page, int pageSize, String date, String keyword);

    // Training Record management
    Page<TrainingRecord> getTrainingRecordPage(int page, int pageSize, Long memberId);

    // Renewal management
    Page<MembershipRenewal> getRenewalPage(int page, int pageSize, String status);
    void approveRenewal(Long id);
    void rejectRenewal(Long id, String remark);

    // PT Booking management
    Page<PtBooking> getPtBookingPage(int page, int pageSize, Long coachId, String date, String status);

    // Notification management
    void sendNotification(Notification notification);
    Page<Notification> getNotificationPage(int page, int pageSize);

    // Avatar
    void uploadEmployeeAvatar(Long id, String avatarBase64);
}
