package com.niit.qgj.security;

import cn.dev33.satoken.stp.StpInterface;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.enums.UserType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class StpInterfaceImpl implements StpInterface {

    private final UserDao userDao;

    public StpInterfaceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 当前按角色控制，无细粒度权限
        return Collections.emptyList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long uid = Long.parseLong(String.valueOf(loginId));
        Optional<User> ou = userDao.findById(uid);
        if (!ou.isPresent()) {
            return Collections.emptyList();
        }
        UserType ut = ou.get().getUserType();
        switch (ut) {
            case ADMIN:
                return java.util.Collections.singletonList("admin");
            case TEAM_MEMBER:
                return java.util.Collections.singletonList("team_member");
            case VOLUNTEER:
                return java.util.Collections.singletonList("volunteer");
            case USER:
            default:
                return java.util.Collections.singletonList("user");
        }
    }
}