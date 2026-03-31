package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.entity.MemberAdjust;
import org.apache.ibatis.annotations.Mapper;

// 继承MyBatis-Plus的BaseMapper，自动拥有CRUD方法
@Mapper
public interface MemberAdjustMapper extends BaseMapper<MemberAdjust> {
    // 无需写任何代码，BaseMapper已包含：selectList、insert、updateById、deleteById等方法
}