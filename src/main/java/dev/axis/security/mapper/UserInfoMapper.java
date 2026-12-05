package dev.axis.security.mapper;

import org.apache.ibatis.annotations.Mapper;

import dev.axis.security.vo.UserVO;

@Mapper
public interface UserInfoMapper {
	UserVO selectUSIByUsiId(String usiId);
	Integer insertUSI(UserVO usi);
}
