package dev.axis.generate.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import dev.axis.generate.vo.GenerateReqVO;
import dev.axis.generate.vo.GenerateVO;

@Mapper
public interface GenerateMapper {
	List<GenerateVO> selectTableColumns(GenerateReqVO generateReq);
}
