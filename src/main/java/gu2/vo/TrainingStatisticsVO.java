package gu2.vo;

import gu2.dto.TrainingMemberDTO;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class TrainingStatisticsVO {
    private Integer totalCount;
    private Integer monthCount;
    private Double avgHours;
    private Integer unfinishedCount;
    // 关键：指定为 dto 包下的 TrainingMemberDTO
    private Map<Long, TrainingMemberDTO> memberData;
    private List<TrainingMemberDTO> memberList;
}