package com.niit.qgj.service.impl;

import com.niit.qgj.dao.DisasterEventDao;
import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.service.DisasterEventService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DisasterEventServiceImpl implements DisasterEventService {
    private final DisasterEventDao dao;

    public DisasterEventServiceImpl(DisasterEventDao dao) { this.dao = dao; }

    public List<DisasterEvent> list() { return dao.findAll(); }
    public Optional<DisasterEvent> get(Long id) { return dao.findById(id); }
    public DisasterEvent create(DisasterEvent entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<DisasterEvent> update(Long id, DisasterEvent entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}