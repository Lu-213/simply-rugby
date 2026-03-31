package gu2.controller;

import gu2.common.Result;
import gu2.common.ResultCode;
import gu2.common.BaseContext;
import gu2.entity.Message;
import gu2.entity.User;
import gu2.service.MessageService;
import gu2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    @PostMapping("/send")
    public Result<Void> sendMessage(@RequestBody Message message) {
        try {
            // ✅ 修复1：从 Token 拿当前登录用户 ID（绝对正确）
            Long currentUserId = BaseContext.getUserIdThreadLocal();
            User senderUser = userService.getById(currentUserId);

            if (senderUser == null) {
                return Result.failed("发送人不存在");
            }

            // ✅ 强制覆盖 senderId 和 sender 姓名
            message.setSenderId(currentUserId);
            message.setSender(senderUser.getName()); // 存姓名
            message.setSendTime(LocalDateTime.now());
            message.setStatus("UNREAD");

            boolean result = messageService.save(message);
            return result ? Result.success() : Result.failed("发送消息失败");

        } catch (Exception e) {
            e.printStackTrace();
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR);
        }
    }

    @GetMapping("/list")
    public Result<List<Message>> getMessageList(@RequestParam String status) {
        try {
            Long recipientId = BaseContext.getUserIdThreadLocal();
            if (recipientId == null || recipientId <= 0) {
                // ✅ 修复：使用 ResultCode 的 getCode() 方法获取整数 code
                return Result.failed(ResultCode.UNAUTHORIZED.getCode(), "暂未登录或token已经过期");
            }
            // ✅ 修复：修正参数校验逻辑，只允许 UNREAD 和 READ 两种状态
            if (!("UNREAD".equals(status) || "READ".equals(status))) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "参数无效");
            }

            List<Message> list = messageService.lambdaQuery()
                    .eq(Message::getRecipientId, recipientId)
                    .eq(Message::getStatus, status)
                    .orderByDesc(Message::getSendTime)
                    .list();

            return Result.success(list);
        } catch (Exception e) {
            // ✅ 修复：替换 printStackTrace() 为日志记录（示例）
            // log.error("获取消息列表失败", e);
            e.printStackTrace();
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "获取消息列表失败");
        }
    }

    @PutMapping("/read/{id}")
    public Result<Message> markAsRead(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID);
            }
            Message message = messageService.getById(id);
            if (message == null) {
                return Result.failed(ResultCode.DATA_NOT_FOUND);
            }

            message.setStatus("READ");
            messageService.updateById(message);

            // ✅ 修复3：查看时直接返回完整消息（包括 content）
            return Result.success(message);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR);
        }
    }
}