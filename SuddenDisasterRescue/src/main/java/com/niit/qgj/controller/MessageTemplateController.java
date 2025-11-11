package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.MessageTemplate;
import com.niit.qgj.service.MessageTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message-templates")
@Validated
@Tag(name = "消息模板", description = "消息模板的增删改查")
public class MessageTemplateController {
    private final MessageTemplateService service;
    public MessageTemplateController(MessageTemplateService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部消息模板")
    public Result<List<MessageTemplate>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取消息模板")
    public Result<MessageTemplate> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "消息模板不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建消息模板")
    public Result<MessageTemplate> create(@RequestBody @Valid MessageTemplate entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新消息模板")
    public Result<MessageTemplate> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid MessageTemplate entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "消息模板不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除消息模板")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "消息模板不存在");
    }
}