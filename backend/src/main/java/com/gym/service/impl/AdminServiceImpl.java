package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.DashboardCharts;
import com.gym.dto.DashboardStats;
import com.gym.entity.*;
import com.gym.mapper.*;
import com.gym.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final MemberMapper memberMapper;
    private final EmployeeMapper employeeMapper;
    private final EquipmentMapper equipmentMapper;
    private final CourseMapper courseMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final CheckInMapper checkInMapper;
    private final TrainingRecordMapper trainingRecordMapper;
    private final MembershipRenewalMapper renewalMapper;
    private final PtBookingMapper ptBookingMapper;
    private final NotificationMapper notificationMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalMembers(memberMapper.selectCount(null));
        stats.setTotalEmployees(employeeMapper.selectCount(null));
        stats.setTotalEquipments(equipmentMapper.selectCount(null));
        stats.setTotalCourses(courseMapper.selectCount(null));
        stats.setActiveMembers(memberMapper.selectCount(
                new LambdaQueryWrapper<Member>().gt(Member::getCardExpire, java.time.LocalDate.now())));
        return stats;
    }

    @Override
    public DashboardCharts getDashboardCharts() {
        DashboardCharts charts = new DashboardCharts();

        // Member growth: count members by month for last 12 months
        List<Member> allMembers = memberMapper.selectList(null);
        Map<String, Long> monthCount = new LinkedHashMap<>();
        for (int i = 11; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            monthCount.put(ym.format(DateTimeFormatter.ofPattern("yyyy-MM")), 0L);
        }
        for (Member m : allMembers) {
            if (m.getCreateTime() != null) {
                String key = m.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                if (monthCount.containsKey(key)) {
                    monthCount.put(key, monthCount.get(key) + 1);
                }
            }
        }
        charts.setMemberGrowth(monthCount.entrySet().stream()
                .map(e -> new DashboardCharts.ChartItem(e.getKey(), e.getValue()))
                .collect(Collectors.toList()));

        // Card distribution: count by card type
        Map<String, Long> cardDist = allMembers.stream()
                .filter(m -> m.getCardType() != null)
                .collect(Collectors.groupingBy(Member::getCardType, Collectors.counting()));
        Map<String, String> cardLabel = Map.of("YEAR", "年卡", "QUARTER", "季卡", "MONTH", "月卡", "TIME", "次卡");
        charts.setCardDistribution(cardDist.entrySet().stream()
                .map(e -> new DashboardCharts.ChartItem(cardLabel.getOrDefault(e.getKey(), e.getKey()), e.getValue()))
                .collect(Collectors.toList()));

        // Course enrollment: top enrollments by course
        List<Enrollment> allEnrollments = enrollmentMapper.selectList(null);
        Map<Long, Long> courseCount = allEnrollments.stream()
                .collect(Collectors.groupingBy(Enrollment::getCourseId, Collectors.counting()));
        List<DashboardCharts.ChartItem> enrollmentItems = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : courseCount.entrySet()) {
            Course course = courseMapper.selectById(entry.getKey());
            String name = course != null ? course.getName() : "课程#" + entry.getKey();
            enrollmentItems.add(new DashboardCharts.ChartItem(name, entry.getValue()));
        }
        enrollmentItems.sort((a, b) -> Long.compare((Long) b.getValue(), (Long) a.getValue()));
        charts.setCourseEnrollment(enrollmentItems);
        return charts;
    }

    // ============ Member ============
    @Override
    public Page<Member> getMemberPage(int page, int pageSize, String keyword) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Member::getName, keyword).or().like(Member::getUsername, keyword));
        }
        wrapper.orderByDesc(Member::getCreateTime);
        return memberMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public Member getMemberById(Long id) {
        return memberMapper.selectById(id);
    }

    @Override
    public void addMember(Member member) {
        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setId(null);
        memberMapper.insert(member);
    }

    @Override
    public void updateMember(Member member) {
        if (member.getPassword() != null && !member.getPassword().isEmpty()) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        } else {
            member.setPassword(null);
        }
        memberMapper.updateById(member);
    }

    @Override
    public void deleteMember(Long id) {
        memberMapper.deleteById(id);
    }

    // ============ Employee ============
    @Override
    public Page<Employee> getEmployeePage(int page, int pageSize, String keyword) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Employee::getName, keyword);
        }
        wrapper.orderByDesc(Employee::getCreateTime);
        return employeeMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeMapper.selectById(id);
    }

    @Override
    public void addEmployee(Employee employee) {
        employee.setId(null);
        employeeMapper.insert(employee);
    }

    @Override
    public void updateEmployee(Employee employee) {
        employeeMapper.updateById(employee);
    }

    @Override
    public void deleteEmployee(Long id) {
        employeeMapper.deleteById(id);
    }

    // ============ Equipment ============
    @Override
    public Page<Equipment> getEquipmentPage(int page, int pageSize, String keyword) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Equipment::getName, keyword);
        }
        wrapper.orderByDesc(Equipment::getCreateTime);
        return equipmentMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public Equipment getEquipmentById(Long id) {
        return equipmentMapper.selectById(id);
    }

    @Override
    public void addEquipment(Equipment equipment) {
        equipment.setId(null);
        equipmentMapper.insert(equipment);
    }

    @Override
    public void updateEquipment(Equipment equipment) {
        equipmentMapper.updateById(equipment);
    }

    @Override
    public void deleteEquipment(Long id) {
        equipmentMapper.deleteById(id);
    }

    // ============ Course ============
    @Override
    public Page<Course> getCoursePage(int page, int pageSize, String keyword) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Course::getName, keyword);
        }
        wrapper.orderByDesc(Course::getCreateTime);
        Page<Course> result = courseMapper.selectPage(new Page<>(page, pageSize), wrapper);
        for (Course c : result.getRecords()) {
            if (c.getCoachId() != null) {
                Employee coach = employeeMapper.selectById(c.getCoachId());
                c.setCoachName(coach != null ? coach.getName() : null);
            }
        }
        return result;
    }

    @Override
    public Course getCourseById(Long id) {
        Course course = courseMapper.selectById(id);
        if (course != null && course.getCoachId() != null) {
            Employee coach = employeeMapper.selectById(course.getCoachId());
            course.setCoachName(coach != null ? coach.getName() : null);
        }
        return course;
    }

    @Override
    public void addCourse(Course course) {
        course.setId(null);
        courseMapper.insert(course);
    }

    @Override
    public void updateCourse(Course course) {
        courseMapper.updateById(course);
    }

    @Override
    public void deleteCourse(Long id) {
        courseMapper.deleteById(id);
    }

    // ============ Enrollment ============
    @Override
    public Page<Enrollment> getEnrollmentPage(int page, int pageSize) {
        return enrollmentMapper.selectPage(new Page<>(page, pageSize),
                new LambdaQueryWrapper<Enrollment>().orderByDesc(Enrollment::getCreateTime));
    }

    @Override
    public void updateEnrollmentStatus(Long id, String status) {
        Enrollment en = enrollmentMapper.selectById(id);
        if (en == null) {
            throw new IllegalArgumentException("报名记录不存在");
        }
        en.setStatus(status);
        enrollmentMapper.updateById(en);
    }

    // ============ Check-in Management ============
    @Override
    public Page<CheckIn> getCheckInPage(int page, int pageSize, String date, String keyword) {
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        if (date != null && !date.isEmpty()) {
            wrapper.eq(CheckIn::getCheckInDate, LocalDate.parse(date));
        }
        if (keyword != null && !keyword.isEmpty()) {
            List<Long> memberIds = memberMapper.selectList(
                    new LambdaQueryWrapper<Member>().like(Member::getName, keyword))
                    .stream().map(Member::getId).collect(Collectors.toList());
            if (memberIds.isEmpty()) {
                Page<CheckIn> empty = new Page<>(page, pageSize);
                empty.setRecords(List.of());
                empty.setTotal(0);
                return empty;
            }
            wrapper.in(CheckIn::getMemberId, memberIds);
        }
        wrapper.orderByDesc(CheckIn::getCheckInDate, CheckIn::getCheckInTime);
        Page<CheckIn> result = checkInMapper.selectPage(new Page<>(page, pageSize), wrapper);
        for (CheckIn ci : result.getRecords()) {
            Member member = memberMapper.selectById(ci.getMemberId());
            ci.setMemberName(member != null ? member.getName() : null);
        }
        return result;
    }

    // ============ Training Record Management ============
    @Override
    public Page<TrainingRecord> getTrainingRecordPage(int page, int pageSize, Long memberId) {
        LambdaQueryWrapper<TrainingRecord> wrapper = new LambdaQueryWrapper<>();
        if (memberId != null) {
            wrapper.eq(TrainingRecord::getMemberId, memberId);
        }
        wrapper.orderByDesc(TrainingRecord::getRecordDate, TrainingRecord::getCreateTime);
        Page<TrainingRecord> result = trainingRecordMapper.selectPage(new Page<>(page, pageSize), wrapper);
        for (TrainingRecord tr : result.getRecords()) {
            Member member = memberMapper.selectById(tr.getMemberId());
            tr.setMemberName(member != null ? member.getName() : null);
        }
        return result;
    }

    // ============ Renewal Management ============
    @Override
    public Page<MembershipRenewal> getRenewalPage(int page, int pageSize, String status) {
        LambdaQueryWrapper<MembershipRenewal> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(MembershipRenewal::getStatus, status);
        }
        wrapper.orderByDesc(MembershipRenewal::getCreateTime);
        Page<MembershipRenewal> result = renewalMapper.selectPage(new Page<>(page, pageSize), wrapper);
        for (MembershipRenewal r : result.getRecords()) {
            Member member = memberMapper.selectById(r.getMemberId());
            r.setMemberName(member != null ? member.getName() : null);
        }
        return result;
    }

    @Override
    @Transactional
    public void approveRenewal(Long id) {
        MembershipRenewal renewal = renewalMapper.selectById(id);
        if (renewal == null || !"PENDING".equals(renewal.getStatus())) {
            throw new IllegalArgumentException("续费申请不存在或已处理");
        }
        Member member = memberMapper.selectById(renewal.getMemberId());
        if (member == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        // Update card type
        member.setCardType(renewal.getNewCardType());
        // Extend expiry: from current expiry (or today if expired) + duration months
        LocalDate base = member.getCardExpire();
        if (base == null || base.isBefore(LocalDate.now())) {
            base = LocalDate.now();
        }
        member.setCardExpire(base.plusMonths(renewal.getRenewDuration()));
        memberMapper.updateById(member);

        renewal.setStatus("APPROVED");
        renewalMapper.updateById(renewal);
    }

    @Override
    public void rejectRenewal(Long id, String remark) {
        MembershipRenewal renewal = renewalMapper.selectById(id);
        if (renewal == null || !"PENDING".equals(renewal.getStatus())) {
            throw new IllegalArgumentException("续费申请不存在或已处理");
        }
        renewal.setStatus("REJECTED");
        renewal.setRemark(remark != null ? remark : renewal.getRemark());
        renewalMapper.updateById(renewal);
    }

    // ============ PT Booking Management ============
    @Override
    public Page<PtBooking> getPtBookingPage(int page, int pageSize, Long coachId, String date, String status) {
        LambdaQueryWrapper<PtBooking> wrapper = new LambdaQueryWrapper<>();
        if (coachId != null) {
            wrapper.eq(PtBooking::getCoachId, coachId);
        }
        if (date != null && !date.isEmpty()) {
            wrapper.eq(PtBooking::getBookingDate, LocalDate.parse(date));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(PtBooking::getStatus, status);
        }
        wrapper.orderByDesc(PtBooking::getBookingDate, PtBooking::getCreateTime);
        Page<PtBooking> result = ptBookingMapper.selectPage(new Page<>(page, pageSize), wrapper);
        for (PtBooking b : result.getRecords()) {
            Member member = memberMapper.selectById(b.getMemberId());
            b.setMemberName(member != null ? member.getName() : null);
            Employee coach = employeeMapper.selectById(b.getCoachId());
            b.setCoachName(coach != null ? coach.getName() : null);
        }
        return result;
    }

    // ============ Notification Management ============
    @Override
    public void sendNotification(Notification notification) {
        notificationMapper.insert(notification);
    }

    @Override
    public Page<Notification> getNotificationPage(int page, int pageSize) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notification::getCreateTime);
        return notificationMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    // ============ Avatar ============
    @Override
    public void uploadEmployeeAvatar(Long id, String avatarBase64) {
        Employee employee = employeeMapper.selectById(id);
        if (employee != null) {
            employee.setAvatar(avatarBase64);
            employeeMapper.updateById(employee);
        }
    }
}
