package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
    List<Member> selectNormalMembers(@Param("occupiedIds") List<Long> occupiedIds);

}