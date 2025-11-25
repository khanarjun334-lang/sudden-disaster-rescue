package com.niit.qgj.dao;

import com.niit.qgj.entity.TeamMember;
import com.niit.qgj.mapper.TeamMemberMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TeamMemberDao {
    private final TeamMemberMapper mapper;
    public TeamMemberDao(TeamMemberMapper mapper) { this.mapper = mapper; }
    public List<TeamMember> findAll() { return mapper.selectAll(); }
    public List<TeamMember> findByTeamId(Long teamId) { return mapper.selectByTeamId(teamId); }
    public int insert(TeamMember tm) { return mapper.insert(tm); }
    public int deleteById(Long id) { return mapper.deleteById(id); }
    public void initDDL() { mapper.initDDL(); }
    public void initSeed() {
        try { mapper.initSeedFireCaptain(); } catch (Exception ignored) {}
        try { mapper.initSeedFireMember(); } catch (Exception ignored) {}
        try { mapper.initSeedBlueCaptain(); } catch (Exception ignored) {}
        try { mapper.initSeedBlueMember(); } catch (Exception ignored) {}
    }
}
