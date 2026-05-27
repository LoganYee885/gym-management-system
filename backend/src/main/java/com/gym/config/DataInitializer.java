package com.gym.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.entity.*;
import com.gym.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AdminMapper adminMapper;
    private final MemberMapper memberMapper;
    private final EmployeeMapper employeeMapper;
    private final EquipmentMapper equipmentMapper;
    private final CourseMapper courseMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initAdmin();
        initMembers();
        initEmployees();
        initEquipment();
        initCourses();
        log.info("Database initialization completed.");
    }

    private void initAdmin() {
        if (adminMapper.selectCount(null) > 0) return;
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setName("系统管理员");
        admin.setPhone("13800000000");
        adminMapper.insert(admin);
        log.info("Admin account created: admin/123456");
    }

    private void initMembers() {
        if (memberMapper.selectCount(null) > 0) return;
        Member m1 = new Member();
        m1.setUsername("member1");
        m1.setPassword(passwordEncoder.encode("123456"));
        m1.setName("张健身");
        m1.setPhone("13900000001");
        m1.setAge(25);
        m1.setGender("MALE");
        m1.setCardType("YEAR");
        m1.setCardExpire(LocalDate.of(2026, 12, 31));
        memberMapper.insert(m1);

        Member m2 = new Member();
        m2.setUsername("member2");
        m2.setPassword(passwordEncoder.encode("123456"));
        m2.setName("李健美");
        m2.setPhone("13900000002");
        m2.setAge(28);
        m2.setGender("FEMALE");
        m2.setCardType("MONTH");
        m2.setCardExpire(LocalDate.of(2026, 6, 30));
        memberMapper.insert(m2);
        log.info("Test members created: member1/123456, member2/123456");
    }

    private void initEmployees() {
        if (employeeMapper.selectCount(null) > 0) return;
        Employee e1 = new Employee();
        e1.setName("王大壮");
        e1.setPhone("13700000001");
        e1.setPosition("私教教练");
        e1.setSalary(new BigDecimal("8000.00"));
        e1.setHireDate(LocalDate.of(2025, 1, 15));
        employeeMapper.insert(e1);

        Employee e2 = new Employee();
        e2.setName("赵美丽");
        e2.setPhone("13700000002");
        e2.setPosition("前台接待");
        e2.setSalary(new BigDecimal("5000.00"));
        e2.setHireDate(LocalDate.of(2025, 6, 1));
        employeeMapper.insert(e2);

        Employee e3 = new Employee();
        e3.setName("刘力量");
        e3.setPhone("13700000003");
        e3.setPosition("团课教练");
        e3.setSalary(new BigDecimal("7500.00"));
        e3.setHireDate(LocalDate.of(2025, 3, 20));
        employeeMapper.insert(e3);
        log.info("Test employees created.");
    }

    private void initEquipment() {
        if (equipmentMapper.selectCount(null) > 0) return;
        Equipment eq1 = new Equipment();
        eq1.setName("跑步机");
        eq1.setQuantity(10);
        eq1.setStatus("NORMAL");
        eq1.setLocation("有氧区");
        eq1.setPurchaseDate(LocalDate.of(2025, 1, 10));
        equipmentMapper.insert(eq1);

        Equipment eq2 = new Equipment();
        eq2.setName("史密斯机");
        eq2.setQuantity(3);
        eq2.setStatus("NORMAL");
        eq2.setLocation("力量区");
        eq2.setPurchaseDate(LocalDate.of(2025, 2, 15));
        equipmentMapper.insert(eq2);

        Equipment eq3 = new Equipment();
        eq3.setName("哑铃套装");
        eq3.setQuantity(5);
        eq3.setStatus("NORMAL");
        eq3.setLocation("自由重量区");
        eq3.setPurchaseDate(LocalDate.of(2025, 3, 1));
        equipmentMapper.insert(eq3);

        Equipment eq4 = new Equipment();
        eq4.setName("动感单车");
        eq4.setQuantity(8);
        eq4.setStatus("REPAIR");
        eq4.setLocation("单车房");
        eq4.setPurchaseDate(LocalDate.of(2025, 1, 20));
        equipmentMapper.insert(eq4);
        log.info("Test equipment created.");
    }

    private void initCourses() {
        if (courseMapper.selectCount(null) > 0) return;
        Course c1 = new Course();
        c1.setName("私教增肌课");
        c1.setCoachId(1L);
        c1.setTime("每周一三五 10:00-11:00");
        c1.setCapacity(5);
        c1.setPrice(new BigDecimal("299.00"));
        c1.setDescription("一对一私教指导，针对增肌塑形");
        courseMapper.insert(c1);

        Course c2 = new Course();
        c2.setName("瑜伽初级班");
        c2.setCoachId(2L);
        c2.setTime("每周二四 18:30-19:30");
        c2.setCapacity(20);
        c2.setPrice(new BigDecimal("99.00"));
        c2.setDescription("适合初学者的瑜伽课程");
        courseMapper.insert(c2);

        Course c3 = new Course();
        c3.setName("燃脂搏击操");
        c3.setCoachId(3L);
        c3.setTime("每周六 15:00-16:00");
        c3.setCapacity(15);
        c3.setPrice(new BigDecimal("79.00"));
        c3.setDescription("高强度燃脂训练，释放压力");
        courseMapper.insert(c3);

        Course c4 = new Course();
        c4.setName("动感单车进阶");
        c4.setCoachId(1L);
        c4.setTime("每周日 09:00-10:00");
        c4.setCapacity(10);
        c4.setPrice(new BigDecimal("129.00"));
        c4.setDescription("进阶单车训练，提升心肺功能");
        courseMapper.insert(c4);
        log.info("Test courses created.");
    }
}
