package com.niit.qgj.service;

import com.niit.qgj.entity.TeamMember;

import java.util.List;

public interface TeamMemberService {
    List<TeamMember> getAll();
    List<TeamMember> getByTeamId(Long teamId);
    TeamMember create(Long teamId, Long userId, String role);
    void delete(Long id);
}

