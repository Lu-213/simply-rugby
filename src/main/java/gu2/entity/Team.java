package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField; // 必须导这个包
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class Team {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String teamName;
    private String captain;
    private Long coachId;
    private Integer memberCount;
    private Date createTime;
    private String status;
    private String coachName;

    // ===================== 【核心修复】加上这行 =====================
    @TableField(exist = false)
    private List<Long> memberIds;

    @TableField(exist = false)
    private List<Map<String, Object>> members;

    @TableField(exist = false)
    private List<String> memberNames;
    // ==============================================================

    public Team() {
        this.createTime = new Date();
        this.memberCount = 0;
        this.status = "ACTIVE";
    }

    @JsonProperty(value = "name")
    public void setName(String name) {
        this.teamName = name;
    }
}