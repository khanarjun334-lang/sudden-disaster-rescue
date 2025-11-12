package com.niit.qgj.dao;

import com.niit.qgj.entity.OauthAccount;
import com.niit.qgj.mapper.OauthAccountMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OauthAccountDao {

    private final OauthAccountMapper mapper;

    public OauthAccountDao(OauthAccountMapper mapper) { this.mapper = mapper; }

    public List<OauthAccount> findAll() { return mapper.selectAll(); }

    public Optional<OauthAccount> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public Optional<OauthAccount> findByProviderAndOpenId(String provider, String openId) {
        return Optional.ofNullable(mapper.selectByProviderAndOpenId(provider, openId));
    }

    public int insert(OauthAccount entity) { return mapper.insert(entity); }

    public int update(OauthAccount entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<OauthAccount> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}