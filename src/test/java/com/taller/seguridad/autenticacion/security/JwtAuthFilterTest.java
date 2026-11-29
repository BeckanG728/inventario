package com.taller.seguridad.autenticacion.security;

import com.taller.seguridad.api.ActorAutenticado;
import com.taller.seguridad.usuario.service.UsuarioDetailsService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private UsuarioDetailsService usuarioDetailsService;
    @Mock
    private FilterChain filterChain;

    private JwtAuthFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthFilter(jwtUtil, usuarioDetailsService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void missingAuthorization_continuesUnauthenticated() throws Exception {
        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void validToken_setsAuthentication() throws Exception {
        request.addHeader("Authorization", "Bearer good-token");
        Claims claims = Jwts.claims().subject("1").build();
        DetallesUsuario detalles = detalles(1L, true);

        when(jwtUtil.parse("good-token")).thenReturn(claims);
        when(jwtUtil.extractUserId(claims)).thenReturn(1L);
        when(usuarioDetailsService.loadUserByUserID(1L)).thenReturn(detalles);

        filter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        ActorAutenticado principal = (ActorAutenticado) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        assertEquals(1L, principal.id());
        assertEquals("carlos", principal.username());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void oldSessionVersion_isRejected() throws Exception {
        request.addHeader("Authorization", "Bearer old-token");
        Claims claims = Jwts.claims().subject("1").add("sv", 1L).build();

        when(jwtUtil.parse("old-token")).thenReturn(claims);
        when(jwtUtil.extractUserId(claims)).thenReturn(1L);
        when(usuarioDetailsService.loadUserByUserID(1L))
                .thenReturn(new DetallesUsuario(1L, "carlos", "hashed", true, "MECANICO", 2L, false));

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(TokenAuthenticationEntryPoint.TOKEN_INVALID,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
    }

    @Test
    void disabledUser_setsAccountDisabled() throws Exception {
        request.addHeader("Authorization", "Bearer good-token");
        Claims claims = Jwts.claims().subject("1").build();
        DetallesUsuario usuario = detalles(1L, false);

        when(jwtUtil.parse("good-token")).thenReturn(claims);
        when(jwtUtil.extractUserId(claims)).thenReturn(1L);
        when(usuarioDetailsService.loadUserByUserID(1L)).thenReturn(usuario);

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(TokenAuthenticationEntryPoint.ACCOUNT_DISABLED,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
    }

    @Test
    void expiredToken_setsTokenExpired() throws Exception {
        request.addHeader("Authorization", "Bearer expired");
        when(jwtUtil.parse(anyString())).thenThrow(new ExpiredJwtException(null, null, "expired"));

        filter.doFilter(request, response, filterChain);

        assertEquals(TokenAuthenticationEntryPoint.TOKEN_EXPIRED,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void invalidToken_setsTokenInvalid() throws Exception {
        request.addHeader("Authorization", "Bearer bad");
        when(jwtUtil.parse(anyString())).thenThrow(new MalformedJwtException("bad"));

        filter.doFilter(request, response, filterChain);

        assertEquals(TokenAuthenticationEntryPoint.TOKEN_INVALID,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
    }

    @Test
    void unknownUser_setsTokenInvalid() throws Exception {
        request.addHeader("Authorization", "Bearer good-token");
        Claims claims = Jwts.claims().subject("99").build();
        when(jwtUtil.parse("good-token")).thenReturn(claims);
        when(jwtUtil.extractUserId(claims)).thenReturn(99L);
        when(usuarioDetailsService.loadUserByUserID(99L))
                .thenThrow(new UsernameNotFoundException("gone"));

        filter.doFilter(request, response, filterChain);

        assertEquals(TokenAuthenticationEntryPoint.TOKEN_INVALID,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private DetallesUsuario detalles(Long id, boolean activo) {
        return new DetallesUsuario(id, "carlos", "hashed", activo, "MECANICO", 0L, false);
    }

    private DetallesUsuario detallesConCambioPendiente() {
        return new DetallesUsuario(1L, "carlos", "hashed", true, "MECANICO", 0L, true);
    }

    private void stubTokenValido() {
        Claims claims = Jwts.claims().subject("1").build();
        when(jwtUtil.parse("good-token")).thenReturn(claims);
        when(jwtUtil.extractUserId(claims)).thenReturn(1L);
    }

    @Test
    void tokenConVersionSesionDesactualizada_seRechaza() throws Exception {
        Claims claims = Jwts.claims().subject("1").add("sv", 0L).build();
        when(jwtUtil.parse("good-token")).thenReturn(claims);
        when(jwtUtil.extractUserId(claims)).thenReturn(1L);
        when(usuarioDetailsService.loadUserByUserID(1L)).thenReturn(
                new DetallesUsuario(1L, "carlos", "hashed", true, "MECANICO", 1L, false));
        request.addHeader("Authorization", "Bearer good-token");
        request.setRequestURI("/api/productos");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(TokenAuthenticationEntryPoint.TOKEN_INVALID,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
    }

    @Test
    void cambioPasswordPendiente_conParametroDeMatriz_permiteLaRutaDeCambio() throws Exception {
        request.addHeader("Authorization", "Bearer good-token");
        request.setRequestURI("/api/auth/cambiar-password;jsessionid=abc");
        stubTokenValido();
        when(usuarioDetailsService.loadUserByUserID(1L)).thenReturn(detallesConCambioPendiente());

        filter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
    }

    @Test
    void cambioPasswordPendiente_bloqueaOtrasRutas() throws Exception {
        request.addHeader("Authorization", "Bearer good-token");
        request.setRequestURI("/api/productos");
        stubTokenValido();
        when(usuarioDetailsService.loadUserByUserID(1L)).thenReturn(detallesConCambioPendiente());

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(TokenAuthenticationEntryPoint.CAMBIO_PASSWORD_PENDIENTE,
                request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
    }

    @Test
    void cambioPasswordPendiente_permiteLaRutaDeCambio() throws Exception {
        request.addHeader("Authorization", "Bearer good-token");
        request.setRequestURI("/api/auth/cambiar-password");
        stubTokenValido();
        when(usuarioDetailsService.loadUserByUserID(1L)).thenReturn(detallesConCambioPendiente());

        filter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(request.getAttribute(TokenAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE));
        verify(filterChain).doFilter(request, response);
    }
}
