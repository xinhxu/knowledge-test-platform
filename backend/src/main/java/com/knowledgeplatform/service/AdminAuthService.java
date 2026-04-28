package com.knowledgeplatform.service;

import java.util.Map;

public interface AdminAuthService {
    Map<String, Object> login(String username, String password);
}
