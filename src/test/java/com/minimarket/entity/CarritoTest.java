package com.minimarket.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CarritoTest {

    // Disponibilidad de stock
    @Test
    void productoDebeTenerStockDisponible() {

        Categoria categoria = new Categoria();

        Producto producto = new Producto();
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(10);
        producto.setCategoria(categoria);

        Carrito carrito = new Carrito();
        carrito.setProducto(producto);
        carrito.setCantidad(2);

        assertNotNull(carrito.getProducto());
        assertTrue(carrito.getProducto().getStock() >= carrito.getCantidad());
    }

    // Caso sin stock
    @Test
    void productoNoTieneStockSuficiente() {

        Categoria categoria = new Categoria();

        Producto producto = new Producto();
        producto.setNombre("Pan");
        producto.setPrecio(1500.0);
        producto.setStock(1);
        producto.setCategoria(categoria);

        Carrito carrito = new Carrito();
        carrito.setProducto(producto);
        carrito.setCantidad(5);

        assertFalse(carrito.getProducto().getStock() >= carrito.getCantidad());
    }

    // validacion de relacion usuario-carrito

    @Test
    void validarUsuarioAsociadoAlCarrito() {
        //
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);

        assertNotNull(carrito.getUsuario());
        assertEquals(usuario, carrito.getUsuario());
    }

    // validacion de username

    @Test
    void validarUsernameUsuarioAsociado() {

        Usuario usuario = new Usuario();
        usuario.setUsername("admin");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);

        assertEquals("admin", carrito.getUsuario().getUsername());
    }
}