package com.niit.qgj.service;

import com.niit.qgj.entity.OauthAccount;

import java.util.List;
import java.util.Optional;

public interface OauthAccountService {
    List<OauthAccount> list();
    Optional<OauthAccount> get(Long id);
    OauthAccount create(OauthAccount entity);
    Optional<OauthAccount> update(Long id, OauthAccount entity);
    boolean delete(Long id);
}