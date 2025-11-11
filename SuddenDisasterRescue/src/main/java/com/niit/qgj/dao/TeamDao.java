package com.niit.qgj.dao;

import com.niit.qgj.entity.Team;
import com.niit.qgj.mapper.TeamMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TeamDao {

    private final TeamMapper mapper;

    public TeamDao(TeamMapper mapper) { this.mapper = mapper; }

    public List<Team> findAll() { return mapper.selectAll(); }

    public Optional<Team> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(Team entity) { return mapper.insert(entity); }

    public int update(Team entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<Team> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}