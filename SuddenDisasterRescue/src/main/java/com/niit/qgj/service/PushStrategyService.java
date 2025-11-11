package com.niit.qgj.service;

import com.niit.qgj.entity.PushStrategy;

import java.util.List;
import java.util.Optional;

public interface PushStrategyService {
    List<PushStrategy> list();
    Optional<PushStrategy> get(Long id);
    PushStrategy create(PushStrategy entity);
    Optional<PushStrategy> update(Long id, PushStrategy entity);
    boolean delete(Long id);
}