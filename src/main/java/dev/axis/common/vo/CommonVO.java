package dev.axis.common.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 모든 테이블 공통 컬럼. 생성되는 모든 VO가 이 클래스를 상속한다.
 * CREUSR/CREDAT/CRETIM, LMOUSR/LMODAT/LMOTIM은 SQL에서 자동 기록되는 읽기 전용(ro) 컬럼.
 */
@Getter
@Setter
public class CommonVO {
	protected Integer creusr;
	protected String credat;
	protected String cretim;
	protected Integer lmousr;
	protected String lmodat;
	protected String lmotim;
	protected Integer active;
	protected String orders;
}
