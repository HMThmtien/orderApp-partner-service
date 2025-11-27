package com.orderapp.partnerservice.security;

import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.repository.partnerdb.PartnerRepository;
import com.orderapp.partnerservice.repository.partnerdb.TokenBlacklistRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final PartnerRepository partnerRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {


        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        // Nếu token đã bị blacklist thì coi như chưa đăng nhập
        if (tokenBlacklistRepository.existsByToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String subject;
        try {
            subject = jwtService.extractSubject(token);
        } catch (Exception ex) {
            filterChain.doFilter(request, response);
            return;
        }

        if (subject != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            Optional<Partner> optionalPartner =
                    partnerRepository.findByIdAndDeletedAtIsNull(subject);

            if (optionalPartner.isPresent() && jwtService.isAccessToken(token)
                    && jwtService.validateAccessToken(token, optionalPartner.get())) {

                Partner partner = optionalPartner.get();

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                partner,
                                null,
                                List.of() // nếu có Role thì map vào đây
                        );
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
