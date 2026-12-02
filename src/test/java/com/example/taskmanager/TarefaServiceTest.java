package com.example.taskmanager;

import com.example.taskmanager.model.Categoria;
import com.example.taskmanager.model.StatusTarefa;
import com.example.taskmanager.model.Tarefa;
import com.example.taskmanager.repository.CategoriaRepository;
import com.example.taskmanager.repository.TarefaRepository;
import com.example.taskmanager.service.TarefaService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void deveCriarTarefaComStatusPendente() {

        // Arrange
        Tarefa tarefa = new Tarefa("Estudar Testes", "Aprender JUnit e Mockito", null, null);

        when(tarefaRepository.save(tarefa)).thenReturn(tarefa);

        // Act
        Tarefa resultado = tarefaService.salvarTarefa(tarefa, null);

        // Assert
        assertEquals(StatusTarefa.PENDENTE, resultado.getStatus());
        assertEquals(LocalDate.now(), resultado.getDataCriacao());

        verify(tarefaRepository).save(tarefa);
    }

    @Test
    void deveCriarTarefaAssociadaAUmaCategoria() {

        Categoria categoria = new Categoria("Jogos");


        Tarefa tarefa = new Tarefa("Estudar Testes", "Aprender JUnit e Mockito", null, null);

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        when(tarefaRepository.save(tarefa)).thenReturn(tarefa);

        Tarefa resultado = tarefaService.salvarTarefa(tarefa, 1L);

        assertSame(categoria, resultado.getCategoria());

        verify(categoriaRepository).findById(1L);
        verify(tarefaRepository).save(tarefa);
    }

    @Test
    public void deveLancarExcessaoQuandoCategoriaNaoExistir() {

        Tarefa tarefa = new Tarefa("Estudar Testes", "Aprender JUnit e Mockito", null, null);


        when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tarefaService.salvarTarefa(tarefa, 999L));

        verify(categoriaRepository).findById(999L);
        verify(tarefaRepository, never()).save(tarefa);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremTarefasComStatus() {

        when(tarefaRepository.findByStatus(StatusTarefa.CONCLUIDA)).thenReturn(Collections.emptyList());

        List<Tarefa> resultado = tarefaService.buscarPorStatus(StatusTarefa.CONCLUIDA);

        assertTrue(resultado.isEmpty());

        verify(tarefaRepository).findByStatus(StatusTarefa.CONCLUIDA);
    }

    @Test
    void deveRetornarTarefaQuandoIdExistir() {

        Tarefa tarefa = new Tarefa("Estudar Testes", "Aprender JUnit e Mockito", null, null);

        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));

        Optional<Tarefa> resultado = tarefaService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(tarefa, resultado.get());
        verify(tarefaRepository).findById(1L);
    }

    @Test
    void deveRetornarVazioQuandoIdNaoExistir() {

        when(tarefaRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Tarefa> resultado = tarefaService.buscarPorId(999L);

        assertTrue(resultado.isEmpty());
        verify(tarefaRepository).findById(999L);
    }

    @Test
    void deveRetornarTarefasComStatusInformado() {

        Tarefa tarefa = new Tarefa("Estudar Testes", "Aprender JUnit e Mockito", StatusTarefa.PENDENTE, null);
        when(tarefaRepository.findByStatus(StatusTarefa.PENDENTE)).thenReturn(List.of(tarefa));

        List<Tarefa> resultado = tarefaService.buscarPorStatus(StatusTarefa.PENDENTE);

        assertEquals(1, resultado.size());
        assertEquals(tarefa, resultado.get(0));
        verify(tarefaRepository).findByStatus(StatusTarefa.PENDENTE);
    }

    @Test
    void deveListarTarefasComPaginacao() {

        Pageable pageable = PageRequest.of(0, 10);

        Tarefa tarefa = new Tarefa(
                "Estudar Testes",
                "Aprender JUnit e Mockito",
                StatusTarefa.PENDENTE,
                null
        );

        Page<Tarefa> pagina = new PageImpl<>(List.of(tarefa), pageable, 1);

        when(tarefaRepository.findAll(pageable)).thenReturn(pagina);

        Page<Tarefa> resultado = tarefaService.listarTarefas(pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(tarefa, resultado.getContent().get(0));

        verify(tarefaRepository).findAll(pageable);
    }

    @Test
    void deveDeletarTarefaQuandoIdExistir(){

        Tarefa tarefa = new Tarefa(
                "Estudar Testes",
                "Aprender JUnit e Mockito",
                StatusTarefa.PENDENTE,
                null
        );

        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));

        tarefaService.deletarTarefa(1L);

        verify(tarefaRepository).delete(tarefa);
    }

    @Test
    void deveLancarExcecaoQuandoTarefaNaoExistirAoDeletar(){

        when(tarefaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tarefaService.deletarTarefa(999L));
        verify(tarefaRepository).findById(999L);
        verify(tarefaRepository, never()).delete(any(Tarefa.class));
    }

    @Test
    void deveAtualizarTarefaQuandoElaNaoEstiverConcluida(){

        Tarefa tarefaOriginal = new Tarefa(
                "Estudar Testes",
                "Aprender JUnit e Mockito",
                StatusTarefa.PENDENTE,
                null
        );

        Tarefa tarefaUpdate = new Tarefa(
                "Saber se eu quero estudar isso",
                "Rapaz, tem dia que dá vontade nn de estudar",
                StatusTarefa.PENDENTE,
                null
        );

        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefaOriginal));
        when(tarefaRepository.save(tarefaOriginal)).thenReturn(tarefaOriginal);

        tarefaService.atualizarTarefa(tarefaUpdate, 1L);

        assertEquals(tarefaUpdate.getTitulo(), tarefaOriginal.getTitulo());
        assertEquals(tarefaUpdate.getDescricao(), tarefaOriginal.getDescricao());
        assertEquals(tarefaUpdate.getStatus(), tarefaOriginal.getStatus());

        verify(tarefaRepository).save(tarefaOriginal);
    }

    @Test
    void deveLancarExcecaoQuandoTarefaNaoExistirAoAtualizar(){

        Tarefa tarefa = new Tarefa(
                "Saber se eu quero estudar isso",
                "Rapaz, tem dia que dá vontade nn de estudar",
                StatusTarefa.PENDENTE,
                null
        );

        when(tarefaRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> tarefaService.atualizarTarefa(tarefa, 999L));

        verify(tarefaRepository, never()).save(any(Tarefa.class));
    }

    @Test
    void deveLancarExcecaoQuandoTarefaEstiverConcluida(){

        Tarefa tarefa = new Tarefa(
                "Saber se eu quero estudar isso",
                "Rapaz, tem dia que dá vontade nn de estudar",
                StatusTarefa.CONCLUIDA,
                null
        );

        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> tarefaService.atualizarTarefa(tarefa, 1L)
        );

        assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());

        verify(tarefaRepository).findById(1L);


        verify(tarefaRepository, never()).save(any(Tarefa.class));
    }
}
