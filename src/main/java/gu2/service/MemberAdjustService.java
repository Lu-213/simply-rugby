package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.MemberAdjust;

// 继承MyBatis-Plus的IService，扩展更多批量操作方法
public interface MemberAdjustService extends IService<MemberAdjust> {
    // 自定义业务方法：审核通过
    boolean approveAdjust(Long id);

    // 自定义业务方法：审核驳回
    boolean rejectAdjust(Long id);
}