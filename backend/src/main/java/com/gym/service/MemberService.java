package com.gym.service;

import com.gym.entity.*;

import java.util.List;

public interface MemberService {
    // Profile
    Member getProfile(Long memberId);
    void updateProfile(Member member);

    // Courses
    List<Course> getAvailableCourses();
    List<Enrollment> getMyEnrollments(Long memberId);
    void enrollCourse(Long memberId, Long courseId);

    // Chat
    ChatSession createSession(Long memberId);
    List<ChatSession> getSessions(Long memberId);
    List<ChatMessage> getMessages(Long sessionId);
    void deleteSession(Long memberId, Long sessionId);
    String chat(Long memberId, Long sessionId, String message);
    List<String> suggest(Long memberId, Long sessionId, String lastReply);

    // Check-in
    void checkIn(Long memberId);
    List<CheckIn> getMyCheckIns(Long memberId, String month);
    boolean hasCheckedInToday(Long memberId);

    // Training Records
    void addTrainingRecord(Long memberId, TrainingRecord record);
    List<TrainingRecord> getMyTrainingRecords(Long memberId);
    void updateTrainingRecord(Long memberId, Long recordId, TrainingRecord record);
    void deleteTrainingRecord(Long memberId, Long recordId);

    // Renewal
    void submitRenewal(Long memberId, MembershipRenewal renewal);
    List<MembershipRenewal> getMyRenewals(Long memberId);

    // PT Booking
    List<Employee> getCoaches();
    void bookPt(Long memberId, PtBooking booking);
    List<PtBooking> getMyPtBookings(Long memberId);
    void cancelPtBooking(Long memberId, Long bookingId);

    // Notifications
    List<Notification> getMyNotifications(Long memberId);
    long getUnreadCount(Long memberId);
    void markAsRead(Long memberId, Long notificationId);
    void markAllAsRead(Long memberId);

    // Avatar
    void uploadAvatar(Long memberId, String avatarBase64);
    void resetAvatar(Long memberId);
}
