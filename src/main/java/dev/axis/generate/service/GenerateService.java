package dev.axis.generate.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.velocity.VelocityContext;
import org.springframework.stereotype.Service;

import dev.axis.common.exception.BizException;
import dev.axis.generate.config.GenerateProperties;
import dev.axis.generate.mapper.GenerateMapper;
import dev.axis.generate.vo.GenerateReqVO;
import dev.axis.generate.vo.GenerateResVO;
import dev.axis.generate.vo.GenerateVO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GenerateService {

	public static final List<String> ALL_TARGETS = List.of("controller", "service", "vo", "mapper", "mapper-xml", "html");

	private static final Pattern ALIAS_PATTERN = Pattern.compile("^[a-z]{3}$");
	private static final List<String> RO_COLUMNS = List.of("creusr", "credat", "cretim", "lmousr", "lmodat", "lmotim");

	private final GenerateMapper generateMapper;
	private final VelocityService velocityService;
	private final GenerateProperties props;

	public List<GenerateVO> selectTableColumns(GenerateReqVO req) {
		List<GenerateVO> columns = generateMapper.selectTableColumns(req);
		columns.forEach(this::enrich);
		return columns;
	}

	public GenerateResVO generate(GenerateReqVO req, List<String> targets) {
		validateAlias(req);
		prepareNames(req);

		List<GenerateVO> columns = selectTableColumns(req);
		if (columns.isEmpty()) {
			throw new BizException("테이블을 찾을 수 없습니다: " + req.getTableName());
		}
		validatePrimaryKey(req, columns);

		boolean hasDate = columns.stream().anyMatch(c -> "LocalDateTime".equals(c.getJavaType()));
		String pkType = columns.stream()
				.filter(c -> "pk".equals(c.getType()))
				.map(GenerateVO::getJavaType)
				.findFirst()
				.orElse("Integer");

		VelocityContext context = new VelocityContext();
		context.put("req", req);
		context.put("genList", columns);
		context.put("hasDate", hasDate);
		context.put("hasHidden", columns.stream().anyMatch(GenerateVO::isHidden));
		context.put("pkType", pkType);

		GenerateResVO res = new GenerateResVO();
		Path domainDir = Path.of("src", "main", "java").resolve(packageToPath(req.getDomainPackage()));
		if (Files.exists(domainDir)) {
			res.getNotices().add("이미 존재하는 도메인 패키지입니다. 파일을 덮어씁니다: " + domainDir);
		}

		for (String target : targets) {
			if (!ALL_TARGETS.contains(target)) {
				throw new BizException("지원하지 않는 생성 대상입니다: " + target);
			}
			String code = velocityService.render(target + ".vm", context);
			Path path = outputPath(req, target);
			writeFile(path, code);
			res.getCodes().put(target, code);
			res.getWrittenPaths().add(path.toString().replace('\\', '/'));
		}
		return res;
	}

	/** alias 형식 검증: 소문자 3글자 */
	private void validateAlias(GenerateReqVO req) {
		if (req.getAlias() == null || !ALIAS_PATTERN.matcher(req.getAlias()).matches()) {
			throw new BizException("alias는 소문자 3글자여야 합니다. (예: USER_INFO → usi)");
		}
	}

	/** PK 컬럼명이 {ALIAS}_NUM 규약과 일치하는지 교차 검증 */
	private void validatePrimaryKey(GenerateReqVO req, List<GenerateVO> columns) {
		String expected = req.getAliasUpper() + "_NUM";
		String pk = columns.stream()
				.filter(c -> "PRI".equals(c.getColumnKey()))
				.map(GenerateVO::getColumnName)
				.findFirst()
				.orElseThrow(() -> new BizException("PK 컬럼이 없습니다. 규약상 PK는 " + expected + " 이어야 합니다."));
		if (!expected.equalsIgnoreCase(pk)) {
			throw new BizException("PK 컬럼(" + pk + ")이 alias 규약(" + expected + ")과 다릅니다. alias 또는 테이블 PK를 확인하세요.");
		}
	}

	private void prepareNames(GenerateReqVO req) {
		req.setBasePackage(props.getBasePackage());
		req.setDomainPackage(props.getBasePackage() + ".domain." + req.getAlias());
		req.setPascal(toPascal(req.getTableName()));
		req.setAliasUpper(req.getAlias().toUpperCase());
		req.setAliasPascal(Character.toUpperCase(req.getAlias().charAt(0)) + req.getAlias().substring(1));
	}

	/** 컬럼 메타데이터에 varName / javaType / type(화면 힌트) / hidden을 채운다 */
	private void enrich(GenerateVO gen) {
		gen.setVarName(toCamel(gen.getColumnName()));
		gen.setJavaType(resolveJavaType(gen.getDataType()));
		gen.setType(resolveType(gen));
		String comment = gen.getColumnComment();
		if (comment != null && comment.contains("[hidden]")) {
			gen.setHidden(true);
			gen.setColumnComment(comment.replace("[hidden]", "").trim());
		}
	}

	private String resolveJavaType(String dataType) {
		GenerateProperties.Convert c = props.getConvert();
		if (c.getIntType().contains(dataType)) return "Integer";
		if (c.getLongType().contains(dataType)) return "Long";
		if (c.getDoubleType().contains(dataType)) return "Double";
		if (c.getDateType().contains(dataType)) return "LocalDateTime";
		if (c.getStringType().contains(dataType) || c.getTextType().contains(dataType)) return "String";
		throw new BizException("매핑되지 않은 DB 타입입니다: " + dataType + " — application.yml의 generate.convert에 추가하세요.");
	}

	private String resolveType(GenerateVO gen) {
		if (RO_COLUMNS.contains(gen.getColumnName().toLowerCase())) return "ro";
		if ("PRI".equals(gen.getColumnKey())) return "pk";
		GenerateProperties.Convert c = props.getConvert();
		String dataType = gen.getDataType();
		if (c.getIntType().contains(dataType) || c.getLongType().contains(dataType)) return "num";
		if (c.getDoubleType().contains(dataType)) return "dbl";
		if (c.getDateType().contains(dataType)) return "dt";
		if (c.getTextType().contains(dataType)) return "tx";
		return "ed";
	}

	private Path outputPath(GenerateReqVO req, String target) {
		Path javaRoot = Path.of("src", "main", "java").resolve(packageToPath(req.getDomainPackage()));
		return switch (target) {
			case "controller" -> javaRoot.resolve("controller").resolve(req.getPascal() + "Controller.java");
			case "service" -> javaRoot.resolve("service").resolve(req.getPascal() + "Service.java");
			case "vo" -> javaRoot.resolve("vo").resolve(req.getPascal() + "VO.java");
			case "mapper" -> javaRoot.resolve("mapper").resolve(req.getPascal() + "Mapper.java");
			case "mapper-xml" -> Path.of("src", "main", "resources", "mappers", "domain", req.getPascal() + "Mapper.xml");
			case "html" -> Path.of("src", "main", "resources", "templates", "domain", req.getAlias(), req.getAlias() + ".html");
			default -> throw new BizException("지원하지 않는 생성 대상입니다: " + target);
		};
	}

	private void writeFile(Path path, String content) {
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, content, StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new BizException("파일 생성에 실패했습니다: " + path, e);
		}
	}

	private String packageToPath(String packageName) {
		return packageName.replace('.', '/');
	}

	/** USER_INFO → UserInfo */
	private String toPascal(String snake) {
		StringBuilder sb = new StringBuilder();
		for (String part : snake.toLowerCase().split("_")) {
			if (part.isEmpty()) continue;
			sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
		}
		return sb.toString();
	}

	/** USI_ID → usiId */
	private String toCamel(String snake) {
		String pascal = toPascal(snake);
		return Character.toLowerCase(pascal.charAt(0)) + pascal.substring(1);
	}
}
