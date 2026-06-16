package com.minimarket.service.impl;

import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void debeBuscarProductoPorId() {

        Producto producto = new Producto();
        producto.setId(1L);

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(producto));

        Producto resultado = productoService.findById(1L);

        assertEquals(1L,
                resultado.getId());
    }

    @Test
    void debeGuardarProducto() {

        Producto producto = new Producto();
        producto.setNombre("Coca Cola");

        when(productoRepository.save(producto))
                .thenReturn(producto);

        Producto resultado = productoService.save(producto);

        assertEquals("Coca Cola",
                resultado.getNombre());
    }

    @Test
    void debeBuscarPorCategoria() {

        when(productoRepository.findByCategoriaId(1L))
                .thenReturn(List.of(new Producto()));

        List<Producto> productos = productoService.findByCategoriaId(1L);

        assertEquals(1,
                productos.size());
    }
}