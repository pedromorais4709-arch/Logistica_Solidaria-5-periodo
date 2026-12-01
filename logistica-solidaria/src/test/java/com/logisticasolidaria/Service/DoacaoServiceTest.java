package com.logisticasolidaria.Service;

import com.logisticasolidaria.Model.Doacao;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Repository.DoacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DoacaoServiceTest {

    private DoacaoRepository repository;
    private DoacaoService service;
    private final Usuario doador = new Usuario();

    @BeforeEach
    void setUp() {
        repository = mock(DoacaoRepository.class);
        service = new DoacaoService(repository);
        doador.setId(7L);
        doador.setNome("Ana Souza");
        when(repository.save(any(Doacao.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Doacao doacao(Long id, String categoria, String status) {
        Doacao d = new Doacao();
        d.setId(id);
        d.setNome("  Cesta básica  ");
        d.setDescricao("Arroz e feijão");
        d.setCategoria(categoria);
        d.setQuantidade(10);
        d.setLocalizacao(" Maceió - AL ");
        d.setStatus(status);
        return d;
    }

    @Test
    void novaDoacaoSempreComecaPendenteComDataDeHoje() {
        Doacao d = doacao(99L, "Alimentos", "Entregue");
        d.setDataCadastro(LocalDate.of(2000, 1, 1));

        Doacao salva = service.adicionar(d, doador);

        assertThat(salva.getStatus()).isEqualTo("Pendente");
        assertThat(salva.getDataCadastro()).isEqualTo(LocalDate.now());
        assertThat(salva.getId()).isNull();
        assertThat(salva.getNome()).isEqualTo("Cesta básica");
        assertThat(salva.getLocalizacao()).isEqualTo("Maceió - AL");
        assertThat(salva.getDoador()).isSameAs(doador);
    }

    @Test
    void rejeitaCategoriaInvalida() {
        assertThatThrownBy(() -> service.adicionar(doacao(null, "Eletrônicos", null), doador))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void doacaoSemDoadorERejeitada() {
        assertThatThrownBy(() -> service.adicionar(doacao(null, "Alimentos", null), null))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void filtraPorStatusECategoria() {
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(
                doacao(1L, "Alimentos", "Pendente"),
                doacao(2L, "Higiene", "Pendente"),
                doacao(3L, "Alimentos", "Entregue")));

        assertThat(service.filtrar("Pendente", "Alimentos")).extracting(Doacao::getId).containsExactly(1L);
        assertThat(service.filtrar(null, "Alimentos")).hasSize(2);
        assertThat(service.filtrar("", "")).hasSize(3);
        assertThat(service.contarPorStatus("Pendente")).isEqualTo(2);
    }

    @Test
    void recentesRespeitamOrdemDoBancoELimite() {
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(
                doacao(3L, "Higiene", "Pendente"),
                doacao(2L, "Educação", "Pendente"),
                doacao(1L, "Alimentos", "Pendente")));

        assertThat(service.listarRecentes(2)).extracting(Doacao::getId).containsExactly(3L, 2L);
    }

    @Test
    void bancoVazioNaoQuebra() {
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of());
        assertThat(service.listarRecentes(4)).isEmpty();
        assertThat(service.contarPorStatus("Pendente")).isZero();
    }
}
