package com.niit.qgj.dao;

import com.niit.qgj.entity.VolunteerApplication;
import com.niit.qgj.mapper.VolunteerApplicationMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class VolunteerApplicationDao {
    private final VolunteerApplicationMapper mapper;
    public VolunteerApplicationDao(VolunteerApplicationMapper mapper) { this.mapper = mapper; }
    public Optional<VolunteerApplication> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }
    public Optional<VolunteerApplication> findLatestByUserId(Long userId) { return Optional.ofNullable(mapper.selectLatestByUserId(userId)); }
    public List<VolunteerApplication> findPage(String status, int offset, int size) { return mapper.selectPage(status, offset, size); }
    public long countByStatus(String status) { return mapper.countByStatus(status); }
    public int insert(VolunteerApplication entity) { return mapper.insert(entity); }
    public int update(VolunteerApplication entity) { return mapper.update(entity); }
    public void initDDL() { mapper.initDDL(); }
}
