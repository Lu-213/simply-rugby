package gu2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import gu2.common.Result;
import gu2.entity.Member;
import gu2.service.MemberService;
import gu2.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @Autowired
    @Lazy
    private UserService userService;

    @Value("${file.upload.path}")
    private String uploadRootPath;

    @Value("${file.access.prefix}")
    private String avatarAccessPrefix;

    @GetMapping("/list")
    public Result<List<Member>> getAllMembers() {
        List<Member> memberList = memberService.list();

        memberList.forEach(member -> {
            if (member.getUserId() != null) {
                String role = userService.getRoleById(member.getUserId());
                member.setRole(role);
            }
            if (member.getAvatar() != null && !member.getAvatar().trim().isEmpty()) {
                member.setAvatar("http://localhost:8001" + avatarAccessPrefix + member.getAvatar());
            } else {
                member.setAvatar("http://localhost:8001" + avatarAccessPrefix + "default-avatar.jpg");
            }
        });

        List<String> validRoles = List.of("SENIOR_PLAYER", "JUNIOR_PLAYER");
        List<Member> filteredMembers = memberList.stream()
                .filter(member -> {
                    String role = member.getRole();
                    return role != null && validRoles.contains(role);
                })
                .collect(Collectors.toList());

        return Result.success(filteredMembers);
    }

    @GetMapping({"/{id}", "/get/{id}"})
    public Result<Member> getMemberById(@PathVariable Long id) {
        Member member = memberService.getById(id);
        if (member != null) {
            if (member.getAvatar() != null && !member.getAvatar().trim().isEmpty()) {
                member.setAvatar("http://localhost:8001" + avatarAccessPrefix + member.getAvatar());
            } else {
                member.setAvatar("http://localhost:8001" + avatarAccessPrefix + "default-avatar.jpg");
            }
            return Result.success(member);
        } else {
            return Result.failed("队员不存在，ID：" + id);
        }
    }

    @PostMapping("/add")
    public Result<?> addMember(@RequestBody Member member) {
        if (member.getUserId() == null) {
            return Result.failed("新增失败：关联的用户ID不能为空");
        }
        if (member.getEmail() != null && !member.getEmail().trim().isEmpty()) {
            member.setEmail(member.getEmail().trim());
        }
        boolean success = memberService.save(member);
        return success ? Result.success("新增队员成功") : Result.failed("新增队员失败");
    }

    @PutMapping("/update/{id}")
    public Result<?> updateMember(
            @PathVariable Long id,
            @RequestBody Member member
    ) {
        Member existingMember = memberService.getById(id);
        if (existingMember == null) {
            return Result.failed("队员不存在");
        }

        Member updateMember = new Member();
        updateMember.setId(id);
        boolean hasValidField = false;

        if (member.getEmail() != null && !member.getEmail().isBlank()) {
            String newEmail = member.getEmail().trim();
            memberService.updateMemberEmail(id, newEmail);
            updateMember.setEmail(newEmail);
            hasValidField = true;
        }

        if (member.getName() != null && !member.getName().isBlank()) {
            updateMember.setName(member.getName().trim());
            hasValidField = true;
        }
        if (member.getGender() != null && !member.getGender().isBlank()) {
            updateMember.setGender(member.getGender().trim());
            hasValidField = true;
        }
        if (member.getAge() != null && member.getAge() > 0) {
            updateMember.setAge(member.getAge());
            hasValidField = true;
        }
        if (member.getPhone() != null && !member.getPhone().isBlank()) {
            updateMember.setPhone(member.getPhone().trim());
            hasValidField = true;
        }
        if (member.getJoinTime() != null) {
            updateMember.setJoinTime(member.getJoinTime());
            hasValidField = true;
        }
        if (member.getPaymentAmount() != null) {
            updateMember.setPaymentAmount(member.getPaymentAmount());
            hasValidField = true;
        }
        if (member.getPaidAmount() != null) {
            updateMember.setPaidAmount(member.getPaidAmount());
            hasValidField = true;
        }
        if (member.getPaymentStatus() != null && !member.getPaymentStatus().isBlank()) {
            updateMember.setPaymentStatus(member.getPaymentStatus().trim());
            hasValidField = true;
        }

        if (hasValidField) {
            memberService.updateById(updateMember);
        }

        return Result.success("更新成功");
    }

    @PutMapping("/update/email/{memberId}")
    public Result<?> updateMemberEmail(
            @PathVariable Long memberId,
            @RequestParam String email
    ) {
        try {
            boolean success = memberService.updateMemberEmail(memberId, email);
            return success ? Result.success("邮箱同步更新成功") : Result.failed("邮箱同步更新失败");
        } catch (Exception e) {
            log.error("更新队员邮箱失败", e);
            return Result.failed("更新失败：" + e.getMessage());
        }
    }

    @PostMapping("/upload/avatar/{memberId}")
    public Result<Map<String, String>> uploadAvatar(
            @PathVariable Long memberId,
            @RequestParam("file") MultipartFile file
    ) {
        if (file.isEmpty()) {
            return Result.failed("上传失败：文件为空，请选择图片");
        }

        try {
            String avatarPath = Paths.get(uploadRootPath, "avatar").toString();
            File avatarDir = new File(avatarPath);
            if (!avatarDir.exists()) {
                avatarDir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                return Result.failed("上传失败：文件格式错误");
            }
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFileName = UUID.randomUUID() + suffix;

            File destFile = new File(avatarDir, newFileName);
            file.transferTo(destFile);

            Member member = new Member();
            member.setId(memberId);
            member.setAvatar(newFileName);
            memberService.updateById(member);

            Map<String, String> map = new HashMap<>();
            map.put("avatarUrl", "http://localhost:8001" + avatarAccessPrefix + newFileName);
            return Result.success(map, "头像上传成功");

        } catch (IOException e) {
            e.printStackTrace();
            return Result.failed("头像上传失败：" + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    Result<Member> getMemberByUserId(@PathVariable Long userId) {
        Member member = memberService.getMemberByUserId(userId);
        if (member == null) {
            return Result.failed("未找到该用户关联的队员信息");
        }
        if (member.getAvatar() != null && !member.getAvatar().isBlank()) {
            member.setAvatar("http://localhost:8001" + avatarAccessPrefix + member.getAvatar());
        } else {
            member.setAvatar("http://localhost:8001" + avatarAccessPrefix + "default-avatar.jpg");
        }
        return Result.success(member);
    }

    @PostMapping("/getNamesByIds")
    public Result<List<Map<String, Object>>> getNamesByIds(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failed("ID列表不能为空");
        }
        List<Member> members = memberService.listByIds(ids);
        List<Map<String, Object>> list = members.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("name", m.getName());
            return map;
        }).collect(Collectors.toList());
        return Result.success(list);
    }

    @GetMapping("/search")
    public Result<List<Member>> searchMemberByName(@RequestParam String name) {
        if (name == null || name.isBlank()) {
            return Result.failed("搜索姓名不能为空");
        }
        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        wrapper.like("name", name.trim());
        List<Member> list = memberService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/payment/status")
    public Result<?> paymentStatus() {
        return Result.success("查询成功");
    }

    // ===================== 新增：会员缴费接口 =====================
    @PostMapping("/payFee")
    public Result<?> payMemberFee(@RequestBody Map<String, Object> params) {
        Long memberId = Long.parseLong(params.get("memberId").toString());
        Member member = memberService.getById(memberId);
        if (member == null) return Result.failed("队员不存在");

        LocalDateTime now = LocalDateTime.now();
        // 每次缴费延长30天
        LocalDateTime newExpire = now.plusDays(30);

        member.setPaymentStatus("PAID");
        member.setLastPayTime(now);
        member.setPayExpireTime(newExpire);
        member.setPaymentAmount(new BigDecimal("10.00"));

        memberService.updateById(member);
        return Result.success("缴费成功，有效期至：" + newExpire.toLocalDate());
    }

    // ===================== 新增：每日自动检查过期（定时任务） =====================
    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1点执行
    @GetMapping("/autoCheckExpire")
    public Result<?> autoCheckExpire() {
        List<Member> list = memberService.list();
        LocalDateTime now = LocalDateTime.now();
        int count = 0;

        for (Member m : list) {
            if ("PAID".equals(m.getPaymentStatus())
                    && m.getPayExpireTime() != null
                    && m.getPayExpireTime().isBefore(now)) {

                m.setPaymentStatus("UNPAID");
                memberService.updateById(m);
                count++;
            }
        }
        return Result.success("自动更新完成，过期会员数：" + count);
    }
}