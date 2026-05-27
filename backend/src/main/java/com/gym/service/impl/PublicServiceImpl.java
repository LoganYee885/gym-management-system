package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.dto.LoginRequest;
import com.gym.dto.LoginResponse;
import com.gym.entity.Admin;
import com.gym.entity.Member;
import com.gym.mapper.AdminMapper;
import com.gym.mapper.MemberMapper;
import com.gym.service.PublicService;
import com.gym.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PublicServiceImpl implements PublicService {

    private final AdminMapper adminMapper;
    private final MemberMapper memberMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        if ("ADMIN".equalsIgnoreCase(request.getRole())) {
            Admin admin = adminMapper.selectOne(
                    new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, request.getUsername()));
            if (admin == null || !passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
                throw new IllegalArgumentException("用户名或密码错误");
            }
            String token = jwtUtil.generateToken(admin.getId(), "ADMIN");
            return new LoginResponse(token, "ADMIN", admin.getId(), admin.getName());
        }

        if ("MEMBER".equalsIgnoreCase(request.getRole())) {
            Member member = memberMapper.selectOne(
                    new LambdaQueryWrapper<Member>().eq(Member::getUsername, request.getUsername()));
            if (member == null || !passwordEncoder.matches(request.getPassword(), member.getPassword())) {
                throw new IllegalArgumentException("用户名或密码错误");
            }
            String token = jwtUtil.generateToken(member.getId(), "MEMBER");
            return new LoginResponse(token, "MEMBER", member.getId(), member.getName());
        }

        throw new IllegalArgumentException("无效的角色类型");
    }
}
