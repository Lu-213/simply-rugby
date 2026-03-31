package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息实体
 */
@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;             // 消息ID
    private Long senderId;       // 发送人ID
    private String sender;       // 发送人名称
    private Long recipientId;    // 接收人ID
    private String title;        // 消息标题
    private String content;      // 消息内容
    private String status;       // 状态（UNREAD/READ）
    private LocalDateTime sendTime; // 发送时间
}