package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 队员信息调整申请表实体类
 * 对应数据库表：member_adjust
 */
@Data // Lombok注解，自动生成get/set/toString等方法，不用手动写
@TableName("member_adjust") // 绑定数据库表名，必须和你创建的表名一致
public class MemberAdjust {
    /**
     * 申请ID（主键，自增）
     */
    @TableId(type = IdType.AUTO) // 指定主键类型为自增
    private Long id;

    /**
     * 申请人姓名
     */
    private String userName;

    /**
     * 调整项（如：联系方式、紧急联系人、年龄等）
     */
    private String adjustField;

    /**
     * 原信息（调整前的内容）
     */
    private String oldValue;

    /**
     * 新信息（申请调整后的内容）
     */
    private String newValue;

    /**
     * 申请状态：
     * PENDING - 待审核
     * APPROVED - 已通过
     * REJECTED - 已驳回
     */
    private String status;
}