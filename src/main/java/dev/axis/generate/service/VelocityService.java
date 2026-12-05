package dev.axis.generate.service;

import java.io.StringWriter;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VelocityService {

	@Value("${velocity.generate-path}")
	private String generatePath;
	@Value("${velocity.charset}")
	private String charset;

	private final VelocityEngine velocityEngine;

	public String render(String templateName, VelocityContext context) {
		Template template = velocityEngine.getTemplate(generatePath + templateName, charset);
		StringWriter writer = new StringWriter();
		template.merge(context, writer);
		return writer.toString();
	}
}
