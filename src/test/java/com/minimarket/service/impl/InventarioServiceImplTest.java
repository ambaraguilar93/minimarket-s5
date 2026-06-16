package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;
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
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    @Test
    void debeBuscarInventarioPorId() {
        Inventario inventario = new Inventario();
        inventario.setId(1L);

        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        Inventario resultado = inventarioService.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void debeRetornarNullCuandoInventarioNoExiste() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());

        Inventario resultado = inventarioService.findById(99L);

        assertNull(resultado);
    }

    @Test
    void debeGuardarInventario() {
        Inventario inventario = new Inventario();
        inventario.setCantidad(100);

        when(inventarioRepository.save(inventario)).thenReturn(inventario);

        Inventario resultado = inventarioService.save(inventario);

        assertNotNull(resultado);
        assertEquals(100, resultado.getCantidad());
        verify(inventarioRepository, times(1)).save(inventario);
    }

    @Test
    void debeEliminarInventario() {
        doNothing().when(inventarioRepository).deleteById(1L);

        inventarioService.deleteById(1L);

        verify(inventarioRepository, times(1)).deleteById(1L);
    }

    @Test
    void debeRetornarTodosLosInventarios() {
        when(inventarioRepository.findAll()).thenReturn(List.of(new Inventario(), new Inventario()));

        List<Inventario> lista = inventarioService.findAll();

        assertEquals(2, lista.size());
    }

    @Test
    void debeBuscarInventarioPorProductoId() {
        when(inventarioRepository.findByProductoId(1L)).thenReturn(List.of(new Inventario()));

        List<Inventario> lista = inventarioService.findByProductoId(1L);

        assertEquals(1, lista.size());
    }
}
