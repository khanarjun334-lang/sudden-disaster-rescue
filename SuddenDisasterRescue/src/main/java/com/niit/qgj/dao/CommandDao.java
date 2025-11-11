package com.niit.qgj.dao;

import com.niit.qgj.entity.Command;
import com.niit.qgj.mapper.CommandMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CommandDao {

    private final CommandMapper mapper;

    public CommandDao(CommandMapper mapper) { this.mapper = mapper; }

    public List<Command> findAll() { return mapper.selectAll(); }

    public Optional<Command> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(Command entity) { return mapper.insert(entity); }

    public int update(Command entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<Command> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}