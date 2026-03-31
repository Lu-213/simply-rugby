package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.Member;
import java.util.List;
import java.util.Map;

public interface MemberService extends IService<Member> {
    // 新增：根据球员ID列表查询名称列表
    List<String> listNamesByIds(List<Long> memberIds);

    // 新增：根据球员ID列表查询「ID-名称」映射（方便前端显示）
    Map<Long, String> getIdNameMap(List<Long> memberIds);

    // 新增：获取可用球员（排除已被其他训练计划占用的）
    List<Member> listAvailableMembers(List<Long> occupiedMemberIds);

    List<Member> listByNameLike(String name);

    // ========== 新增核心方法：根据user_id查询队员 ==========
    Member getMemberByUserId(Long userId); // 加这一行

    boolean updateMemberEmail(Long memberId, String email);

    // 添加这个方法
    List<Member> selectNormalMembers(List<Long> occupiedMemberIds);
}