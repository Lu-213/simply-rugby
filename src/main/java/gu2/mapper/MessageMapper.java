package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.entity.Message;
import org.apache.ibatis.annotations.Mapper; // 导入这个
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper // 加上这一行！
public interface MessageMapper extends BaseMapper<Message> {
    @Select("SELECT * FROM message WHERE recipient_id = #{recipientId} AND status = #{status} ORDER BY send_time DESC")
    List<Message> getMessageList(Long recipientId, String status);
}