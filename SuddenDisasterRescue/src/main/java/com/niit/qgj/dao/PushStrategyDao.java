package com.niit.qgj.dao;

import com.niit.qgj.entity.PushStrategy;
import com.niit.qgj.mapper.PushStrategyMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PushStrategyDao {

    private final PushStrategyMapper mapper;

    public PushStrategyDao(PushStrategyMapper mapper) { this.mapper = mapper; }

    public List<PushStrategy> findAll() { return mapper.selectAll(); }

    public Optional<PushStrategy> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(PushStrategy entity) { return mapper.insert(entity); }

    public int update(PushStrategy entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<PushStrategy> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}