package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {
    /**
     * 根据接收人ID和状态查询消息列表
     */
    List<Message> getMessageList(Long recipientId, String status);

    /**
     * 发送消息（新增）
     */
    boolean sendMessage(Message message);
}