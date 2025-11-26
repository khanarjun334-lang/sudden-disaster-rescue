package com.niit.qgj.mapper;

import com.niit.qgj.entity.TaskAssignment;
import com.niit.qgj.entity.Task;
import com.niit.qgj.dto.MyTaskItemDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TaskAssignmentMapper {
    List<TaskAssignment> selectAll();
    TaskAssignment selectById(@Param("id") Long id);
    int insert(TaskAssignment entity);
    int update(TaskAssignment entity);
    int deleteById(@Param("id") Long id);
    List<TaskAssignment> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();

    List<Task> selectTasksForUser(@Param("userId") Long userId,
                                  @Param("status") String status,
                                  @Param("eventId") Long eventId,
                                  @Param("includeCancelled") Boolean includeCancelled);

    List<MyTaskItemDTO> selectMyTaskItems(@Param("userId") Long userId,
                                          @Param("status") String status,
                                          @Param("eventId") Long eventId,
                                          @Param("includeCancelled") Boolean includeCancelled);
}
