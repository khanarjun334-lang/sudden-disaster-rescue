package com.niit.qgj.service.impl;

import com.niit.qgj.dao.OauthAccountDao;
import com.niit.qgj.entity.OauthAccount;
import com.niit.qgj.service.OauthAccountService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OauthAccountServiceImpl implements OauthAccountService {
    private final OauthAccountDao dao;
    public OauthAccountServiceImpl(OauthAccountDao dao) { this.dao = dao; }
    public List<OauthAccount> list() { return dao.findAll(); }
    public Optional<OauthAccount> get(Long id) { return dao.findById(id); }
    public OauthAccount create(OauthAccount entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<OauthAccount> update(Long id, OauthAccount entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}