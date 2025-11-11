package com.niit.qgj.service.impl;

import com.niit.qgj.dao.UserDao;
import com.niit.qgj.common.PageRequest;
import com.niit.qgj.common.PageResponse;
import com.niit.qgj.common.PageUtil;
import com.niit.qgj.entity.User;
import com.niit.qgj.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao dao;

    public UserServiceImpl(UserDao dao) {
        this.dao = dao;
    }

    public List<User> list() { return dao.findAll(); }

    public Optional<User> get(Long id) { return dao.findById(id); }
    public User create(User entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<User> update(Long id, User entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }

    public boolean delete(Long id) { return dao.deleteById(id) > 0; }

    @Override
    public PageResponse<User> page(PageRequest request) {
        List<User> list = dao.findPage(request.getOffset(), request.getSize());
        long total = dao.countAll();
        return PageUtil.of(list, total, request.getPage(), request.getSize());
    }
}