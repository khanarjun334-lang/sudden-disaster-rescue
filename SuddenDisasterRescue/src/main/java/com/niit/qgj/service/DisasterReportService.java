package com.niit.qgj.service;

import com.niit.qgj.entity.DisasterReport;

import java.util.List;
import java.util.Optional;

public interface DisasterReportService {
    List<DisasterReport> list();
    Optional<DisasterReport> get(Long id);
    DisasterReport create(DisasterReport entity);
    Optional<DisasterReport> update(Long id, DisasterReport entity);
    boolean delete(Long id);
}