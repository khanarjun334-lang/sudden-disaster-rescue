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
        UserStatus.class,
        com.niit.qgj.entity.enums.VolunteerApplicationStatus.class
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
        String raw = v.trim();
        String upper = raw.toUpperCase();
        try {
            return Enum.valueOf(type, upper);
        } catch (IllegalArgumentException ignored) {
            // 1) 尝试按枚举名不区分大小写匹配
            for (E c : type.getEnumConstants()) {
                if (c.name().equalsIgnoreCase(raw)) return c;
            }
            // 2) 尝试按中文 label 匹配（枚举若声明了 getLabel）
            try {
                java.lang.reflect.Method m = type.getMethod("getLabel");
                for (E c : type.getEnumConstants()) {
                    Object label = m.invoke(c);
                    if (label != null && raw.equalsIgnoreCase(String.valueOf(label))) {
                        return c;
                    }
                }
            } catch (ReflectiveOperationException ignore) {}

            // 3) 兼容常见中文/别名映射
            if (type == UserType.class) {
                String r = raw.replace(" ", "");
                String e = r.toLowerCase();
                if (e.equals("admin")) return (E) UserType.管理员;
                if (e.equals("volunteer")) return (E) UserType.志愿者;
                if (e.equals("team_member")) return (E) UserType.队伍成员;
                if (e.equals("user")) return (E) UserType.用户;
                if (r.contains("管理员") || r.contains("指挥员")) return (E) UserType.管理员;
                if (r.contains("志愿者")) return (E) UserType.志愿者;
                if (r.contains("队伍成员") || r.contains("团队成员")) return (E) UserType.队伍成员;
                if (r.contains("用户")) return (E) UserType.用户;
            }
            if (type == UserStatus.class) {
                String r = raw.replace(" ", "");
                String e = r.toLowerCase();
                if (e.equals("active")) return (E) UserStatus.正常可用;
                if (e.equals("disabled")) return (E) UserStatus.已禁用;
                if (e.equals("pending")) return (E) UserStatus.待审核待激活;
                if (r.contains("正常") || r.contains("可用")) return (E) UserStatus.正常可用;
                if (r.contains("禁用") || r.contains("停用") || r.contains("冻结")) return (E) UserStatus.已禁用;
                if (r.contains("待审") || r.contains("待激活") || r.contains("未激活")) return (E) UserStatus.待审核待激活;
            }
            if (type == Channel.class) {
                String e = raw.toLowerCase();
                if (e.equals("platform_notice")) return (E) Channel.站内通知;
                if (e.equals("announcement")) return (E) Channel.平台公告;
                if (e.equals("sms")) return (E) Channel.短信;
                if (e.equals("email")) return (E) Channel.电子邮件;
            }
            if (type == TaskType.class) {
                String e = raw.toLowerCase();
                if (e.equals("evacuation")) return (E) TaskType.疏散转移;
                if (e.equals("firefight")) return (E) TaskType.消防灭火;
                if (e.equals("medical")) return (E) TaskType.医疗救护;
                if (e.equals("traffic")) return (E) TaskType.交通疏导;
                if (e.equals("command")) return (E) TaskType.指挥协调;
            }
            if (type == TaskStatus.class) {
                String e = raw.toLowerCase();
                if (e.equals("created")) return (E) TaskStatus.已创建待分派;
                if (e.equals("assigned")) return (E) TaskStatus.已指派执行人;
                if (e.equals("in_progress")) return (E) TaskStatus.执行中;
                if (e.equals("completed")) return (E) TaskStatus.已完成;
                if (e.equals("cancelled")) return (E) TaskStatus.已取消;
            }
            if (type == AssignmentType.class) {
                String e = raw.toLowerCase();
                if (e.equals("volunteer")) return (E) AssignmentType.志愿者;
                if (e.equals("team")) return (E) AssignmentType.救援队伍;
                if (e.equals("user")) return (E) AssignmentType.系统用户;
            }
            if (type == AssignmentStatus.class) {
                String e = raw.toLowerCase();
                if (e.equals("assigned")) return (E) AssignmentStatus.已指派;
                if (e.equals("accepted")) return (E) AssignmentStatus.已接受;
                if (e.equals("rejected")) return (E) AssignmentStatus.已拒绝;
                if (e.equals("in_progress")) return (E) AssignmentStatus.执行中;
                if (e.equals("completed")) return (E) AssignmentStatus.已完成;
                if (e.equals("cancelled")) return (E) AssignmentStatus.已取消;
            }
            if (type == MessageStatus.class) {
                String e = raw.toLowerCase();
                if (e.equals("pending")) return (E) MessageStatus.待发送;
                if (e.equals("sent")) return (E) MessageStatus.已发送;
                if (e.equals("delivered")) return (E) MessageStatus.已送达;
                if (e.equals("failed")) return (E) MessageStatus.发送失败;
            }
            if (type == ReportStatus.class) {
                String e = raw.toLowerCase();
                if (e.equals("pending")) return (E) ReportStatus.待审核待验证;
                if (e.equals("verified")) return (E) ReportStatus.已验证为有效;
                if (e.equals("assigned")) return (E) ReportStatus.已分派处理;
                if (e.equals("resolved")) return (E) ReportStatus.已处置完成;
                if (e.equals("rejected")) return (E) ReportStatus.已驳回无效上报;
            }
            if (type == EventStatus.class) {
                String e = raw.toLowerCase();
                if (e.equals("open")) return (E) EventStatus.已创建待处置;
                if (e.equals("in_progress")) return (E) EventStatus.处置进行中;
                if (e.equals("resolved")) return (E) EventStatus.已处置完成待关闭;
                if (e.equals("closed")) return (E) EventStatus.已关闭并归档;
            }

            if (type == com.niit.qgj.entity.enums.VolunteerApplicationStatus.class) {
                String e = raw.toLowerCase();
                if (e.equals("pending")) return (E) com.niit.qgj.entity.enums.VolunteerApplicationStatus.待审核;
                if (e.equals("approved")) return (E) com.niit.qgj.entity.enums.VolunteerApplicationStatus.已通过;
                if (e.equals("rejected")) return (E) com.niit.qgj.entity.enums.VolunteerApplicationStatus.已拒绝;
                String r = raw.replace(" ", "");
                if (r.contains("待审")) return (E) com.niit.qgj.entity.enums.VolunteerApplicationStatus.待审核;
                if (r.contains("通过")) return (E) com.niit.qgj.entity.enums.VolunteerApplicationStatus.已通过;
                if (r.contains("拒绝") || r.contains("驳回")) return (E) com.niit.qgj.entity.enums.VolunteerApplicationStatus.已拒绝;
            }

            // 最后兜底：无法识别则返回 null（由业务层处理）
            return null;
        }
    }
}
