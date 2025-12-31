package com.license.management.filter;

import com.license.management.entity.ApiKey;
import com.license.management.entity.Customer;
import com.license.management.repository.ApiKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

	private final ApiKeyRepository apiKeyRepository;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		// Only process SDK endpoints
		if (!request.getRequestURI().startsWith("/sdk/v1/")) {
			filterChain.doFilter(request, response);
			return;
		}

		String apiKey = request.getHeader("X-API-Key");
		if (apiKey == null || apiKey.isEmpty()) {
			filterChain.doFilter(request, response);
			return;
		}

		apiKeyRepository.findByApiKey(apiKey)
				.ifPresent(key -> {
					Customer customer = key.getCustomer();
					UsernamePasswordAuthenticationToken authentication =
							new UsernamePasswordAuthenticationToken(
									customer,
									null,
									Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
							);
					SecurityContextHolder.getContext().setAuthentication(authentication);
				});

		filterChain.doFilter(request, response);
	}
}

