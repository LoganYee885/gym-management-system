package com.gym.controller;

import com.gym.dto.ChatRequest;
import com.gym.dto.Result;
import com.gym.entity.*;
import com.gym.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    private Long getMemberId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    // ============ Profile ============
    @GetMapping("/profile")
    public Result<Member> getProfile(HttpServletRequest request) {
        return Result.ok(memberService.getProfile(getMemberId(request)));
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody Member member, HttpServletRequest request) {
        member.setId(getMemberId(request));
        memberService.updateProfile(member);
        return Result.ok();
    }

    // ============ Courses ============
    @GetMapping("/courses")
    public Result<List<Course>> getAvailableCourses() {
        return Result.ok(memberService.getAvailableCourses());
    }

    @PostMapping("/courses/{courseId}/enroll")
    public Result<?> enrollCourse(@PathVariable Long courseId, HttpServletRequest request) {
        memberService.enrollCourse(getMemberId(request), courseId);
        return Result.ok();
    }

    @GetMapping("/enrollments")
    public Result<List<Enrollment>> getMyEnrollments(HttpServletRequest request) {
        return Result.ok(memberService.getMyEnrollments(getMemberId(request)));
    }

    // ============ Chat ============
    @PostMapping("/chat/session")
    public Result<ChatSession> createSession(HttpServletRequest request) {
        return Result.ok(memberService.createSession(getMemberId(request)));
    }

    @GetMapping("/chat/sessions")
    public Result<List<ChatSession>> getSessions(HttpServletRequest request) {
        return Result.ok(memberService.getSessions(getMemberId(request)));
    }

    @GetMapping("/chat/sessions/{sessionId}/messages")
    public Result<List<ChatMessage>> getMessages(@PathVariable Long sessionId) {
        return Result.ok(memberService.getMessages(sessionId));
    }

    @DeleteMapping("/chat/sessions/{sessionId}")
    public Result<?> deleteSession(@PathVariable Long sessionId, HttpServletRequest request) {
        memberService.deleteSession(getMemberId(request), sessionId);
        return Result.ok();
    }

    @PostMapping("/chat/ask")
    public Result<Map<String, Object>> ask(@RequestBody ChatRequest chatRequest, HttpServletRequest request) {
        Long memberId = getMemberId(request);
        String reply = memberService.chat(memberId, chatRequest.getSessionId(), chatRequest.getMessage());

        // 获取最新的会话 ID 返回给前端
        List<ChatSession> sessions = memberService.getSessions(memberId);
        Long sessionId = sessions.isEmpty() ? null : sessions.get(0).getId();

        // 生成追问建议
        List<String> suggestions;
        try {
            suggestions = memberService.suggest(memberId, sessionId, reply);
        } catch (Exception e) {
            suggestions = List.of();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("reply", reply);
        data.put("sessionId", sessionId);
        data.put("suggestions", suggestions);
        return Result.ok(data);
    }

    // ============ Check-in ============
    @PostMapping("/checkins")
    public Result<?> checkIn(HttpServletRequest request) {
        memberService.checkIn(getMemberId(request));
        return Result.ok();
    }

    @GetMapping("/checkins")
    public Result<List<CheckIn>> getMyCheckIns(
            @RequestParam(required = false) String month,
            HttpServletRequest request) {
        return Result.ok(memberService.getMyCheckIns(getMemberId(request), month));
    }

    @GetMapping("/checkins/today")
    public Result<Boolean> hasCheckedInToday(HttpServletRequest request) {
        return Result.ok(memberService.hasCheckedInToday(getMemberId(request)));
    }

    // ============ Training Records ============
    @PostMapping("/training-records")
    public Result<?> addTrainingRecord(@RequestBody TrainingRecord record, HttpServletRequest request) {
        memberService.addTrainingRecord(getMemberId(request), record);
        return Result.ok();
    }

    @GetMapping("/training-records")
    public Result<List<TrainingRecord>> getMyTrainingRecords(HttpServletRequest request) {
        return Result.ok(memberService.getMyTrainingRecords(getMemberId(request)));
    }

    @PutMapping("/training-records/{id}")
    public Result<?> updateTrainingRecord(@PathVariable Long id, @RequestBody TrainingRecord record, HttpServletRequest request) {
        memberService.updateTrainingRecord(getMemberId(request), id, record);
        return Result.ok();
    }

    @DeleteMapping("/training-records/{id}")
    public Result<?> deleteTrainingRecord(@PathVariable Long id, HttpServletRequest request) {
        memberService.deleteTrainingRecord(getMemberId(request), id);
        return Result.ok();
    }

    // ============ Renewal ============
    @PostMapping("/renewals")
    public Result<?> submitRenewal(@RequestBody MembershipRenewal renewal, HttpServletRequest request) {
        memberService.submitRenewal(getMemberId(request), renewal);
        return Result.ok();
    }

    @GetMapping("/renewals")
    public Result<List<MembershipRenewal>> getMyRenewals(HttpServletRequest request) {
        return Result.ok(memberService.getMyRenewals(getMemberId(request)));
    }

    // ============ PT Booking ============
    @GetMapping("/coaches")
    public Result<List<Employee>> getCoaches() {
        return Result.ok(memberService.getCoaches());
    }

    @PostMapping("/pt-bookings")
    public Result<?> bookPt(@RequestBody PtBooking booking, HttpServletRequest request) {
        memberService.bookPt(getMemberId(request), booking);
        return Result.ok();
    }

    @GetMapping("/pt-bookings")
    public Result<List<PtBooking>> getMyPtBookings(HttpServletRequest request) {
        return Result.ok(memberService.getMyPtBookings(getMemberId(request)));
    }

    @PutMapping("/pt-bookings/{id}/cancel")
    public Result<?> cancelPtBooking(@PathVariable Long id, HttpServletRequest request) {
        memberService.cancelPtBooking(getMemberId(request), id);
        return Result.ok();
    }

    // ============ Notifications ============
    @GetMapping("/notifications")
    public Result<List<Notification>> getMyNotifications(HttpServletRequest request) {
        return Result.ok(memberService.getMyNotifications(getMemberId(request)));
    }

    @GetMapping("/notifications/unread-count")
    public Result<Long> getUnreadCount(HttpServletRequest request) {
        return Result.ok(memberService.getUnreadCount(getMemberId(request)));
    }

    @PutMapping("/notifications/{id}/read")
    public Result<?> markAsRead(@PathVariable Long id, HttpServletRequest request) {
        memberService.markAsRead(getMemberId(request), id);
        return Result.ok();
    }

    @PutMapping("/notifications/read-all")
    public Result<?> markAllAsRead(HttpServletRequest request) {
        memberService.markAllAsRead(getMemberId(request));
        return Result.ok();
    }

    // ============ Avatar ============
    @PostMapping("/avatar")
    public Result<?> uploadAvatar(@RequestBody Map<String, String> body, HttpServletRequest request) {
        memberService.uploadAvatar(getMemberId(request), body.get("avatar"));
        return Result.ok();
    }

    @DeleteMapping("/avatar")
    public Result<?> resetAvatar(HttpServletRequest request) {
        memberService.resetAvatar(getMemberId(request));
        return Result.ok();
    }
}
