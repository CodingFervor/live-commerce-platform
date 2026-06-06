package com.live.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.live.user.entity.UserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserDO> {
}
