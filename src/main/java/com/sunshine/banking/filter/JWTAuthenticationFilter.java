package com.sunshine.banking.filter;

import com.sunshine.banking.services.CustomerService;
import com.sunshine.banking.utils.JWTTokenUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTAuthenticationFilter{

}
//public class JWTAuthenticationFilter extends OncePerRequestFilter {
//    private static final Logger log = LoggerFactory.getLogger(JWTAuthenticationFilter.class);
//
//    private final JWTTokenUtils jwtTokenUtils;
//    private final UserDetailsService customerService;
//
//    public JWTAuthenticationFilter(JWTTokenUtils jwtTokenUtils, UserDetailsService customerService) {
//        this.jwtTokenUtils = jwtTokenUtils;
//        this.customerService = customerService;
//    }
//
//    @Autowired
//    private String parseJwt(HttpServletRequest request) {
//        String headerAuth = request.getHeader("Authorization");
//        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
//            return headerAuth.substring(7);
//        }
//        return null;
//    }
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//            HttpServletResponse response, FilterChain filterChain)
//            throws ServletException, IOException {
//        try {
//            String jwt = parseJwt(request);
//            if (jwt != null && jwtTokenUtils.validateJwtToken(jwt)) {
//                String username = jwtTokenUtils.getUserNameFromJwtToken(jwt);
//
//                UserDetails userDetails = customerService.loadUserByUsername(username);
//                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
//                        userDetails, null, userDetails.getAuthorities());
//                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//
//                SecurityContextHolder.getContext().setAuthentication(authentication);
//            }
//        } catch (Exception e) {
//            log.error("Cannot set user authentication: {}", e.getMessage());
//        }
//        filterChain.doFilter(request, response);
//    }
//}
