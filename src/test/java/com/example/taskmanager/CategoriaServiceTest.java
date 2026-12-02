package com.example.taskmanager;

import com.example.taskmanager.model.Categoria;
import com.example.taskmanager.repository.CategoriaRepository;
import com.example.taskmanager.service.CategoriaService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;


    @Test
    void deveListarCategorias(){

        Categoria categoria = new Categoria("Diversão");
        Categoria categoria1 = new Categoria("Futebol");

        when(categoriaRepository.findAll()).thenReturn(List.of(categoria, categoria1));

        List<Categoria> resultado = categoriaService.listarCategorias();

        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(categoria));
        assertTrue(resultado.contains(categoria1));
        verify(categoriaRepository).findAll();
    }

    @Test
    void deveRetornarCategoriaQuandoIdExistir(){

        Categoria categoria1 = new Categoria("Futebol");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria1));

        Categoria resultado = categoriaService.buscarPorId(1L);

        assertSame(resultado, categoria1);
        verify(categoriaRepository).findById(1L);
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaNaoExistir(){

    when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> categoriaService.buscarPorId(999L));

    verify(categoriaRepository).findById(999L);
    }

    @Test
    void deveSalvarCategoria(){

        Categoria categoria = new Categoria("Musica");

        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        Categoria resultado = categoriaService.salvarCategoria(categoria);

        assertSame(categoria, resultado);
        verify(categoriaRepository).save(categoria);
    }
}
