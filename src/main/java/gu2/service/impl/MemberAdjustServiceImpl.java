package gu2.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.MemberAdjust;
import gu2.mapper.MemberAdjustMapper;
import gu2.service.MemberAdjustService;
import org.springframework.stereotype.Service;

// 核心业务实现类，绑定Mapper和Entity
@Service
public class MemberAdjustServiceImpl extends ServiceImpl<MemberAdjustMapper, MemberAdjust> implements MemberAdjustService {

    // 实现审核通过方法：修改状态为APPROVED
    @Override
    public boolean approveAdjust(Long id) {
        // 1. 根据ID查询申请记录
        MemberAdjust adjust = this.getById(id);
        if (adjust == null) {
            return false; // 记录不存在，返回失败
        }
        // 2. 修改状态为已通过
        adjust.setStatus("APPROVED");
        // 3. 更新到数据库
        return this.updateById(adjust);
    }

    // 实现审核驳回方法：修改状态为REJECTED
    @Override
    public boolean rejectAdjust(Long id) {
        MemberAdjust adjust = this.getById(id);
        if (adjust == null) {
            return false;
        }
        adjust.setStatus("REJECTED");
        return this.updateById(adjust);
    }
}