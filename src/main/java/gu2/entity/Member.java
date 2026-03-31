package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("member") // 数据库表名
public class Member {
    @TableId(type = IdType.AUTO)
    private Long id;          // 队员ID
    private Long userId;      // 关联的用户ID
    private String name;      // 姓名
    private String gender;    // 性别（M/F）
    private Integer age;      // 年龄
    private String phone;     // 联系方式
    private String email;     // 新增：邮箱（与user表email同步）
    private LocalDate joinTime; // 入队时间
    private BigDecimal paymentAmount; // 应缴金额
    private BigDecimal paidAmount;    // 已缴金额
    private String paymentStatus;     // 支付状态（PAID/UNPAID）
    private String avatar;    // 头像路径
    // 上次缴费时间
    private LocalDateTime lastPayTime;
    // 缴费到期时间（30天后）
    private LocalDateTime payExpireTime;

    @TableField(exist = false)
    private String role;
}