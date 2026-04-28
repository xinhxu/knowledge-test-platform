package com.knowledgeplatform.service.impl;

import com.knowledgeplatform.entity.AdminUser;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.mapper.AdminUserMapper;
import com.knowledgeplatform.service.AdminAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminAuthServiceImpl implements AdminAuthService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Override
    public Map<String, Object> login(String username, String password) {
        AdminUser adminUser = adminUserMapper.selectByUsername(username);
        if (adminUser == null || adminUser.getStatus() == null || adminUser.getStatus() != 1) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!adminUser.getPassword().equals(password)) {
            throw new BusinessException("用户名或密码错误");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "登录成功");
        result.put("token", UUID.randomUUID().toString());

        Map<String, Object> user = new HashMap<>();
        user.put("id", adminUser.getId());
        user.put("username", adminUser.getUsername());
        user.put("nickname", adminUser.getNickname());
        user.put("avatar", "");
        result.put("user", user);
        return result;
    }
}
