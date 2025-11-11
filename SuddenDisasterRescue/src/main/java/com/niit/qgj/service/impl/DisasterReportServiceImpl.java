package com.niit.qgj.service.impl;

import com.niit.qgj.dao.DisasterReportDao;
import com.niit.qgj.entity.DisasterReport;
import com.niit.qgj.service.DisasterReportService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DisasterReportServiceImpl implements DisasterReportService {
    private final DisasterReportDao dao;
    public DisasterReportServiceImpl(DisasterReportDao dao) { this.dao = dao; }
    public List<DisasterReport> list() { return dao.findAll(); }
    public Optional<DisasterReport> get(Long id) { return dao.findById(id); }
    public DisasterReport create(DisasterReport entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<DisasterReport> update(Long id, DisasterReport entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}