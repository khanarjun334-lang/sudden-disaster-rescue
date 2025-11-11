package com.niit.qgj.service;

import com.niit.qgj.entity.User;
import com.niit.qgj.common.PageRequest;
import com.niit.qgj.common.PageResponse;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<User> list();

    Optional<User> get(Long id);

    User create(User entity);

    Optional<User> update(Long id, User entity);

    boolean delete(Long id);

    PageResponse<User> page(PageRequest request);
}