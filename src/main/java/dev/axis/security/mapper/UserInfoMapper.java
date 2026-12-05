package dev.axis.security.mapper;

import org.apache.ibatis.annotations.Mapper;

import dev.axis.security.vo.UserInfoVO;

@Mapper
public interface UserInfoMapper {
	UserInfoVO selectUSIByUsiId(String usiId);
	Integer insertUSI(UserInfoVO usi);
}
