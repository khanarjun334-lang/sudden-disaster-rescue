package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;

@RestController
@Validated
@RequestMapping("/api/enums")
@Tag(name = "枚举查询", description = "仅保留按业务键获取枚举选项")
public class EnumController {

    private static final String BASE_PACKAGE = "com.niit.qgj.entity.enums.";
    private static final Map<String, String> NAME_ALIASES;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("channel", "Channel");
        m.put("messageStatus", "MessageStatus");
        m.put("audienceType", "AudienceType");
        m.put("reportStatus", "ReportStatus");
        m.put("eventStatus", "EventStatus");
        m.put("taskStatus", "TaskStatus");
        m.put("taskType", "TaskType");
        m.put("assignmentStatus", "AssignmentStatus");
        m.put("assignmentType", "AssignmentType");
        m.put("userStatus", "UserStatus");
        m.put("userType", "UserType");
        NAME_ALIASES = Collections.unmodifiableMap(m);
    }


    private Result<List<Option>> buildOptions(String name, String fieldsCsv) {
        try {
            Class<?> clazz = Class.forName(BASE_PACKAGE + name);
            if (!clazz.isEnum()) {
                return Result.fail(400, "目标类型不是枚举");
            }
            Object[] constants = clazz.getEnumConstants();

            List<Option> options = new ArrayList<>();
            Method getLabel = null;
            try {
                getLabel = clazz.getMethod("getLabel");
            } catch (NoSuchMethodException ignored) {}

            List<String> extraFields = new ArrayList<>();
            if (fieldsCsv != null && !fieldsCsv.isEmpty()) {
                extraFields = Arrays.asList(fieldsCsv.split(","));
            }

            for (Object c : constants) {
                String value = ((Enum<?>) c).name();
                String label = value;
                if (getLabel != null) {
                    label = String.valueOf(getLabel.invoke(c));
                }
                Option opt = new Option(value, label);
                if (!extraFields.isEmpty()) {
                    Map<String, Object> extra = new LinkedHashMap<>();
                    for (String f : extraFields) {
                        String getter = f.equals("name") ? null : "get" + Character.toUpperCase(f.charAt(0)) + f.substring(1);
                        try {
                            Object v;
                            if (f.equals("name")) {
                                v = value;
                            } else if (getter != null) {
                                Method m = clazz.getMethod(getter);
                                v = m.invoke(c);
                            } else {
                                v = null;
                            }
                            extra.put(f, v);
                        } catch (NoSuchMethodException e) {
                            extra.put(f, null);
                        }
                    }
                    opt.setExtra(extra);
                }
                options.add(opt);
            }
            return Result.ok(options);
        } catch (ClassNotFoundException e) {
            return Result.fail(404, "枚举不存在");
        } catch (Exception e) {
            return Result.fail(500, "服务器内部错误");
        }
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "按业务键获取枚举选项（如 key=channel）")
    public Result<List<Option>> listByKey(@PathVariable("key") String key,
                                          @RequestParam(value = "fields", required = false) String fieldsCsv) {
        String name = NAME_ALIASES.getOrDefault(key, key);
        return buildOptions(name, fieldsCsv);
    }


    public static class Option {
        private String value;
        private String label;
        private Map<String, Object> extra;

        public Option() {}

        public Option(String value, String label) {
            this.value = value;
            this.label = label;
        }

        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public Map<String, Object> getExtra() { return extra; }
        public void setExtra(Map<String, Object> extra) { this.extra = extra; }
    }
}