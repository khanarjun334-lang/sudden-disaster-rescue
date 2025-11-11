package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.service.MessageRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message-records")
@Validated
@Tag(name = "消息记录", description = "消息发送记录的增删改查")
public class MessageRecordController {
    private final MessageRecordService service;
    public MessageRecordController(MessageRecordService service) { this.service = service; }

    @GetMapping("/getAll")
    @Operation(summary = "获取全部消息记录")
    public Result<List<MessageRecord>> list() { return Result.ok(service.list()); }
    @GetMapping("/getById/{id}")
    @Operation(summary = "按ID获取消息记录")
    public Result<MessageRecord> get(@PathVariable @NotNull @Positive Long id) {
        return service.get(id).map(Result::ok).orElse(Result.fail(404, "消息记录不存在"));
    }
    @PostMapping("/create")
    @Operation(summary = "创建消息记录")
    public Result<MessageRecord> create(@RequestBody @Valid MessageRecord entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return Result.ok(service.create(entity));
    }
    @PutMapping("/update/{id}")
    @Operation(summary = "更新消息记录")
    public Result<MessageRecord> update(@PathVariable @NotNull @Positive Long id, @RequestBody @Valid MessageRecord entity) {
        if (entity == null) return Result.fail(400, "请求体不能为空");
        return service.update(id, entity).map(Result::ok).orElse(Result.fail(404, "消息记录不存在"));
    }
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除消息记录")
    public Result<Void> delete(@PathVariable @NotNull @Positive Long id) {
        return service.delete(id) ? Result.ok() : Result.fail(404, "消息记录不存在");
    }
}