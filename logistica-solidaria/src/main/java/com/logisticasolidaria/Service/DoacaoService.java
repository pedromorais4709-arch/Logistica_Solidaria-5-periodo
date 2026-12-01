package com.logisticasolidaria.Service;

import com.logisticasolidaria.Model.Doacao;
import com.logisticasolidaria.Model.Usuario;
import com.logisticasolidaria.Repository.DoacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class DoacaoService {

    private static final Logger log = LoggerFactory.getLogger(DoacaoService.class);

    public static final String STATUS_INICIAL = "Pendente";
    public static final Set<String> CATEGORIAS_VALIDAS =
            Set.of("Alimentos", "Vestuário", "Higiene", "Educação");

    private final DoacaoRepository doacaoRepository;

    public DoacaoService(DoacaoRepository doacaoRepository) {
        this.doacaoRepository = doacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<Doacao> filtrar(String status, String categoria) {
        return doacaoRepository.findAllByOrderByIdDesc().stream()
                .filter(d -> status == null || status.isBlank() || status.equals(d.getStatus()))
                .filter(d -> categoria == null || categoria.isBlank() || categoria.equals(d.getCategoria()))
                .toList();
    }

    /**
     * Regras de negócio: categoria deve ser uma das permitidas, toda doação nova
     * começa como "Pendente", recebe a data de hoje e pertence a quem a cadastrou
     * (o cliente não define status, data nem dono).
     */
    @Transactional
    public Doacao adicionar(Doacao doacao, Usuario doador) {
        if (!CATEGORIAS_VALIDAS.contains(doacao.getCategoria())) {
            throw new IllegalArgumentException("Categoria inválida.");
        }
        if (doador == null) {
            throw new IllegalArgumentException("Doação precisa de um doador.");
        }
        doacao.setId(null);
        doacao.setNome(doacao.getNome().trim());
        doacao.setLocalizacao(doacao.getLocalizacao().trim());
        doacao.setStatus(STATUS_INICIAL);
        doacao.setDataCadastro(LocalDate.now());
        doacao.setDoador(doador);
        Doacao salva = doacaoRepository.save(doacao);
        log.info("Doação cadastrada: id={}, categoria={}, quantidade={}, usuarioId={}",
                salva.getId(), salva.getCategoria(), salva.getQuantidade(), doador.getId());
        return salva;
    }

    @Transactional(readOnly = true)
    public List<Doacao> listarTodas() {
        return doacaoRepository.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public long contarPorStatus(String status) {
        return doacaoRepository.findAllByOrderByIdDesc().stream()
                .filter(d -> status.equals(d.getStatus()))
                .count();
    }

    @Transactional(readOnly = true)
    public long contarDoUsuario(Usuario usuario) {
        return doacaoRepository.countByDoadorId(usuario.getId());
    }

    @Transactional(readOnly = true)
    public List<Doacao> listarRecentes(int limite) {
        return doacaoRepository.findAllByOrderByIdDesc().stream()
                .limit(limite)
                .toList();
    }
}
