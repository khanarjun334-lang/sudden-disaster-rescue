package com.niit.qgj.service.impl;

import com.niit.qgj.dao.CommandDao;
import com.niit.qgj.entity.Command;
import com.niit.qgj.service.CommandService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @deprecated 指令管理模块已废弃，不再使用
 */
@Deprecated
@Service
public class CommandServiceImpl implements CommandService {
    private final CommandDao dao;
    public CommandServiceImpl(CommandDao dao) { this.dao = dao; }
    public List<Command> list() { return dao.findAll(); }
    public Optional<Command> get(Long id) { return dao.findById(id); }
    public Command create(Command entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<Command> update(Long id, Command entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}