package com.niit.qgj.service;

import com.niit.qgj.entity.DisasterEventReport;

import java.util.List;
import java.util.Optional;

public interface DisasterEventReportService {
    List<DisasterEventReport> list();
    Optional<DisasterEventReport> get(Long id);
    DisasterEventReport create(DisasterEventReport entity);
    Optional<DisasterEventReport> update(Long id, DisasterEventReport entity);
    boolean delete(Long id);
}