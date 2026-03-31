package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("banner") // ✅ 指定数据库表名（必须和数据库表名一致）
public class Banner {
    @TableId(type = IdType.ASSIGN_ID)
    private String id; // ✅ 保持 String 类型（雪花算法生成）
    private String title; // ✅ 改为 title，和前端字段匹配
    private String imageUrl;
    private String linkUrl; // ✅ 新增 linkUrl 字段，匹配前端跳转链接需求
    private Integer sort; // ✅ 排序字段改为 Integer 类型
    private Integer status; // ✅ 新增状态字段（1-启用，0-禁用），方便管理
}