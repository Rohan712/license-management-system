package com.license.management.filter;

import com.license.management.entity.User;
import com.license.management.repository.UserRepository;
import com.license.management.util.JwtUtil;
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
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final UserRepository userRepository;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = authHeader.substring(7);
		if (!jwtUtil.validate(token)) {
			filterChain.doFilter(request, response);
			return;
		}

		try {
			String email = jwtUtil.extractSubject(token);
			String role = jwtUtil.extractRole(token);

			Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
			if (userOpt.isPresent()) {
				User user = userOpt.get();
				UsernamePasswordAuthenticationToken authentication =
						new UsernamePasswordAuthenticationToken(
								user,
								null,
								Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
						);
				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
		} catch (Exception e) {
			log.error("Error setting authentication: ", e);
		}

		filterChain.doFilter(request, response);
	}
}

