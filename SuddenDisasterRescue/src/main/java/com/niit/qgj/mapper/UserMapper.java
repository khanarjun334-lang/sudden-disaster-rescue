package com.niit.qgj.mapper;

import com.niit.qgj.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {
    List<User> selectAll();
    User selectById(@Param("id") Long id);
    int insert(User user);
    int update(User user);
    int deleteById(@Param("id") Long id);
    List<User> selectPage(@Param("offset") int offset, @Param("size") int size);
    long countAll();
}