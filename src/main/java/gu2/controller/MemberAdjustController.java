package gu2.controller;

import gu2.entity.MemberAdjust;
import gu2.service.MemberAdjustService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/adjust")
public class MemberAdjustController {
    @Autowired
    private MemberAdjustService adjustService;

    // 1. 获取所有调整申请列表（对接前端 loadMemberAdjustList 方法）
    @GetMapping("/list")
    public List<MemberAdjust> getAdjustList() {
        // 查询所有申请（实际开发可加分页/条件查询）
        return adjustService.list();
    }

    // 2. 审核通过（对接前端 approveAdjust 方法）
    @PostMapping("/approve/{id}")
    public boolean approveAdjust(@PathVariable Long id) {
        return adjustService.approveAdjust(id);
    }

    // 3. 审核驳回（对接前端 rejectAdjust 方法）
    @PostMapping("/reject/{id}")
    public boolean rejectAdjust(@PathVariable Long id) {
        return adjustService.rejectAdjust(id);
    }

    // 4. 新增调整申请（可选，供前端提交申请用）
    @PostMapping("/add")
    public boolean addAdjust(@RequestBody MemberAdjust adjust) {
        // 默认状态为待审核
        adjust.setStatus("PENDING");
        return adjustService.save(adjust);
    }
}