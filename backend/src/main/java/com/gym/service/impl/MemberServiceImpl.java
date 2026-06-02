package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.gym.entity.*;
import com.gym.mapper.*;
import com.gym.service.MemberService;
import com.gym.util.DeepSeekClient;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberMapper memberMapper;
    private final CourseMapper courseMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final EmployeeMapper employeeMapper;
    private final CheckInMapper checkInMapper;
    private final TrainingRecordMapper trainingRecordMapper;
    private final MembershipRenewalMapper renewalMapper;
    private final PtBookingMapper ptBookingMapper;
    private final NotificationMapper notificationMapper;
    private final NotificationReadMapper notificationReadMapper;
    private final DeepSeekClient deepSeekClient;
    private final BCryptPasswordEncoder passwordEncoder;

    // ============ Profile ============
    @Override
    public Member getProfile(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member != null) {
            member.setPassword(null);
        }
        return member;
    }

    @Override
    public void updateProfile(Member member) {
        if (member.getPassword() != null && !member.getPassword().isEmpty()) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        } else {
            member.setPassword(null);
        }
        memberMapper.updateById(member);
    }

    // ============ Courses ============
    @Override
    public List<Course> getAvailableCourses() {
        List<Course> courses = courseMapper.selectList(null);
        for (Course c : courses) {
            int enrolled = enrollmentMapper.countEnrolledByCourseId(c.getId());
            c.setEnrolledCount(enrolled);
            if (c.getCoachId() != null) {
                Employee coach = employeeMapper.selectById(c.getCoachId());
                c.setCoachName(coach != null ? coach.getName() : null);
            }
        }
        return courses;
    }

    @Override
    public List<Enrollment> getMyEnrollments(Long memberId) {
        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getMemberId, memberId)
                        .orderByDesc(Enrollment::getCreateTime));
        for (Enrollment en : enrollments) {
            Course course = courseMapper.selectById(en.getCourseId());
            en.setCourseName(course != null ? course.getName() : null);
            Member member = memberMapper.selectById(en.getMemberId());
            en.setMemberName(member != null ? member.getName() : null);
        }
        return enrollments;
    }

    @Override
    @Transactional
    public void enrollCourse(Long memberId, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        int enrolled = enrollmentMapper.countEnrolledByCourseId(courseId);
        if (enrolled >= course.getCapacity()) {
            throw new IllegalArgumentException("名额已满");
        }
        Long count = enrollmentMapper.selectCount(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getMemberId, memberId)
                        .eq(Enrollment::getCourseId, courseId));
        if (count > 0) {
            throw new IllegalArgumentException("您已报名该课程");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setMemberId(memberId);
        enrollment.setCourseId(courseId);
        enrollment.setStatus("ENROLLED");
        enrollmentMapper.insert(enrollment);
    }

    // ============ Chat ============
    @Override
    public ChatSession createSession(Long memberId) {
        ChatSession session = new ChatSession();
        session.setMemberId(memberId);
        session.setTitle("新对话");
        chatSessionMapper.insert(session);
        return session;
    }

    @Override
    public List<ChatSession> getSessions(Long memberId) {
        return chatSessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getMemberId, memberId)
                        .orderByDesc(ChatSession::getUpdateTime));
    }

    @Override
    public List<ChatMessage> getMessages(Long sessionId) {
        return chatMessageMapper.selectList(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .orderByAsc(ChatMessage::getCreateTime));
    }

    @Override
    @Transactional
    public void deleteSession(Long memberId, Long sessionId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null || !session.getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("会话不存在或无权删除");
        }
        chatMessageMapper.delete(new LambdaQueryWrapper<ChatMessage>().eq(ChatMessage::getSessionId, sessionId));
        chatSessionMapper.deleteById(sessionId);
    }

    @Override
    @Transactional
    public String chat(Long memberId, Long sessionId, String message) {
        ChatSession session;
        if (sessionId == null) {
            session = createSession(memberId);
        } else {
            session = chatSessionMapper.selectById(sessionId);
            if (session == null || !session.getMemberId().equals(memberId)) {
                throw new IllegalArgumentException("会话不存在或无权访问");
            }
        }

        // 保存用户消息
        ChatMessage userMsg = new ChatMessage();
        userMsg.setSessionId(session.getId());
        userMsg.setRole("user");
        userMsg.setContent(message);
        chatMessageMapper.insert(userMsg);

        // 获取最近 10 轮对话历史作为上下文
        List<ChatMessage> history = getMessages(session.getId());
        int fromIndex = Math.max(0, history.size() - 20); // 最近 10 轮 = 20 条消息
        List<ChatMessage> recentHistory = history.subList(fromIndex, history.size());

        // 构建系统提示词
        List<DeepSeekClient.ChatMessage> deepseekMessages = new ArrayList<>();
        deepseekMessages.add(new DeepSeekClient.ChatMessage("system",
                "你是一个专业的健身房 AI 助手，专门为健身房会员提供健身训练建议、饮食建议和健康指导。" +
                "请用中文回答，回答要专业、详细且友好。如果用户的问题与健身、饮食、健康无关，" +
                "请礼貌地引导用户回到健身相关话题。你无法提供医疗诊断，遇到健康问题时请建议用户咨询医生。"));

        // 添加历史消息
        for (ChatMessage hm : recentHistory) {
            deepseekMessages.add(new DeepSeekClient.ChatMessage(hm.getRole(), hm.getContent()));
        }

        // 调用 DeepSeek API
        String reply = deepSeekClient.chat(deepseekMessages);

        // 保存 AI 回复
        ChatMessage assistantMsg = new ChatMessage();
        assistantMsg.setSessionId(session.getId());
        assistantMsg.setRole("assistant");
        assistantMsg.setContent(reply);
        chatMessageMapper.insert(assistantMsg);

        // 更新会话标题（取用户第一条消息的前 20 个字符）
        if ("新对话".equals(session.getTitle()) && history.size() <= 2) {
            String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
            session.setTitle(title);
            chatSessionMapper.updateById(session);
        }

        return reply;
    }

    @Override
    public List<String> suggest(Long memberId, Long sessionId, String lastReply) {
        List<DeepSeekClient.ChatMessage> messages = new ArrayList<>();
        messages.add(new DeepSeekClient.ChatMessage("system",
                "你是一个对话延续助手。根据 AI 助手的回答，生成 3 个用户可能感兴趣的追问。" +
                "要求：每个问题不超过 20 个字，与健身/饮食/健康相关，直白易懂。纯文本输出，每行一个，不要序号。"));
        messages.add(new DeepSeekClient.ChatMessage("user",
                "AI 助手说了：\"" + lastReply.substring(0, Math.min(lastReply.length(), 500)) + "\"\n\n请给出 3 个追问："));
        String raw = deepSeekClient.chat(messages);
        return List.of(raw.split("\n")).stream()
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .limit(3)
                .collect(Collectors.toList());
    }

    // ============ Check-in ============
    @Override
    public void checkIn(Long memberId) {
        LocalDate today = LocalDate.now();
        Long count = checkInMapper.selectCount(
                new LambdaQueryWrapper<CheckIn>()
                        .eq(CheckIn::getMemberId, memberId)
                        .eq(CheckIn::getCheckInDate, today));
        if (count > 0) {
            throw new IllegalArgumentException("今日已签到");
        }
        CheckIn ci = new CheckIn();
        ci.setMemberId(memberId);
        ci.setCheckInDate(today);
        ci.setCheckInTime(LocalDateTime.now());
        checkInMapper.insert(ci);
    }

    @Override
    public List<CheckIn> getMyCheckIns(Long memberId, String month) {
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getMemberId, memberId)
                .orderByDesc(CheckIn::getCheckInDate);
        if (month != null && !month.isEmpty()) {
            wrapper.apply("DATE_FORMAT(check_in_date, '%Y-%m') = {0}", month);
        }
        return checkInMapper.selectList(wrapper);
    }

    @Override
    public boolean hasCheckedInToday(Long memberId) {
        return checkInMapper.selectCount(
                new LambdaQueryWrapper<CheckIn>()
                        .eq(CheckIn::getMemberId, memberId)
                        .eq(CheckIn::getCheckInDate, LocalDate.now())) > 0;
    }

    // ============ Training Records ============
    @Override
    public void addTrainingRecord(Long memberId, TrainingRecord record) {
        record.setMemberId(memberId);
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        trainingRecordMapper.insert(record);
    }

    @Override
    public List<TrainingRecord> getMyTrainingRecords(Long memberId) {
        return trainingRecordMapper.selectList(
                new LambdaQueryWrapper<TrainingRecord>()
                        .eq(TrainingRecord::getMemberId, memberId)
                        .orderByDesc(TrainingRecord::getRecordDate, TrainingRecord::getCreateTime));
    }

    @Override
    public void updateTrainingRecord(Long memberId, Long recordId, TrainingRecord record) {
        TrainingRecord existing = trainingRecordMapper.selectById(recordId);
        if (existing == null || !existing.getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("记录不存在或无权修改");
        }
        record.setId(recordId);
        record.setMemberId(memberId);
        trainingRecordMapper.updateById(record);
    }

    @Override
    public void deleteTrainingRecord(Long memberId, Long recordId) {
        TrainingRecord existing = trainingRecordMapper.selectById(recordId);
        if (existing == null || !existing.getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("记录不存在或无权删除");
        }
        trainingRecordMapper.deleteById(recordId);
    }

    // ============ Renewal ============
    @Override
    public void submitRenewal(Long memberId, MembershipRenewal renewal) {
        Member member = memberMapper.selectById(memberId);
        renewal.setMemberId(memberId);
        renewal.setOldCardType(member.getCardType());
        renewal.setStatus("PENDING");
        renewalMapper.insert(renewal);
    }

    @Override
    public List<MembershipRenewal> getMyRenewals(Long memberId) {
        return renewalMapper.selectList(
                new LambdaQueryWrapper<MembershipRenewal>()
                        .eq(MembershipRenewal::getMemberId, memberId)
                        .orderByDesc(MembershipRenewal::getCreateTime));
    }

    // ============ PT Booking ============
    @Override
    public List<Employee> getCoaches() {
        return employeeMapper.selectList(
                new LambdaQueryWrapper<Employee>()
                        .like(Employee::getPosition, "教练")
                        .orderByAsc(Employee::getId));
    }

    @Override
    public void bookPt(Long memberId, PtBooking booking) {
        Long count = ptBookingMapper.selectCount(
                new LambdaQueryWrapper<PtBooking>()
                        .eq(PtBooking::getCoachId, booking.getCoachId())
                        .eq(PtBooking::getBookingDate, booking.getBookingDate())
                        .eq(PtBooking::getTimeSlot, booking.getTimeSlot())
                        .eq(PtBooking::getStatus, "BOOKED"));
        if (count > 0) {
            throw new IllegalArgumentException("该教练在该时段已被预约");
        }
        booking.setMemberId(memberId);
        booking.setStatus("BOOKED");
        ptBookingMapper.insert(booking);
    }

    @Override
    public List<PtBooking> getMyPtBookings(Long memberId) {
        List<PtBooking> bookings = ptBookingMapper.selectList(
                new LambdaQueryWrapper<PtBooking>()
                        .eq(PtBooking::getMemberId, memberId)
                        .orderByDesc(PtBooking::getBookingDate, PtBooking::getCreateTime));
        for (PtBooking b : bookings) {
            Employee coach = employeeMapper.selectById(b.getCoachId());
            b.setCoachName(coach != null ? coach.getName() : null);
        }
        return bookings;
    }

    @Override
    public void cancelPtBooking(Long memberId, Long bookingId) {
        PtBooking booking = ptBookingMapper.selectById(bookingId);
        if (booking == null || !booking.getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("预约不存在或无权取消");
        }
        booking.setStatus("CANCELLED");
        ptBookingMapper.updateById(booking);
    }

    // ============ Notifications ============
    @Override
    public List<Notification> getMyNotifications(Long memberId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.isNull(Notification::getMemberId).or().eq(Notification::getMemberId, memberId));
        wrapper.orderByDesc(Notification::getCreateTime);
        List<Notification> list = notificationMapper.selectList(wrapper);
        for (Notification n : list) {
            Long count = notificationReadMapper.selectCount(
                    new LambdaQueryWrapper<NotificationRead>()
                            .eq(NotificationRead::getNotificationId, n.getId())
                            .eq(NotificationRead::getMemberId, memberId));
            n.setIsRead(count > 0);
        }
        return list;
    }

    @Override
    public long getUnreadCount(Long memberId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.isNull(Notification::getMemberId).or().eq(Notification::getMemberId, memberId));
        long total = notificationMapper.selectCount(wrapper);
        long read = notificationReadMapper.selectCount(
                new LambdaQueryWrapper<NotificationRead>()
                        .eq(NotificationRead::getMemberId, memberId));
        return total - read;
    }

    @Override
    public void markAsRead(Long memberId, Long notificationId) {
        Long count = notificationReadMapper.selectCount(
                new LambdaQueryWrapper<NotificationRead>()
                        .eq(NotificationRead::getNotificationId, notificationId)
                        .eq(NotificationRead::getMemberId, memberId));
        if (count == 0) {
            NotificationRead nr = new NotificationRead();
            nr.setNotificationId(notificationId);
            nr.setMemberId(memberId);
            nr.setIsRead(true);
            nr.setReadTime(LocalDateTime.now());
            notificationReadMapper.insert(nr);
        }
    }

    @Override
    public void markAllAsRead(Long memberId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.isNull(Notification::getMemberId).or().eq(Notification::getMemberId, memberId));
        List<Notification> all = notificationMapper.selectList(wrapper);
        for (Notification n : all) {
            markAsRead(memberId, n.getId());
        }
    }

    // ============ Avatar ============
    @Override
    public void uploadAvatar(Long memberId, String avatarBase64) {
        Member member = memberMapper.selectById(memberId);
        if (member != null) {
            member.setAvatar(avatarBase64);
            memberMapper.updateById(member);
        }
    }

    @Override
    public void resetAvatar(Long memberId) {
        memberMapper.update(null, new LambdaUpdateWrapper<Member>()
                .eq(Member::getId, memberId)
                .set(Member::getAvatar, null));
    }
}
