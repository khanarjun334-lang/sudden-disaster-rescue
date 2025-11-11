package com.niit.qgj.dao;

import com.niit.qgj.entity.DisasterReport;
import com.niit.qgj.mapper.DisasterReportMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DisasterReportDao {

    private final DisasterReportMapper mapper;

    public DisasterReportDao(DisasterReportMapper mapper) { this.mapper = mapper; }

    public List<DisasterReport> findAll() { return mapper.selectAll(); }

    public Optional<DisasterReport> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(DisasterReport entity) { return mapper.insert(entity); }

    public int update(DisasterReport entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<DisasterReport> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}