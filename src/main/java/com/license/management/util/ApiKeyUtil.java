package com.license.management.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class ApiKeyUtil {

	@Value("${api.key.prefix:sk-sdk-}")
	private String prefix;

	@Value("${api.key.length:32}")
	private int keyLength;

	private static final SecureRandom random = new SecureRandom();

	public String generateApiKey() {
		byte[] bytes = new byte[keyLength];
		random.nextBytes(bytes);
		String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		return prefix + encoded;
	}
}

