package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TeamMemberDao;
import com.niit.qgj.entity.Team;
import com.niit.qgj.entity.TeamMember;
import com.niit.qgj.entity.User;
import com.niit.qgj.service.TeamMemberService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TeamMemberServiceImpl implements TeamMemberService {

    @Resource
    private TeamMemberDao teamMemberDao;

    private void ensureInit() {
        try { teamMemberDao.initDDL(); } catch (Exception ignored) {}
        try {
            List<TeamMember> all = teamMemberDao.findAll();
            if (all == null || all.isEmpty()) {
                teamMemberDao.initSeed();
            }
        } catch (Exception ignored) {
            try { teamMemberDao.initSeed(); } catch (Exception ignored2) {}
        }
    }

    @Override
    public List<TeamMember> getAll() {
        ensureInit();
        return teamMemberDao.findAll();
    }

    @Override
    public List<TeamMember> getByTeamId(Long teamId) {
        ensureInit();
        return teamMemberDao.findByTeamId(teamId);
    }

    @Override
    public TeamMember create(Long teamId, Long userId, String role) {
        ensureInit();
        TeamMember tm = new TeamMember();
        Team team = new Team();
        team.setId(teamId);
        User user = new User();
        user.setId(userId);
        tm.setTeam(team);
        tm.setUser(user);
        tm.setRole(role);
        tm.setStatus("active");
        tm.setCreatedAt(LocalDateTime.now());
        teamMemberDao.insert(tm);
        return tm;
    }

    @Override
    public void delete(Long id) {
        ensureInit();
        teamMemberDao.deleteById(id);
    }
}
