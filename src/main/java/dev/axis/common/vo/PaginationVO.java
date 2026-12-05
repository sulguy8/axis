package dev.axis.common.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginationVO {
	private boolean pageFlag = true;
	private int pageNum = 1;
	private int pageSize = 20;
}
