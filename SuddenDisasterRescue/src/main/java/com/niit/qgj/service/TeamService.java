package com.niit.qgj.service;

import com.niit.qgj.entity.Team;

import java.util.List;
import java.util.Optional;

public interface TeamService {
    List<Team> list();
    Optional<Team> get(Long id);
    Team create(Team entity);
    Optional<Team> update(Long id, Team entity);
    boolean delete(Long id);
}