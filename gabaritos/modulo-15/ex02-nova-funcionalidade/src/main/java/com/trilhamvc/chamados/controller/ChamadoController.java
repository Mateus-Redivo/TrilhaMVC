package com.trilhamvc.chamados.controller;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.chamados.exception.RecursoNaoEncontradoException;
import com.trilhamvc.chamados.exception.RegraDeNegocioException;
import com.trilhamvc.chamados.model.Chamado;
import com.trilhamvc.chamados.model.Prioridade;
import com.trilhamvc.chamados.model.Setor;
import com.trilhamvc.chamados.model.StatusChamado;
import com.trilhamvc.chamados.model.Tecnico;
import com.trilhamvc.chamados.repository.ChamadoRepository;
import com.trilhamvc.chamados.repository.ComentarioRepository;
import com.trilhamvc.chamados.repository.SetorRepository;
import com.trilhamvc.chamados.repository.TecnicoRepository;

// CONTROLLER: as rotas de /chamados. É o maior Controller do sistema, e não por acaso:
// além de receber e responder, ele guarda as regras do ciclo de vida do chamado.
// Leia com o módulo 14 em mente (veja "Pontos para discussão" no README).
@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository repository;
    private final SetorRepository setorRepository;
    private final TecnicoRepository tecnicoRepository;
    private final ComentarioRepository comentarioRepository;

    public ChamadoController(ChamadoRepository repository, SetorRepository setorRepository,
                             TecnicoRepository tecnicoRepository, ComentarioRepository comentarioRepository) {
        this.repository = repository;
        this.setorRepository = setorRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.comentarioRepository = comentarioRepository;
    }

    // GET /chamados, GET /chamados?status=ABERTO, GET /chamados?prioridade=ALTA
    // ou os dois juntos. O Spring converte o texto da URL para o enum;
    // um valor que não existe (?status=FECHADO) vira 400 no GlobalExceptionHandler.
    @GetMapping
    public List<Chamado> listar(@RequestParam(required = false) StatusChamado status,
                                @RequestParam(required = false) Prioridade prioridade) {
        // Dois filtros opcionais = quatro combinações = quatro consultas diferentes
        if (status != null && prioridade != null) {
            return repository.findByStatusAndPrioridade(status, prioridade);
        }
        if (status != null) {
            return repository.findByStatus(status);
        }
        if (prioridade != null) {
            return repository.findByPrioridade(prioridade);
        }
        return repository.findAll();
    }

    // "/resumo" é um caminho fixo; "/{id}" é um molde. Quando os dois servem,
    // o Spring escolhe o fixo, então GET /chamados/resumo nunca cai no buscar().
    @GetMapping("/resumo")
    public Map<String, Long> resumir() {
        // Um Map vira um objeto JSON: cada chave vira um campo.
        // LinkedHashMap guarda as chaves na ordem em que foram inseridas.
        Map<String, Long> resumo = new LinkedHashMap<>();
        for (StatusChamado status : StatusChamado.values()) {
            resumo.put(status.name(), repository.countByStatus(status));
        }
        return resumo;
    }

    @GetMapping("/{id}")
    public Chamado buscar(@PathVariable Long id) {
        return chamadoExistente(id);
    }

    @PostMapping
    public ResponseEntity<Chamado> cadastrar(@Valid @RequestBody Chamado chamado) {
        chamado.setSetor(setorInformado(chamado.getSetor()));
        // status (ABERTO), dataAbertura (agora) e tecnico (nenhum) já nascem certos no Model.
        // Os três são READ_ONLY: o que o cliente mandar nesses campos é ignorado.
        Chamado salvo = repository.save(chamado);
        return ResponseEntity.created(URI.create("/chamados/" + salvo.getId())).body(salvo);
    }

    // Corpo: { "status": "EM_ATENDIMENTO" }
    @PatchMapping("/{id}/status")
    public Chamado alterarStatus(@PathVariable Long id, @Valid @RequestBody AlteracaoDeStatus pedido) {
        Chamado chamado = chamadoExistente(id);
        StatusChamado atual = chamado.getStatus();
        StatusChamado novo = pedido.getStatus();

        // REGRA DE NEGÓCIO dentro do Controller: decisão discutível de propósito.
        // O chamado anda uma etapa por vez e só para a frente:
        // ABERTO -> EM_ATENDIMENTO -> RESOLVIDO. Pular, voltar ou repetir: 409.
        // Enum se compara com ==, como número: cada valor existe uma vez só na memória.
        boolean vaiAtender = atual == StatusChamado.ABERTO && novo == StatusChamado.EM_ATENDIMENTO;
        boolean vaiResolver = atual == StatusChamado.EM_ATENDIMENTO && novo == StatusChamado.RESOLVIDO;
        if (!vaiAtender && !vaiResolver) {
            throw new RegraDeNegocioException("nao e possivel mudar o status de " + atual + " para " + novo);
        }
        // Outra regra: ninguém atende um chamado que não tem técnico
        if (vaiAtender && chamado.getTecnico() == null) {
            throw new RegraDeNegocioException("o chamado precisa de um tecnico antes de entrar em atendimento");
        }

        chamado.setStatus(novo);
        return repository.save(chamado);
    }

    // Corpo: { "tecnicoId": 2 }
    @PatchMapping("/{id}/tecnico")
    public Chamado atribuirTecnico(@PathVariable Long id, @Valid @RequestBody AtribuicaoDeTecnico pedido) {
        Chamado chamado = chamadoExistente(id);
        if (chamado.getStatus() == StatusChamado.RESOLVIDO) {
            throw new RegraDeNegocioException("chamado resolvido nao pode mudar de tecnico");
        }

        Long tecnicoId = pedido.getTecnicoId();
        Tecnico tecnico = tecnicoRepository.findById(tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("tecnico", tecnicoId));
        if (!tecnico.isAtivo()) {
            throw new RegraDeNegocioException("o tecnico " + tecnicoId + " esta inativo e nao pode receber chamados");
        }

        chamado.setTecnico(tecnico);
        return repository.save(chamado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Chamado chamado = chamadoExistente(id);
        // Chamado em atendimento ou resolvido é histórico: não se apaga
        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraDeNegocioException("apenas chamados com status ABERTO podem ser removidos");
        }
        // EXERCÍCIO 02: sem esta checagem, o banco recusaria o DELETE (os comentários
        // apontam para o chamado pela chave estrangeira) e o cliente veria um 500
        if (comentarioRepository.existsByChamadoId(id)) {
            throw new RegraDeNegocioException("chamado com comentarios nao pode ser removido");
        }
        repository.delete(chamado);
        return ResponseEntity.noContent().build();
    }

    private Chamado chamadoExistente(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("chamado", id));
    }

    // O corpo do POST traz só a referência ("setor": { "id": 2 }). Aqui ela é trocada
    // pelo setor de verdade, lido do banco. É a mesma busca que o SetorController faz:
    // a repetição entre Controllers que o módulo 14 aponta.
    private Setor setorInformado(Setor informado) {
        Long setorId = informado.getId();
        // "setor": {} passa pelo @NotNull (o objeto existe), mas não diz QUAL setor.
        // Sem este if, findById(null) lançaria uma exceção e o cliente receberia 500.
        if (setorId == null) {
            throw new RecursoNaoEncontradoException("setor", setorId);
        }
        return setorRepository.findById(setorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("setor", setorId));
    }
}
