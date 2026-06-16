package com.minimarket.service.impl;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

        @Mock
        private UsuarioRepository usuarioRepository;

        @InjectMocks
        private UsuarioServiceImpl usuarioService;

        @Test
        void debeBuscarUsuarioPorId() {

                Usuario usuario = new Usuario();
                usuario.setId(1L);
                usuario.setUsername("admin");

                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(usuario));

                Optional<Usuario> resultado = usuarioService.findById(1L);

                assertTrue(resultado.isPresent());
                assertEquals("admin",
                                resultado.get().getUsername());
        }

        @Test
        void debeBuscarUsuarioPorUsername() {

                Usuario usuario = new Usuario();
                usuario.setUsername("vendedor");

                when(usuarioRepository.findByUsername("vendedor"))
                                .thenReturn(Optional.of(usuario));

                Optional<Usuario> resultado = usuarioService.findByUsername("vendedor");

                assertTrue(resultado.isPresent());
                assertEquals("vendedor",
                                resultado.get().getUsername());
        }

        @Test
        void debeGuardarUsuario() {

                Usuario usuario = new Usuario();
                usuario.setUsername("nuevo");

                when(usuarioRepository.save(usuario))
                                .thenReturn(usuario);

                Usuario resultado = usuarioService.save(usuario);

                assertNotNull(resultado);
                assertEquals("nuevo",
                                resultado.getUsername());
        }

        @Test
        void debeEliminarUsuario() {

                usuarioService.deleteById(1L);

                verify(usuarioRepository)
                                .deleteById(1L);
        }

        @Test
        void usuarioDebeTenerDatosCompletos() {

                Usuario usuario = new Usuario();
                usuario.setUsername(null);

                Exception ex = assertThrows(RuntimeException.class, () -> {
                        usuarioService.validarUsuario(usuario);
                });

                assertEquals("Username obligatorio", ex.getMessage());
        }

        @Test
        void usuarioSinRolesNoPuedeRealizarOperacion() {

                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setRoles(null);

                Exception ex = assertThrows(RuntimeException.class, () -> {
                        usuarioService.validarUsuario(usuario);
                });

                assertEquals("Usuario sin roles asignados", ex.getMessage());
        }

        @Test
        void usuarioDebeTenerPassword() {

                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setRoles(Set.of(mock(Rol.class)));
                usuario.setPassword(null);

                RuntimeException ex = assertThrows(
                                RuntimeException.class,
                                () -> usuarioService.validarUsuario(usuario));

                assertEquals("Password obligatorio",
                                ex.getMessage());
        }

        @Test
        void usuarioValidoNoDebeLanzarExcepcion() {

                Rol rol = new Rol("ADMIN");

                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setPassword("123");
                usuario.setRoles(Set.of(rol));

                assertDoesNotThrow(() -> usuarioService.validarUsuario(usuario));
        }

        @Test
        void debeRetornarTodosLosUsuarios() {

                when(usuarioRepository.findAll())
                                .thenReturn(List.of(new Usuario(), new Usuario()));

                var usuarios = usuarioService.findAll();

                assertEquals(2, usuarios.size());
        }

        @Test
        void debeRetornarVacioCuandoUsuarioNoExiste() {

                when(usuarioRepository.findById(99L))
                                .thenReturn(Optional.empty());

                Optional<Usuario> resultado = usuarioService.findById(99L);

                assertTrue(resultado.isEmpty());
        }

        @Test
        void debeRetornarVacioCuandoUsernameNoExiste() {

                when(usuarioRepository.findByUsername("xxx"))
                                .thenReturn(Optional.empty());

                Optional<Usuario> resultado = usuarioService.findByUsername("xxx");

                assertTrue(resultado.isEmpty());
        }
}
