package com.niit.qgj.dao;

import com.niit.qgj.entity.User;
import com.niit.qgj.mapper.UserMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final UserMapper mapper;

    public UserDao(UserMapper mapper) { this.mapper = mapper; }

    public List<User> findAll() { return mapper.selectAll(); }

    public Optional<User> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(User user) { return mapper.insert(user); }

    public int update(User user) { return mapper.update(user); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<User> findPage(int offset, int size) { return mapper.selectPage(offset, size); }

    public long countAll() { return mapper.countAll(); }
}