package com.niit.qgj.mapper;

import com.niit.qgj.entity.OauthAccount;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OauthAccountMapper {
    List<OauthAccount> selectAll();
    OauthAccount selectById(@Param("id") Long id);
    OauthAccount selectByProviderAndOpenId(@Param("provider") String provider, @Param("openId") String openId);
    int insert(OauthAccount entity);
    int update(OauthAccount entity);
    int deleteById(@Param("id") Long id);
    List<OauthAccount> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}