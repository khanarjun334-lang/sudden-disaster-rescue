package com.niit.qgj.service.impl;

import com.niit.qgj.dao.DisasterEventReportDao;
import com.niit.qgj.entity.DisasterEventReport;
import com.niit.qgj.service.DisasterEventReportService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DisasterEventReportServiceImpl implements DisasterEventReportService {
    private final DisasterEventReportDao dao;
    public DisasterEventReportServiceImpl(DisasterEventReportDao dao) { this.dao = dao; }
    public List<DisasterEventReport> list() { return dao.findAll(); }
    public Optional<DisasterEventReport> get(Long id) { return dao.findById(id); }
    public DisasterEventReport create(DisasterEventReport entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<DisasterEventReport> update(Long id, DisasterEventReport entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}