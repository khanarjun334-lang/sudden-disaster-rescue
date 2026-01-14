package com.niit.qgj.service;

import com.niit.qgj.entity.TaskAssignment;

import java.util.List;
import java.util.Optional;

public interface TaskAssignmentService {
    List<TaskAssignment> list();
    Optional<TaskAssignment> get(Long id);
    TaskAssignment create(TaskAssignment entity);
    Optional<TaskAssignment> update(Long id, TaskAssignment entity);
    boolean delete(Long id);
    
    /**
     * 接受任务指派
     * @param id 指派ID
     * @return 更新后的指派记录
     */
    Optional<TaskAssignment> acceptAssignment(Long id);
    
    /**
     * 拒绝任务指派
     * @param id 指派ID
     * @return 更新后的指派记录
     */
    Optional<TaskAssignment> rejectAssignment(Long id);
    
    /**
     * 确认真实险情
     * @param id 指派ID
     * @return 更新后的指派记录
     */
    Optional<TaskAssignment> confirmRealDisaster(Long id);
    
    /**
     * 确认虚假上报
     * @param id 指派ID
     * @return 更新后的指派记录
     */
    Optional<TaskAssignment> confirmFakeReport(Long id);
    
    /**
     * 完成任务
     * @param id 指派ID
     * @return 更新后的指派记录
     */
    Optional<TaskAssignment> completeAssignment(Long id);
    
    /**
     * 获取可分配的志愿者列表（排除已拒绝的）
     * @param taskId 任务ID
     * @return 可分配的用户ID列表
     */
    List<Long> getAvailableVolunteers(Long taskId);
}