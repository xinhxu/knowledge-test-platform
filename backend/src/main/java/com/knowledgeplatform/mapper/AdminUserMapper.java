package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.AdminUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface AdminUserMapper extends BaseMapper<AdminUser> {
    @Select("SELECT * FROM admin_user WHERE username = #{username} LIMIT 1")
    AdminUser selectByUsername(@Param("username") String username);
}
