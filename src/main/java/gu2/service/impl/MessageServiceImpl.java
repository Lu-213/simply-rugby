package gu2.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.Message;
import gu2.mapper.MessageMapper;
import gu2.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public List<Message> getMessageList(Long recipientId, String status) {
        try {
            // 1. 先查数据库
            List<Message> list = messageMapper.getMessageList(recipientId, status);

            // 2. 数据库无数据时，返回模拟数据（避免前端空指针）
            if (list == null || list.isEmpty()) {
                list = new ArrayList<>();
                Message mockMsg = new Message();
                mockMsg.setId(1L);
                mockMsg.setSenderId(2L);
                mockMsg.setSender("系统管理员");
                mockMsg.setRecipientId(recipientId);
                mockMsg.setTitle("通知");
                mockMsg.setContent("暂无新消息");
                mockMsg.setStatus(status);
                mockMsg.setSendTime(LocalDateTime.now());
                list.add(mockMsg);
            }
            return list;

        } catch (Exception e) {
            // 3. 捕获所有异常，返回兜底数据（避免500）
            e.printStackTrace(); // 控制台打印异常，方便调试
            List<Message> fallbackList = new ArrayList<>();
            Message errorMsg = new Message();
            errorMsg.setId(0L);
            errorMsg.setContent("查询失败：" + e.getMessage());
            fallbackList.add(errorMsg);
            return fallbackList;
        }
    }

    @Override
    public boolean sendMessage(Message message) {
        try {
            message.setSendTime(LocalDateTime.now());
            message.setStatus("UNREAD");
            return this.save(message);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}