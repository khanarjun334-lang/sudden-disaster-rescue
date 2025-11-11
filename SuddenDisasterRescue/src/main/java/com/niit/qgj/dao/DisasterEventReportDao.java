package com.niit.qgj.dao;

import com.niit.qgj.entity.DisasterEventReport;
import com.niit.qgj.mapper.DisasterEventReportMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DisasterEventReportDao {

    private final DisasterEventReportMapper mapper;

    public DisasterEventReportDao(DisasterEventReportMapper mapper) { this.mapper = mapper; }

    public List<DisasterEventReport> findAll() { return mapper.selectAll(); }

    public Optional<DisasterEventReport> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(DisasterEventReport entity) { return mapper.insert(entity); }

    public int update(DisasterEventReport entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<DisasterEventReport> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}