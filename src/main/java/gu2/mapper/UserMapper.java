package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * Mapper层，继承BaseMapper，适配MyBatis-Plus
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 修改用户角色（自定义SQL）
     * @param userId 用户ID
     * @param newRole 新角色
     * @return 受影响行数
     */
    @Update("UPDATE user SET role = #{newRole} WHERE id = #{userId}")
    int updateUserRole(@Param("userId") Long userId, @Param("newRole") String newRole);
}