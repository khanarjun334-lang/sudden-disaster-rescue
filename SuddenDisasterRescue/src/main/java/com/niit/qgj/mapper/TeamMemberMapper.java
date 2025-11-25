package com.niit.qgj.mapper;

import com.niit.qgj.entity.TeamMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeamMemberMapper {
    List<TeamMember> selectAll();
    List<TeamMember> selectByTeamId(@Param("teamId") Long teamId);
    int insert(TeamMember tm);
    int deleteById(@Param("id") Long id);
    void initDDL();
    void initSeedFireCaptain();
    void initSeedFireMember();
    void initSeedBlueCaptain();
    void initSeedBlueMember();
}
