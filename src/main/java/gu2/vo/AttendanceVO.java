package gu2.vo;

import lombok.Data;

@Data
public class AttendanceVO {
    private Long id;
    private Long memberId;
    private String memberName;
    private String attendanceStatus;
    private String remark;
}