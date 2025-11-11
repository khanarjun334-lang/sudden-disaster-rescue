package com.niit.qgj.service.impl;

import com.niit.qgj.dao.PushStrategyDao;
import com.niit.qgj.entity.PushStrategy;
import com.niit.qgj.service.PushStrategyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PushStrategyServiceImpl implements PushStrategyService {
    private final PushStrategyDao dao;
    public PushStrategyServiceImpl(PushStrategyDao dao) { this.dao = dao; }
    public List<PushStrategy> list() { return dao.findAll(); }
    public Optional<PushStrategy> get(Long id) { return dao.findById(id); }
    public PushStrategy create(PushStrategy entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<PushStrategy> update(Long id, PushStrategy entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}