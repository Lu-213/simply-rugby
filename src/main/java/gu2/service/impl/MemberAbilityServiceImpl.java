package gu2.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.MemberAbility;
import gu2.mapper.MemberAbilityMapper;
import gu2.service.MemberAbilityService;
import org.springframework.stereotype.Service;

@Service
public class MemberAbilityServiceImpl extends ServiceImpl<MemberAbilityMapper, MemberAbility>
        implements MemberAbilityService {}
