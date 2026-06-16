package com.minimarket.service.impl;

import com.minimarket.entity.*;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

        @Mock
        private UsuarioRepository usuarioRepository;

        @Mock
        private VentaRepository ventaRepository;

        @InjectMocks
        private VentaServiceImpl ventaService;

        // 🔥 FIX: ahora usa roles correctos
        private Venta crearVentaValida() {

                Rol rol = new Rol("EMPLEADO");

                Usuario usuario = new Usuario();
                usuario.setId(1L);
                usuario.setUsername("admin");
                usuario.setRoles(Set.of(rol));

                Producto producto = new Producto();
                producto.setNombre("Coca Cola");
                producto.setPrecio(1000.0);
                producto.setStock(10);

                DetalleVenta detalle = new DetalleVenta();
                detalle.setProducto(producto);
                detalle.setCantidad(2);
                detalle.setPrecio(1000.0);

                Venta venta = new Venta();
                venta.setUsuario(usuario);
                venta.setFecha(new Date());
                venta.setDetalles(List.of(detalle));

                return venta;
        }

        @Test
        void debeBuscarVentaPorId() {

                Venta venta = new Venta();
                venta.setId(1L);

                when(ventaRepository.findById(1L))
                                .thenReturn(Optional.of(venta));

                Venta resultado = ventaService.findById(1L);

                assertNotNull(resultado);
                assertEquals(1L, resultado.getId());
        }

        @Test
        void debeGuardarVenta() {

                Usuario usuario = crearVentaValida().getUsuario();

                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(usuario));

                when(ventaRepository.save(any(Venta.class)))
                                .thenReturn(new Venta());

                Venta resultado = ventaService.save(crearVentaValida());

                assertNotNull(resultado);

                verify(ventaRepository, times(1))
                                .save(any(Venta.class));
        }

        @Test
        void debeGuardarVentaConUsuarioValido() {

                Rol rol = new Rol("EMPLEADO");

                Usuario usuario = new Usuario();
                usuario.setId(1L);
                usuario.setRoles(Set.of(rol));

                Venta venta = crearVentaValida();
                venta.setUsuario(usuario);

                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(usuario));

                when(ventaRepository.save(any()))
                                .thenReturn(venta);

                Venta resultado = ventaService.save(venta);

                assertNotNull(resultado);
        }

        @Test
        void debeLanzarErrorCuandoUsuarioEsNulo() {

                Venta venta = crearVentaValida();
                venta.setUsuario(null);

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> ventaService.save(venta));

                assertEquals("Usuario obligatorio", ex.getMessage());
        }

        @Test
        void debeLanzarErrorCuandoUsuarioNoTieneId() {

                Venta venta = crearVentaValida();
                venta.getUsuario().setId(null);

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> ventaService.save(venta));

                assertEquals("Usuario inválido", ex.getMessage());
        }

        @Test
        void debeRechazarUsuarioSinRolValido() {

                Rol rol = new Rol("CLIENTE");

                Venta venta = crearVentaValida();
                venta.getUsuario().setRoles(Set.of(rol));

                // 🔥 FIX CLAVE
                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(venta.getUsuario()));

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> ventaService.save(venta));

                assertEquals("Usuario sin permisos para registrar ventas",
                                ex.getMessage());
        }

        @Test
        void debeAceptarVentaConStockDisponible() {

                Venta venta = crearVentaValida();

                assertDoesNotThrow(() -> ventaService.validarStock(venta));
        }

        @Test
        void debeRechazarVentaConStockInsuficiente() {

                Venta venta = crearVentaValida();

                venta.getDetalles().get(0).getProducto().setStock(1);

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> ventaService.validarStock(venta));

                assertTrue(ex.getMessage().contains("Stock insuficiente"));
        }

        @Test
        void debeCalcularTotalCorrectamente() {

                Venta venta = crearVentaValida();

                Double total = ventaService.calcularTotal(venta);

                assertEquals(2000.0, total);
        }

        @Test
        void debeObtenerVentasPorUsuario() {

                Venta venta1 = new Venta();
                venta1.setId(1L);

                Venta venta2 = new Venta();
                venta2.setId(2L);

                when(ventaRepository.findByUsuarioId(1L))
                                .thenReturn(List.of(venta1, venta2));

                List<Venta> ventas = ventaService.findByUsuarioId(1L);

                assertEquals(2, ventas.size());
        }

        @Test
        void debeRetornarTodasLasVentas() {

                when(ventaRepository.findAll())
                                .thenReturn(List.of(new Venta(), new Venta()));

                List<Venta> ventas = ventaService.findAll();

                assertEquals(2, ventas.size());
        }

        @Test
        void validarUsuarioDebeFallarSiUsuarioNoExiste() {

                Venta venta = crearVentaValida();

                when(usuarioRepository.existsById(1L))
                                .thenReturn(false);

                RuntimeException ex = assertThrows(
                                RuntimeException.class,
                                () -> ventaService.validarUsuario(venta));

                assertEquals("Usuario no existe",
                                ex.getMessage());
        }

        @Test
        void validarUsuarioDebeAceptarUsuarioExistente() {

                Venta venta = crearVentaValida();

                when(usuarioRepository.existsById(1L))
                                .thenReturn(true);

                assertDoesNotThrow(() -> ventaService.validarUsuario(venta));
        }

        @Test
        void validarRolDebeFallarSinRoles() {

                Venta venta = crearVentaValida();

                venta.getUsuario().setRoles(null);

                RuntimeException ex = assertThrows(
                                RuntimeException.class,
                                () -> ventaService.validarRol(venta));

                assertEquals("Usuario sin roles asignados",
                                ex.getMessage());
        }

        @Test
        void validarRolDebeAceptarAdministrador() {

                Rol rol = new Rol("ADMIN");

                Venta venta = crearVentaValida();
                venta.getUsuario().setRoles(Set.of(rol));

                assertDoesNotThrow(() -> ventaService.validarRol(venta));
        }

        @Test
        void validarRolDebeAceptarEmpleado() {

                Rol rol = new Rol("EMPLEADO");

                Venta venta = crearVentaValida();
                venta.getUsuario().setRoles(Set.of(rol));

                assertDoesNotThrow(() -> ventaService.validarRol(venta));
        }

        @Test
        void validarRolDebeRechazarRolInvalido() {

                Rol rol = new Rol("CLIENTE");

                Venta venta = crearVentaValida();
                venta.getUsuario().setRoles(Set.of(rol));

                RuntimeException ex = assertThrows(
                                RuntimeException.class,
                                () -> ventaService.validarRol(venta));

                assertEquals(
                                "Usuario sin permisos para registrar ventas",
                                ex.getMessage());
        }

        @Test
        void debeLanzarErrorCuandoUsuarioNoExiste() {

                Venta venta = crearVentaValida();

                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.empty());

                RuntimeException ex = assertThrows(
                                RuntimeException.class,
                                () -> ventaService.save(venta));

                assertEquals("Usuario no existe",
                                ex.getMessage());
        }

        @Test
        void debeLanzarErrorCuandoUsuarioNoTieneRoles() {

                Venta venta = crearVentaValida();

                Usuario usuario = venta.getUsuario();
                usuario.setRoles(Collections.emptySet());

                when(usuarioRepository.findById(1L))
                                .thenReturn(Optional.of(usuario));

                RuntimeException ex = assertThrows(
                                RuntimeException.class,
                                () -> ventaService.save(venta));

                assertEquals("Usuario sin roles asignados",
                                ex.getMessage());
        }

        @Test
        void debeRetornarNullCuandoVentaNoExiste() {

                when(ventaRepository.findById(1L))
                                .thenReturn(Optional.empty());

                Venta resultado = ventaService.findById(1L);

                assertNull(resultado);
        }
}