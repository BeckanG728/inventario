package com.taller.seguridad.api.impl;

import com.taller.seguridad.usuario.entity.Rol;
import com.taller.seguridad.usuario.entity.Usuario;
import com.taller.seguridad.usuario.repository.RolRepository;
import com.taller.seguridad.usuario.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreparacionSeguridadImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private RolRepository rolRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PreparacionSeguridadImpl service;

    @Test
    void usuariosDemo_soloJefeRequiereCambioDeClave() {
        when(usuarioRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(rolRepository.findByNombre("JEFE_TALLER")).thenReturn(Optional.of(new Rol("JEFE_TALLER")));
        when(rolRepository.findByNombre("MECANICO")).thenReturn(Optional.of(new Rol("MECANICO")));
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(usuarioRepository.save(org.mockito.ArgumentMatchers.any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.asegurarUsuariosDemo("jefe.demo", List.of("mec.demo"), "Pass123!");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository, times(2)).save(captor.capture());
        List<Usuario> guardados = captor.getAllValues();
        assertEquals("JEFE_TALLER", guardados.get(0).getRol().getNombre());
        assertTrue(guardados.get(0).isCambioPasswordPendiente());
        assertEquals("MECANICO", guardados.get(1).getRol().getNombre());
        assertFalse(guardados.get(1).isCambioPasswordPendiente());
    }
}
