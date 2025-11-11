package com.niit.qgj.service;

import com.niit.qgj.entity.Command;

import java.util.List;
import java.util.Optional;

public interface CommandService {
    List<Command> list();
    Optional<Command> get(Long id);
    Command create(Command entity);
    Optional<Command> update(Long id, Command entity);
    boolean delete(Long id);
}