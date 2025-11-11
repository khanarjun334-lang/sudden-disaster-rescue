package com.niit.qgj.typehandler;

import com.niit.qgj.entity.enums.*;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 通用枚举 TypeHandler：
 * - 写入时使用枚举常量名的小写形式（如 USER -> "user"）
 * - 读取时将数据库字符串转为大写再匹配枚举（如 "user" -> USER）
 *
 * 适配数据库中广泛使用的小写/驼峰枚举代码值，同时保证与 Java 枚举常量名一致。
 */
@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes({
        Channel.class,
        MessageStatus.class,
        AudienceType.class,
        ReportStatus.class,
        EventStatus.class,
        TaskStatus.class,
        TaskType.class,
        AssignmentStatus.class,
        AssignmentType.class,
        CommandStatus.class,
        UserType.class,
        UserStatus.class
})
public class LowercaseEnumTypeHandler<E extends Enum<E>> extends BaseTypeHandler<E> {

    private final Class<E> type;

    public LowercaseEnumTypeHandler(Class<E> type) {
        if (type == null) {
            throw new IllegalArgumentException("Type argument cannot be null");
        }
        this.type = type;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, E parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name().toLowerCase());
    }

    @Override
    public E getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String v = rs.getString(columnName);
        return toEnum(v);
    }

    @Override
    public E getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String v = rs.getString(columnIndex);
        return toEnum(v);
    }

    @Override
    public E getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String v = cs.getString(columnIndex);
        return toEnum(v);
    }

    private E toEnum(String v) {
        if (v == null) return null;
        // 直接转大写再匹配，支持数据库小写/驼峰/下划线形式（如 platform_notice -> PLATFORM_NOTICE）
        String upper = v.toUpperCase();
        return Enum.valueOf(type, upper);
    }
}