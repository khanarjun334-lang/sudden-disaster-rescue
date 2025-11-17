package com.niit.qgj.mapper;

import com.niit.qgj.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {
    List<User> selectAll();
    User selectById(@Param("id") Long id);
    User selectByUsername(@Param("username") String username);
    User selectByPhone(@Param("phone") String phone);
    User selectByEmail(@Param("email") String email);
    User selectByLogin(@Param("login") String login);
    int insert(User user);
    int update(User user);
    int deleteById(@Param("id") Long id);
    List<User> selectPage(@Param("offset") int offset, @Param("size") int size);
    long countAll();
    List<User> selectAdmins();
}