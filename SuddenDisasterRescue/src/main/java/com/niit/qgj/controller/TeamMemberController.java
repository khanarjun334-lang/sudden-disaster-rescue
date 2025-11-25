package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.TeamMember;
import com.niit.qgj.service.TeamMemberService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/team-members")
public class TeamMemberController {

    @Resource
    private TeamMemberService teamMemberService;

    @GetMapping("/getAll")
    public Result<List<TeamMember>> getAll(){
        return Result.ok(teamMemberService.getAll());
    }

    @GetMapping("/byTeam/{teamId}")
    public Result<List<TeamMember>> byTeam(@PathVariable Long teamId){
        return Result.ok(teamMemberService.getByTeamId(teamId));
    }

    @PostMapping("/create")
    public Result<TeamMember> create(@RequestBody TeamMember payload){
        Long teamId = payload.getTeam()!=null ? payload.getTeam().getId() : null;
        Long userId = payload.getUser()!=null ? payload.getUser().getId() : null;
        String role = payload.getRole();
        return Result.ok(teamMemberService.create(teamId, userId, role));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id){
        teamMemberService.delete(id);
        return Result.ok();
    }
}

