package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TeamDao;
import com.niit.qgj.entity.Team;
import com.niit.qgj.service.TeamService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeamServiceImpl implements TeamService {
    private final TeamDao dao;
    public TeamServiceImpl(TeamDao dao) { this.dao = dao; }
    public List<Team> list() { return dao.findAll(); }
    public Optional<Team> get(Long id) { return dao.findById(id); }
    public Team create(Team entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<Team> update(Long id, Team entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}