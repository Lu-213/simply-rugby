package gu2.common;

import lombok.Getter;

@Getter
public enum RoleEnum {
    // 1. 系统管理员（最高权限）
    ADMIN("ADMIN", "系统管理员", new String[]{
            "user-role-adjust", "member-adjust", "member-payment",
            "training-plan", "training-radar", "schedule-competition"
    }),
    // 2. 会员助理（补充缺失）
    MEMBER_ASSISTANT("MEMBER_ASSISTANT", "会员助理", new String[]{"member-adjust", "member-payment"}),
    // 3. 教练（调整权限码和前端匹配）
    COACH("COACH", "教练", new String[]{"training-plan", "training-radar"}),
    // 4. 主席（调整权限码和前端匹配）
    CHAIRMAN("CHAIRMAN", "主席", new String[]{"schedule-competition"}),
    // 5. 赛程助理（补充缺失）
    FIXTURE_ASSISTANT("FIXTURE_ASSISTANT", "赛程助理", new String[]{"schedule-competition"}),
    // 6. 高级球员（原SENIOR_PLAYER，调整权限码）
    SENIOR_PLAYER("SENIOR_PLAYER", "资深球员", new String[]{}),
    // 7. 青少年球员（原JUNIOR_PLAYER，调整权限码）
    JUNIOR_PLAYER("JUNIOR_PLAYER", "初级球员", new String[]{}),
    // 8. 普通用户（非球员）
    NON_PLAYER("NON_PLAYER", "普通用户", new String[]{});

    private final String code;        // 角色编码（数据库存储）
    private final String name;        // 角色名称（前端显示）
    private final String[] permissions; // 权限码（对应前端menu-item的data-type）

    RoleEnum(String code, String name, String[] permissions) {
        this.code = code;
        this.name = name;
        this.permissions = permissions;
    }

    // 根据编码获取角色枚举（兼容空值）
    public static RoleEnum getByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return NON_PLAYER; // 默认普通用户
        }
        for (RoleEnum role : values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return NON_PLAYER;
    }
}