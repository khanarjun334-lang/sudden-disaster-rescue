package com.niit.qgj.dao;

import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.mapper.DisasterEventMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DisasterEventDao {

    private final DisasterEventMapper mapper;

    public DisasterEventDao(DisasterEventMapper mapper) { this.mapper = mapper; }

    public List<DisasterEvent> findAll() { return mapper.selectAll(); }

    public Optional<DisasterEvent> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(DisasterEvent entity) { return mapper.insert(entity); }

    public int update(DisasterEvent entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<DisasterEvent> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }

    public Optional<DisasterEvent> findNearbyByTitleRecent(String title, java.math.BigDecimal latMin, java.math.BigDecimal latMax, java.math.BigDecimal lngMin, java.math.BigDecimal lngMax) {
        return Optional.ofNullable(mapper.selectNearbyByTitleRecent(title, latMin, latMax, lngMin, lngMax));
    }
}