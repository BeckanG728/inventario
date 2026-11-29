package com.taller.seguridad.autenticacion.security;

import com.taller.seguridad.api.ActorAutenticado;
import com.taller.seguridad.ratelimit.filter.RateLimitPaths;
import com.taller.seguridad.usuario.service.UsuarioDetailsService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String RUTA_LOGIN = "/api/auth/login";
    private static final String RUTA_CAMBIO_PASSWORD = "/api/auth/cambiar-password";

    private final JwtUtil jwtUtil;
    private final UsuarioDetailsService usuarioDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        try {
            Claims claims = jwtUtil.parse(token);
            Long userId = jwtUtil.extractUserId(claims);

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                DetallesUsuario detalles = usuarioDetailsService.loadUserByUserID(userId);

                if (!detalles.isEnabled()) {
                    log.warn("Usuario inactivo — URI: {}", request.getRequestURI());
                    reject(request, TokenAuthenticationEntryPoint.ACCOUNT_DISABLED);
                } else if (detalles.cambioPasswordPendiente()
                        && !RUTA_LOGIN.equals(RateLimitPaths.normalizar(request.getRequestURI()))
                        && !RUTA_CAMBIO_PASSWORD.equals(RateLimitPaths.normalizar(request.getRequestURI()))) {
                    log.warn("Cambio de contraseña pendiente — URI: {}", request.getRequestURI());
                    reject(request, TokenAuthenticationEntryPoint.CAMBIO_PASSWORD_PENDIENTE);
                } else if (versionSesion(claims) != detalles.versionSesion()) {
                    reject(request, TokenAuthenticationEntryPoint.TOKEN_INVALID);
                } else {
                    ActorAutenticado actor = new ActorAutenticado(
                            detalles.id(), detalles.username(), detalles.getAuthorities());
                    UsernamePasswordAuthenticationToken auth =
                            UsernamePasswordAuthenticationToken.authenticated(
                                    actor,
                                    null,
                                    detalles.getAuthorities()
                            );
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        } catch (ExpiredJwtException e) {
            reject(request, TokenAuthenticationEntryPoint.TOKEN_EXPIRED);
        } catch (UsernameNotFoundException e) {
            log.warn("Usuario no encontrado — URI: {}", request.getRequestURI());
            reject(request, TokenAuthenticationEntryPoint.TOKEN_INVALID);
        } catch (JwtException | IllegalArgumentException e) {
            reject(request, TokenAuthenticationEntryPoint.TOKEN_INVALID);
        }

        filterChain.doFilter(request, response);
    }

    private long versionSesion(Claims claims) {
        Long version = claims.get("sv", Long.class);
        return version == null ? 0L : version;
    }

    private void reject(HttpServletRequest request, String error) {
        request.setAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE, error);
        SecurityContextHolder.clearContext();
    }
}
