package com.niit.qgj.service;

import com.niit.qgj.entity.DisasterEvent;

import java.util.List;
import java.util.Optional;

public interface DisasterEventService {
    List<DisasterEvent> list();
    Optional<DisasterEvent> get(Long id);
    DisasterEvent create(DisasterEvent entity);
    Optional<DisasterEvent> update(Long id, DisasterEvent entity);
    boolean delete(Long id);
}