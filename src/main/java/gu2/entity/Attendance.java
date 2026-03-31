package gu2.entity;

import lombok.Data;

/**
 * 出勤实体类
 */
@Data
public class Attendance {
    private Long id;
    private Long scheduleId;
    private Long memberId;
    private String attendanceStatus;
    private String remark;
}