package com.penseprecifique.api.orcamento;

import java.time.Clock;
import com.penseprecifique.api.shared.domain.entity.Cliente;
import com.penseprecifique.api.shared.domain.entity.FichaTecnicaItem;
import com.penseprecifique.api.shared.domain.entity.Insumo;
import com.penseprecifique.api.shared.domain.entity.ItemCatalogo;
import com.penseprecifique.api.shared.domain.entity.ItemCatalogoComponente;
import com.penseprecifique.api.shared.domain.entity.MovimentacaoInsumo;
import com.penseprecifique.api.shared.domain.entity.MovimentacaoProduto;
import com.penseprecifique.api.shared.domain.entity.Orcamento;
import com.penseprecifique.api.shared.domain.entity.OrcamentoItem;
import com.penseprecifique.api.shared.domain.entity.OrcamentoItemComponente;
import com.penseprecifique.api.shared.domain.entity.OrcamentoItemCustomizacao;
import com.penseprecifique.api.shared.domain.entity.OrcamentoProducao;
import com.penseprecifique.api.shared.domain.entity.Produto;
import com.penseprecifique.api.shared.domain.entity.Producao;
import com.penseprecifique.api.shared.domain.entity.ReciboEstorno;
import com.penseprecifique.api.shared.domain.entity.ReciboPagamento;
import com.penseprecifique.api.shared.domain.entity.Usuario;
import com.penseprecifique.api.shared.domain.enums.EstadoProducao;
import com.penseprecifique.api.shared.domain.enums.MotivoMovimentacaoInsumo;
import com.penseprecifique.api.shared.domain.enums.MotivoMovimentacaoProduto;
import com.penseprecifique.api.shared.domain.enums.ReferenciaMovimentacaoTipo;
import com.penseprecifique.api.shared.domain.enums.TipoMovimentacaoInsumo;
import com.penseprecifique.api.shared.domain.enums.StatusOrcamento;
import com.penseprecifique.api.shared.domain.enums.TipoCancelamento;
import com.penseprecifique.api.shared.domain.enums.TipoDesconto;
import com.penseprecifique.api.shared.domain.enums.TipoMovimentacaoProduto;
import com.penseprecifique.api.shared.domain.enums.TipoProduto;
import com.penseprecifique.api.shared.domain.enums.SituacaoAlertaInsumo;
import com.penseprecifique.api.shared.dto.request.orcamento.AvancaStatusRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.CriarProducaoVinculadaRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.DecisaoProducaoCancelamentoRequest;
import com.penseprecifique.api.shared.dto.request.producao.CancelarProducaoRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.OrcamentoItemCustomizacaoRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.OrcamentoItemRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.OrcamentoRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.PagamentoOrcamentoRequest;
import com.penseprecifique.api.shared.dto.response.orcamento.PagamentoOrcamentoValidadoResponse;
import com.penseprecifique.api.shared.domain.entity.MetodoPagamentoConfiguravel;
import com.penseprecifique.api.shared.dto.request.orcamento.SimularAlertasOrcamentoItemRequest;
import com.penseprecifique.api.shared.dto.request.orcamento.VincularProducaoRequest;
import com.penseprecifique.api.shared.dto.request.producao.ProducaoProdutoRequest;
import com.penseprecifique.api.shared.dto.response.producao.AlertaInsumoResponse;
import com.penseprecifique.api.shared.dto.response.producao.ProducaoResumoResponse;
import com.penseprecifique.api.shared.dto.response.AvisoEstoqueNegativoResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.AvisoEstoqueResponse;
import com.penseprecifique.api.shared.dto.response.ConfirmacaoEstoqueNegativoResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.ItemSemEstoqueResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.OrcamentoProducaoResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.SimulacaoEstoqueProdutoResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.OrcamentoDetalheResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.OrcamentoItemResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.OrcamentoResponse;
import com.penseprecifique.api.shared.dto.response.orcamento.SimulacaoAvancoStatusResponse;
import com.penseprecifique.api.shared.exception.BusinessException;
import com.penseprecifique.api.shared.exception.ResourceNotFoundException;
import com.penseprecifique.api.shared.mapper.OrcamentoMapper;
import com.penseprecifique.api.cliente.ClienteService;
import com.penseprecifique.api.shared.domain.enums.PapelCadastro;
import com.penseprecifique.api.catalogo.ItemCatalogoComponenteRepository;
import com.penseprecifique.api.catalogo.ItemCatalogoRepository;
import com.penseprecifique.api.insumo.InsumoRepository;
import com.penseprecifique.api.insumo.MovimentacaoInsumoRepository;
import com.penseprecifique.api.produto.FichaTecnicaItemRepository;
import com.penseprecifique.api.produto.MovimentacaoProdutoRepository;
import com.penseprecifique.api.produto.CustoMaterialService;
import com.penseprecifique.api.produto.ProdutoRepository;
import com.penseprecifique.api.producao.ProducaoRepository;
import com.penseprecifique.api.producao.ProducaoService;
import com.penseprecifique.api.auth.UsuarioRepository;
import com.penseprecifique.api.util.IdentificadorFormatter;
import com.penseprecifique.api.financeiro.LancamentoFinanceiroService;
import com.penseprecifique.api.financeiro.OrcamentoDaParcela;
import com.penseprecifique.api.financeiro.PagamentoDoOrcamento;
import com.penseprecifique.api.financeiro.PapelParcela;
import com.penseprecifique.api.util.PageableOrdenacaoResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.penseprecifique.api.shared.dto.request.orcamento.QuantidadeProducaoRequest;
import com.penseprecifique.api.shared.dto.response.orcamento.SugestaoQuantidadeProducaoResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OrcamentoService {

    private static final BigDecimal CEM = new BigDecimal("100");
    private static final int MIN_OBS_OUTRO = 30;

    // #354 — allowlist explícita dos campos de ordenação aceitos em GET /orcamentos. Campo fora
    // desta lista é rejeitado com BusinessException (400) por PageableOrdenacaoResolver, nunca mais
    // repassado cru pro Hibernate (UnknownPathException → 500).
    private static final Map<String, String> CAMPOS_ORDENACAO_ORCAMENTO = Map.of(
            "total", "total",
            "createdAt", "createdAt",
            "status", "status",
            "cliente.nome", "cliente.nome",
            "numero", "numero"
    );

    /**
     * #994/#447 — a coluna Status ordena pelo ciclo de vida do orçamento, não pela ordem alfabética; no servidor, para valer em todas as páginas.
     */
    // O COALESCE faz o Spring Data tratar a expressão como função, sem prefixar o alias da consulta.
    private static final Map<String, String> EXPRESSOES_ORDENACAO_ORCAMENTO = Map.of(
            "cicloDeVida", "COALESCE(CASE o.status "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.RASCUNHO THEN 0 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.ENVIADO THEN 1 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.APROVADO THEN 2 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.AGUARDANDO_SINAL THEN 3 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.SINAL_PAGO THEN 4 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.EM_PRODUCAO THEN 5 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.FINALIZADO THEN 6 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.PAGO THEN 7 "
                    + "WHEN com.penseprecifique.api.shared.domain.enums.StatusOrcamento.ENTREGUE THEN 8 "
                    + "ELSE 9 END, 9)"
    );

    private final Clock clock;
    private final OrcamentoRepository orcamentoRepository;
    private final OrcamentoItemRepository orcamentoItemRepository;
    private final OrcamentoItemCustomizacaoRepository orcamentoItemCustomizacaoRepository;
    private final OrcamentoItemComponenteRepository orcamentoItemComponenteRepository;
    private final ItemCatalogoRepository itemCatalogoRepository;
    private final ItemCatalogoComponenteRepository itemCatalogoComponenteRepository;
    private final ClienteService clienteService;
    private final ProdutoRepository produtoRepository;
    private final InsumoRepository insumoRepository;
    private final FichaTecnicaItemRepository fichaTecnicaItemRepository;
    private final MovimentacaoProdutoRepository movimentacaoProdutoRepository;
    private final MovimentacaoInsumoRepository movimentacaoInsumoRepository;
    private final ReciboPagamentoRepository reciboPagamentoRepository;
    private final ReciboEstornoRepository reciboEstornoRepository;
    private final OrcamentoProducaoRepository orcamentoProducaoRepository;
    private final com.penseprecifique.api.producao.ProducaoProdutoRepository producaoProdutoRepository;
    private final ProducaoRepository producaoRepository;
    private final ProducaoService producaoService;
    private final UsuarioRepository usuarioRepository;
    private final OrcamentoMapper orcamentoMapper;
    private final CustoMaterialService custoMaterialService;
    private final PagamentoOrcamentoValidador pagamentoValidador; // #1185
    private final LancamentoFinanceiroService lancamentoFinanceiroService; // #1174

    /**
     * Frente 3/P-BE-CONSOLIDADO-001 — filtro opcional de intervalo de data de criação
     * (dataCriacaoDe/dataCriacaoAte), combinável com status/busca já existentes (critério AND).
     * createdAt é LocalDateTime; dataCriacaoDe/dataCriacaoAte chegam como LocalDate (yyyy-MM-dd, mesmo
     * formato de dataInicioDe/dataInicioAte em GET /producoes) e são convertidos aqui pro início/fim
     * do dia antes de ir pro repositório, pra intervalo inclusive nos dois extremos.
     */
    @Transactional(readOnly = true)
    public Page<OrcamentoResponse> listar(StatusOrcamento status, String busca,
                                           LocalDate dataCriacaoDe, LocalDate dataCriacaoAte, Pageable pageable) {
        UUID usuarioId = getUsuarioIdAutenticado();
        String buscaNormalizada = busca != null && !busca.isBlank() ? busca : null;
        LocalDateTime dataCriacaoDeInicio = dataCriacaoDe != null ? dataCriacaoDe.atStartOfDay() : null;
        LocalDateTime dataCriacaoAteFim = dataCriacaoAte != null ? dataCriacaoAte.atTime(LocalTime.MAX) : null;

        Pageable pageableOrdenado = PageableOrdenacaoResolver.resolverMisto(pageable, CAMPOS_ORDENACAO_ORCAMENTO,
                EXPRESSOES_ORDENACAO_ORCAMENTO, "total, createdAt, status, cicloDeVida, cliente.nome, numero");
        // #380: a lista sem ordenação escolhida abre pelo número desc; qualquer outra coluna desempata pelo número desc.
        if (pageableOrdenado.getSort().isUnsorted()) {
            pageableOrdenado = PageRequest.of(pageableOrdenado.getPageNumber(), pageableOrdenado.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "numero"));
        } else if (pageableOrdenado.getSort().getOrderFor("numero") == null) {
            pageableOrdenado = PageRequest.of(pageableOrdenado.getPageNumber(), pageableOrdenado.getPageSize(),
                    pageableOrdenado.getSort().and(Sort.by(Sort.Direction.DESC, "numero")));
        }
        Page<Orcamento> page = orcamentoRepository.buscar(
                usuarioId, status, buscaNormalizada, dataCriacaoDeInicio, dataCriacaoAteFim, pageableOrdenado);
        Page<OrcamentoResponse> mapeado = page.map(orcamentoMapper::toResponse);
        return new PageImpl<>(mapeado.getContent(), pageable, mapeado.getTotalElements());
    }

    @Transactional(readOnly = true)
    public OrcamentoDetalheResponse buscarPorId(UUID id) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));
        return montarDetalhe(orcamento);
    }

    /** RN-NOVA-26 (V0.8.3, #319+387) — mesmo critério de estado não-terminal de RN-NOVA-19/20. */
    private static final List<EstadoProducao> ESTADOS_PRODUCAO_NAO_TERMINAIS =
            List.of(EstadoProducao.AGUARDANDO_INICIO, EstadoProducao.EM_ANDAMENTO, EstadoProducao.TRAVADA);

    /**
     * #194/ORC-028 (rótulo antigo "RN-NOVA-5" — ver RN-NOVA-24) — itens do orçamento cujo produto
     * não tem estoque suficiente pra cobrir a quantidade solicitada. Somente leitura: alimenta a
     * condição de exibir o checkbox de seleção no card "Estoque insuficiente" do Detalhe
     * (RN-NOVA-25) — a criação da produção em si passa por {@link #criarProducaoVinculada}, não por
     * aqui. V0.13.0 (#516, RN-NOVA-1/9) — item de Catálogo resolve por componente (N deles), não
     * mais por um único "produto vendido".
     *
     * <p>RN-NOVA-26 — cada item também expõe {@code producaoVinculadaId}/
     * {@code identificadorProducaoVinculada} quando já existe uma produção em estado não-terminal
     * cobrindo aquele produto especificamente (critério diferente do de RN-NOVA-16, que olha o
     * status do Orçamento, não o estado da Produção). 1 query batched
     * ({@code buscarVinculosAtivosPorProduto}) para o orçamento inteiro, nunca 1 lookup por item.
     */
    @Transactional(readOnly = true)
    public List<ItemSemEstoqueResponse> itensSemEstoque(UUID id) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        Map<UUID, Object[]> vinculoAtivoPorProduto = new LinkedHashMap<>();
        for (Object[] linha : orcamentoProducaoRepository.buscarVinculosAtivosPorProduto(
                orcamento.getId(), ESTADOS_PRODUCAO_NAO_TERMINAIS)) {
            vinculoAtivoPorProduto.putIfAbsent((UUID) linha[0], linha);
        }

        List<OrcamentoItem> itens = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        List<ItemSemEstoqueResponse> semEstoque = new ArrayList<>();
        for (OrcamentoItem item : itens) {
            if (item.getItemCatalogo() != null) {
                // RN-NOVA-9 (V0.13.0, #516) — item de Catálogo com N componentes (RN-NOVA-1): só os
                // componentes Produto-base entram no card "Criar Produção" — Insumo nunca foi
                // produzível via Produção, mesmo critério de antes desta versão (Insumo não tinha
                // vínculo de catálogo nenhum até agora).
                for (OrcamentoItemComponente c : orcamentoItemComponenteRepository.findByOrcamentoItemId(item.getId())) {
                    if (c.getProdutoBase() == null) {
                        continue;
                    }
                    montarItemSemEstoque(c.getProdutoBase(), c.getQuantidade(), vinculoAtivoPorProduto)
                            .ifPresent(semEstoque::add);
                }
            } else if (item.getProduto() != null) {
                montarItemSemEstoque(item.getProduto(), BigDecimal.valueOf(item.getQuantidade()), vinculoAtivoPorProduto)
                        .ifPresent(semEstoque::add);
            }
        }
        // Achado do teste manual (V0.10.0) — Customização também é produzível, mas ficava de fora
        // do card "Estoque insuficiente" (nunca oferecia "Criar produção"/"Vincular à produção
        // existente"/"Visualizar produção" pra ela).
        for (OrcamentoItemCustomizacao c : buscarCustomizacoesDosItens(itens)) {
            montarItemSemEstoque(c.getProduto(), BigDecimal.valueOf(c.getQuantidade()), vinculoAtivoPorProduto)
                    .ifPresent(semEstoque::add);
        }
        return semEstoque;
    }

    private Optional<ItemSemEstoqueResponse> montarItemSemEstoque(Produto produto, BigDecimal solicitada,
                                                                    Map<UUID, Object[]> vinculoAtivoPorProduto) {
        BigDecimal estoqueAtual = produto.getEstoqueAtual();
        if (estoqueAtual.compareTo(solicitada) >= 0) {
            return Optional.empty();
        }

        ItemSemEstoqueResponse resposta = new ItemSemEstoqueResponse();
        resposta.setProdutoId(produto.getId());
        resposta.setIdentificador(IdentificadorFormatter.formatar("PRO", produto.getNumero()));
        resposta.setNomeProduto(com.penseprecifique.api.util.NomeMarca.rotulo(produto.getNome(), produto.getMarca()));
        resposta.setQuantidadeSolicitada(solicitada);
        resposta.setEstoqueAtual(estoqueAtual);
        resposta.setQuantidadeFaltante(solicitada.subtract(estoqueAtual));

        Object[] vinculo = vinculoAtivoPorProduto.get(produto.getId());
        if (vinculo != null) {
            resposta.setProducaoVinculadaId((UUID) vinculo[1]);
            resposta.setIdentificadorProducaoVinculada(
                    IdentificadorFormatter.formatar("PRD", (Integer) vinculo[2]));
        }
        return Optional.of(resposta);
    }

    public OrcamentoDetalheResponse criar(OrcamentoRequest request) {
        Usuario usuario = getUsuarioAutenticado();
        UUID usuarioId = usuario.getId();

        // #539/RN-NOVA-3 (V0.15.0) — vínculo novo: só cadastro ativo com papel Cliente.
        Cliente cliente = clienteService.resolverParaVinculo(request.getClienteId(), usuarioId,
                PapelCadastro.CLIENTE, null);

        validarRegras(request);
        validarSinalAte(request, null);

        TipoDesconto tipoDesconto = parseTipoDesconto(request.getTipoDesconto());

        Orcamento orcamento = Orcamento.builder()
                .usuario(usuario)
                .cliente(cliente)
                .numero(proximoNumero(usuarioId))
                .status(StatusOrcamento.RASCUNHO)
                .prazoProducaoDias(request.getPrazoProducaoDias())
                .inicioAssimQueAprovado(request.isInicioAssimQueAprovado())
                .dataInicioEstimada(request.getDataInicioEstimada())
                .sinalAte(request.getSinalAte())
                .sinalAtivo(request.isSinalAtivo())
                .percentualSinal(request.getPercentualSinal())
                .descontoTipo(tipoDesconto)
                .descontoValor(request.getDescontoValor() != null ? request.getDescontoValor() : BigDecimal.ZERO)
                .observacoes(request.getObservacoes())
                .dataValidade(request.getDataValidade())
                .build();
        orcamento = orcamentoRepository.save(orcamento);

        BigDecimal subtotalOrcamento = BigDecimal.ZERO;

        for (OrcamentoItemRequest itemReq : request.getItens()) {
            validarOrigemItem(itemReq);
            subtotalOrcamento = subtotalOrcamento.add(criarItem(orcamento, itemReq, usuarioId));
        }

        validarDesconto(subtotalOrcamento, tipoDesconto, orcamento.getDescontoValor());
        BigDecimal total = calcularTotal(subtotalOrcamento, tipoDesconto, orcamento.getDescontoValor());

        orcamento.setSubtotal(subtotalOrcamento);
        orcamento.setTotal(total);

        if (orcamento.getSinalAtivo()) {
            orcamento.setValorSinal(calcularValorSinal(total, request));
        }

        orcamento = orcamentoRepository.save(orcamento);

        OrcamentoDetalheResponse response = montarDetalhe(orcamento);
        List<OrcamentoItem> itensGravados = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        response.setAvisosEstoque(calcularAvisosEstoque(itensGravados));
        return response;
    }

    /**
     * RN-NOVA-4 (V0.8.2) — edição de orçamento em status RASCUNHO. Reaproveita os validadores de
     * {@link #criar()} (XOR de origem — ORC-020, desconto — ORC-002/ORC-017) e a criação de item
     * ({@link #criarItem}). A lista de itens enviada é comparada (diff) contra a persistida — nunca
     * apaga e recria tudo: item que casa por origem+quantidade+customizações ad-hoc mantém o
     * snapshot de preço original, sem recálculo (ORC-001); item sem par no request é removido; item
     * do request sem par na lista persistida é criado como item novo, com snapshot atual (mesma
     * lógica de item recém-adicionado — troca de produto é modelada como remover+adicionar, nunca
     * mutação in-place do mesmo item, para não colidir com ORC-001).
     */
    public OrcamentoDetalheResponse editar(UUID id, OrcamentoRequest request) {
        Usuario usuario = getUsuarioAutenticado();
        UUID usuarioId = usuario.getId();

        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        // Guard de status primeiro (fail fast) — ORC-004: fora de RASCUNHO, edição é bloqueada.
        if (orcamento.getStatus() != StatusOrcamento.RASCUNHO) {
            throw new BusinessException("Só é possível editar um orçamento em Rascunho.");
        }

        // #539/#538 (V0.15.0, RN-NOVA-2/3) — manter o cliente já salvo não passa pela trava de
        // ativo/papel (CEN-NOVO-4: editar orçamento de cliente inativado); trocar de cliente passa.
        Cliente cliente = clienteService.resolverParaVinculo(request.getClienteId(), usuarioId,
                PapelCadastro.CLIENTE, orcamento.getCliente() != null ? orcamento.getCliente().getId() : null);

        validarRegras(request);
        validarSinalAte(request, orcamento.getSinalAte());
        for (OrcamentoItemRequest itemReq : request.getItens()) {
            validarOrigemItem(itemReq);
        }

        TipoDesconto tipoDesconto = parseTipoDesconto(request.getTipoDesconto());
        BigDecimal descontoValor = request.getDescontoValor() != null ? request.getDescontoValor() : BigDecimal.ZERO;

        // Diff item a item: casamento guloso 1:1 entre itens persistidos e itens do request.
        List<OrcamentoItem> disponiveis = new ArrayList<>(orcamentoItemRepository.findByOrcamentoId(orcamento.getId()));
        record Pareamento(OrcamentoItemRequest request, OrcamentoItem casado) {
        }
        List<Pareamento> pareamentos = new ArrayList<>();
        for (OrcamentoItemRequest itemReq : request.getItens()) {
            OrcamentoItem casado = disponiveis.stream().filter(p -> mesmoItem(p, itemReq)).findFirst().orElse(null);
            if (casado != null) {
                disponiveis.remove(casado);
            }
            pareamentos.add(new Pareamento(itemReq, casado));
        }

        // Sobrou em "disponiveis" = não bateu com nenhum item do request → removido.
        for (OrcamentoItem removido : disponiveis) {
            orcamentoItemCustomizacaoRepository.deleteByOrcamentoItemId(removido.getId());
            orcamentoItemComponenteRepository.deleteByOrcamentoItemId(removido.getId());
            orcamentoItemRepository.delete(removido);
        }

        BigDecimal subtotalOrcamento = BigDecimal.ZERO;
        for (Pareamento par : pareamentos) {
            if (par.casado() != null) {
                // Item mantido — snapshot intocado, sem recálculo (ORC-001).
                subtotalOrcamento = subtotalOrcamento.add(par.casado().getSubtotal());
            } else {
                // Item novo (adição real ou resultado de troca de produto) — snapshot atual.
                subtotalOrcamento = subtotalOrcamento.add(criarItem(orcamento, par.request(), usuarioId));
            }
        }

        validarDesconto(subtotalOrcamento, tipoDesconto, descontoValor);
        BigDecimal total = calcularTotal(subtotalOrcamento, tipoDesconto, descontoValor);

        orcamento.setCliente(cliente);
        orcamento.setPrazoProducaoDias(request.getPrazoProducaoDias());
        orcamento.setInicioAssimQueAprovado(request.isInicioAssimQueAprovado());
        orcamento.setDataInicioEstimada(request.getDataInicioEstimada());
        orcamento.setSinalAte(request.getSinalAte());
        orcamento.setSinalAtivo(request.isSinalAtivo());
        orcamento.setPercentualSinal(request.getPercentualSinal());
        orcamento.setDescontoTipo(tipoDesconto);
        orcamento.setDescontoValor(descontoValor);
        orcamento.setObservacoes(request.getObservacoes());
        orcamento.setDataValidade(request.getDataValidade());
        orcamento.setSubtotal(subtotalOrcamento);
        orcamento.setTotal(total);
        orcamento.setValorSinal(orcamento.getSinalAtivo() ? calcularValorSinal(total, request) : null);

        orcamento = orcamentoRepository.save(orcamento);

        OrcamentoDetalheResponse response = montarDetalhe(orcamento);
        List<OrcamentoItem> itensGravados = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        response.setAvisosEstoque(calcularAvisosEstoque(itensGravados));
        return response;
    }

    /**
     * RN-NOVA-5 (V0.8.2) — duplica um orçamento existente (qualquer status de origem) para um
     * RASCUNHO novo e independente. Monta um {@link OrcamentoRequest} sintético a partir da entidade
     * original e delega para {@link #criar}, reaproveitando toda a validação/cálculo de lá sem
     * duplicar lógica — inclusive o preço dos itens, sempre recalculado pelo valor atual (nunca o
     * snapshot antigo), tanto para item de Catálogo quanto avulso.
     */
    public OrcamentoDetalheResponse duplicar(UUID id) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento original = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        return criar(montarRequestDuplicacao(original));
    }

    /**
     * RN-NOVA-5 — campos copiados diretamente: cliente, prazo, desconto, observações. Pagamento e sinal NÃO
     * são copiados (CEN-NOVO-43, #1185). Histórico do tratamento antigo do sinal (percentualSinal — quando presente, valorSinal é sempre recalculado por
     * {@link #calcularValorSinal} dentro de {@link #criar}, nunca copiado do original; quando o
     * original configura sinal só por valor direto, sem percentualSinal, o valor é copiado tal como
     * estava — {@link #calcularValorSinal} já trata esse modo como literal, sem recálculo, mesmo em
     * {@code criar()}/{@code editar()} — ver P-B021, #314), desconto, observações. Campos resetados (deixados
     * de fora do request, {@code criar()} já os trata como novo): usuário, número, status, dados de
     * aprovação/sinal-pago/cancelamento. Datas ({@code dataInicioEstimada}/{@code dataValidade})
     * sempre limpas — por isso {@code inicioAssimQueAprovado} é forçado para {@code true} na
     * duplicata (mesmo quando o original é {@code false}), já que copiar {@code false} sem uma data
     * de início específica violaria {@link #validarRegras}. {@code temPrazoProducao} (RN-NOVA-3,
     * V0.8.2) é derivado de {@code prazoProducaoDias != null} do original — não existe como campo
     * próprio na entidade, só no request.
     */
    private OrcamentoRequest montarRequestDuplicacao(Orcamento original) {
        OrcamentoRequest request = new OrcamentoRequest();
        request.setClienteId(original.getCliente().getId());
        request.setTemPrazoProducao(original.getPrazoProducaoDias() != null);
        request.setPrazoProducaoDias(original.getPrazoProducaoDias());
        request.setInicioAssimQueAprovado(true);
        request.setDataInicioEstimada(null);
        // CEN-NOVO-43 / RN-NOVA-37 (V0.19.0, #1185): a duplicata é rascunho SEM pagamento, SEM sinal e SEM parcelas;
        // forma de pagamento e sinal são definidos de novo no passo Pagamento da aprovação.
        request.setSinalAtivo(false);
        request.setTipoDesconto(original.getDescontoTipo() != null ? original.getDescontoTipo().name() : null);
        request.setDescontoValor(original.getDescontoValor());
        request.setObservacoes(original.getObservacoes());
        request.setDataValidade(null);
        request.setSinalAte(null);

        List<OrcamentoItemRequest> itensRequest = new ArrayList<>();
        for (OrcamentoItem itemOriginal : orcamentoItemRepository.findByOrcamentoId(original.getId())) {
            OrcamentoItemRequest itemReq = new OrcamentoItemRequest();
            itemReq.setQuantidade(itemOriginal.getQuantidade());
            itemReq.setCustomizacoes(customizacoesAdHocRequest(itemOriginal));
            if (itemOriginal.getItemCatalogo() != null) {
                itemReq.setItemCatalogoId(itemOriginal.getItemCatalogo().getId());
            } else {
                itemReq.setProdutoId(itemOriginal.getProduto().getId());
                itemReq.setMargemAplicada(itemOriginal.getMargemAplicada());
                // RN-NOVA-5 — preço recalculado: preco_venda ATUAL do cadastro do produto, não o
                // snapshot antigo do item (criarItem() não lê isso sozinho para origem avulsa).
                itemReq.setPrecoUnitario(itemOriginal.getProduto().getPrecoVenda());
            }
            itensRequest.add(itemReq);
        }
        request.setItens(itensRequest);
        return request;
    }

    /**
     * RN-NOVA-4 — critério de "mesmo item" no diff de edição: mesma origem (itemCatalogoId ou
     * produtoId), mesma quantidade e mesmas customizações ad-hoc (ver {@link #mesmasCustomizacoesAdHoc}).
     * Preço/margem informados no request são ignorados para efeito de casamento — só decidem o
     * snapshot de um item novo, nunca "desempatam" um item já existente.
     */
    private boolean mesmoItem(OrcamentoItem persistido, OrcamentoItemRequest req) {
        boolean mesmaOrigemCatalogo = persistido.getItemCatalogo() != null && req.getItemCatalogoId() != null
                && persistido.getItemCatalogo().getId().equals(req.getItemCatalogoId());
        boolean mesmaOrigemAvulsa = persistido.getItemCatalogo() == null && req.getItemCatalogoId() == null
                && persistido.getProduto() != null && req.getProdutoId() != null
                && persistido.getProduto().getId().equals(req.getProdutoId());
        if (!mesmaOrigemCatalogo && !mesmaOrigemAvulsa) {
            return false;
        }
        if (!persistido.getQuantidade().equals(req.getQuantidade())) {
            return false;
        }
        return mesmasCustomizacoesAdHoc(persistido, req.getCustomizacoes());
    }

    /**
     * Compara as customizações ad-hoc (RN-030) do item persistido contra as do request. Desde
     * V0.13.0 (#516, RN-NOVA-1) a parcela "fixa" de um item de Catálogo não mora mais nesta tabela
     * (ver {@link #customizacoesAdHocPersistidas}) — comparação direta, sem subtração nenhuma.
     */
    private boolean mesmasCustomizacoesAdHoc(OrcamentoItem persistido, List<OrcamentoItemCustomizacaoRequest> customizacoesRequest) {
        Map<UUID, Integer> adHocPersistido = customizacoesAdHocPersistidas(persistido);

        Map<UUID, Integer> adHocRequest = new LinkedHashMap<>();
        for (OrcamentoItemCustomizacaoRequest c : customizacoesRequest) {
            adHocRequest.merge(c.getProdutoId(), c.getQuantidade(), Integer::sum);
        }

        return adHocPersistido.equals(adHocRequest);
    }

    /**
     * Multiset (produtoId -> quantidade) das customizações ad-hoc (RN-030) de um item persistido.
     * Compartilhado por {@link #mesmasCustomizacoesAdHoc} (diff de edição, RN-NOVA-4) e
     * {@link #customizacoesAdHocRequest} (reconstrução para duplicação, RN-NOVA-5).
     *
     * <p>V0.13.0 (#516, RN-NOVA-1) — antes desta versão, a parcela "fixa" de um item de Catálogo
     * (customização anexada ao pacote) era gravada nesta MESMA tabela junto com a ad-hoc, e este
     * método precisava recalcular o conjunto fixo ao vivo a partir do catálogo para subtraí-lo (com
     * um fallback impreciso quando o catálogo mudava depois da criação do item). Isso não existe
     * mais: a composição do Item de Catálogo (N componentes, Insumo XOR Produto) não tem preço
     * próprio (RN-NOVA-2/3) e por isso vive só em {@link OrcamentoItemComponente} — esta tabela
     * agora é sempre 100% ad-hoc, para as duas origens (Catálogo ou avulso).
     */
    private Map<UUID, Integer> customizacoesAdHocPersistidas(OrcamentoItem persistido) {
        Map<UUID, Integer> adHoc = new LinkedHashMap<>();
        for (OrcamentoItemCustomizacao c : orcamentoItemCustomizacaoRepository.findByOrcamentoItemId(persistido.getId())) {
            adHoc.merge(c.getProduto().getId(), c.getQuantidade(), Integer::sum);
        }
        return adHoc;
    }

    /**
     * RN-NOVA-5 — reconstrói a lista de customizações ad-hoc de um item persistido no formato de
     * request, para alimentar {@link #criarItem} na duplicação (que readiciona os componentes do
     * catálogo automaticamente — só a parcela ad-hoc precisa vir explícita).
     */
    private List<OrcamentoItemCustomizacaoRequest> customizacoesAdHocRequest(OrcamentoItem persistido) {
        Map<UUID, Integer> adHoc = customizacoesAdHocPersistidas(persistido);
        List<OrcamentoItemCustomizacaoRequest> resultado = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : adHoc.entrySet()) {
            OrcamentoItemCustomizacaoRequest custReq = new OrcamentoItemCustomizacaoRequest();
            custReq.setProdutoId(entry.getKey());
            custReq.setQuantidade(entry.getValue());
            resultado.add(custReq);
        }
        return resultado;
    }

    /**
     * Cria um {@link OrcamentoItem} novo (origem Catálogo ou avulsa, RN-054/ORC-020) com snapshot de
     * preço no momento da criação (ORC-001/ORC-024) e suas customizações (fixas do pacote + ad-hoc,
     * RN-048/RN-030). Extraído de {@link #criar()} para reaproveitar em {@link #editar()} — item novo
     * na edição (adição real ou resultado de troca de produto) segue exatamente a mesma lógica de um
     * item recém-adicionado na criação.
     */
    private BigDecimal criarItem(Orcamento orcamento, OrcamentoItemRequest itemReq, UUID usuarioId) {
        OrcamentoItem item;
        BigDecimal subtotalItem;

        if (itemReq.getItemCatalogoId() != null) {
            // RN-045 + RN-046 + RN-NOVA-4 — item só entra no orçamento se o catálogo estiver ativo e
            // nenhum componente estiver inativado/excluído.
            ItemCatalogo itemCatalogo = buscarItemCatalogoParaVenda(itemReq.getItemCatalogoId(), usuarioId);

            // RN-048 — snapshot do preço de venda no momento exato da adição. Por ser uma cópia
            // (não referência viva), nenhuma edição futura no catálogo/produto/margem altera este valor.
            BigDecimal precoUnitario = itemCatalogo.getPrecoVenda();
            subtotalItem = precoUnitario.multiply(BigDecimal.valueOf(itemReq.getQuantidade()));

            item = OrcamentoItem.builder()
                    .orcamento(orcamento)
                    .itemCatalogo(itemCatalogo)
                    .margemAplicada(itemReq.getMargemAplicada())
                    .quantidade(itemReq.getQuantidade())
                    .precoUnitario(precoUnitario)
                    .subtotal(subtotalItem)
                    .build();
            item = orcamentoItemRepository.save(item);

            // RN-NOVA-1/9 (V0.13.0, #516) — snapshot dos N componentes do catálogo (Insumo XOR
            // Produto-base) no momento da adição, pra a baixa/reversão de estoque (RN-NOVA-9)
            // sobreviver a uma edição posterior da composição do catálogo. Quantidade já vem
            // multiplicada pela quantidade do item no orçamento (5 kits × 2 sabonetes/kit = 10) —
            // mesmo critério de {@code calcularQuantidadeMovimentacao} pro produto avulso, pra todo
            // consumidor downstream (baixa/reversão/aviso) ler o total pronto, sem remultiplicar. Sem
            // preço próprio (RN-NOVA-2/3: componente de catálogo não é vendido separado) — por isso
            // não vira linha de OrcamentoItemCustomizacao, mesmo que produtoBase seja CUSTOMIZACAO.
            BigDecimal quantidadeItem = BigDecimal.valueOf(itemReq.getQuantidade());
            for (ItemCatalogoComponente componente : itemCatalogoComponenteRepository.findByItemCatalogoId(itemCatalogo.getId())) {
                orcamentoItemComponenteRepository.save(OrcamentoItemComponente.builder()
                        .orcamentoItem(item)
                        .insumo(componente.getInsumo())
                        .produtoBase(componente.getProdutoBase())
                        .quantidade(componente.getQuantidade().multiply(quantidadeItem))
                        .build());
            }
        } else {
            // RN-054 — produto avulso (sem Catálogo): preco_unitario é o snapshot definitivo informado
            // na hora, nunca recalculado depois mesmo que margem_padrao das Configurações mude.
            Produto produtoAvulso = produtoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(itemReq.getProdutoId(), usuarioId)
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));

            BigDecimal precoUnitario = itemReq.getPrecoUnitario();
            subtotalItem = precoUnitario.multiply(BigDecimal.valueOf(itemReq.getQuantidade()));

            item = OrcamentoItem.builder()
                    .orcamento(orcamento)
                    .produto(produtoAvulso)
                    .margemAplicada(itemReq.getMargemAplicada())
                    .quantidade(itemReq.getQuantidade())
                    .precoUnitario(precoUnitario)
                    .subtotal(subtotalItem)
                    .build();
            item = orcamentoItemRepository.save(item);
        }

        // RN-030 (inalterado) — customizações ad-hoc adicionadas manualmente coexistem com as fixas.
        for (OrcamentoItemCustomizacaoRequest custReq : itemReq.getCustomizacoes()) {
            Produto custProduto = produtoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(custReq.getProdutoId(), usuarioId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customização não encontrada"));
            if (custProduto.getTipo() != TipoProduto.CUSTOMIZACAO) {
                throw new BusinessException("O item '" + custProduto.getNome() + "' não é uma customização válida");
            }
            subtotalItem = subtotalItem.add(salvarCustomizacao(item, custProduto, custReq.getQuantidade()));
        }

        // Atualiza o subtotal do item para incluir customizações (fixas + ad-hoc)
        item.setSubtotal(subtotalItem);
        orcamentoItemRepository.save(item);

        return subtotalItem;
    }

    /**
     * Frente 2/P-BE-CONSOLIDADO-001 (Cenário 207) — simulação de alertas de estoque ao montar o
     * orçamento, sem persistir nada, mesmo espírito de {@code ProducaoService.simularAlertas()}
     * (RN-NOVA-7). Diferença de modelo: Orçamento vende Produto já pronto (estoque do próprio
     * Produto), não consumo de insumo via ficha técnica — por isso a resolução usa
     * {@code Produto.estoqueAtual}/{@code permitirEstoqueNegativo} (mesmo critério de
     * {@link #calcularAvisosEstoque}/{@link #validarEstoqueParaFinalizar}/{@link #decidirSituacaoEstoque}).
     * #218 (RN-NOVA-8/9) — resposta dedicada {@link SimulacaoEstoqueProdutoResponse}, com
     * {@code permitirEstoqueNegativo} explícito (gap do antigo reaproveitamento de
     * {@code AlertaInsumoResponse}, DTO de Produção). SUFICIENTE não é filtrado aqui, mesmo
     * comportamento não-filtrado do simularAlertas de Produção — quem decide omitir da exibição é
     * o front.
     */
    @Transactional(readOnly = true)
    public List<SimulacaoEstoqueProdutoResponse> simularAlertas(List<SimularAlertasOrcamentoItemRequest> itens) {
        UUID usuarioId = getUsuarioIdAutenticado();

        Map<UUID, BigDecimal> necessidadePorProduto = new LinkedHashMap<>();
        Map<UUID, Produto> produtosPorId = new LinkedHashMap<>();

        for (SimularAlertasOrcamentoItemRequest item : itens) {
            for (ProdutoNecessario resolvido : resolverProdutosNecessarios(
                    item.getItemCatalogoId(), item.getProdutoId(), item.getQuantidade(), usuarioId)) {
                necessidadePorProduto.merge(resolvido.produto().getId(), resolvido.necessaria(), BigDecimal::add);
                produtosPorId.putIfAbsent(resolvido.produto().getId(), resolvido.produto());
            }
        }

        List<SimulacaoEstoqueProdutoResponse> alertas = new ArrayList<>();
        for (Map.Entry<UUID, BigDecimal> entry : necessidadePorProduto.entrySet()) {
            Produto produto = produtosPorId.get(entry.getKey());
            BigDecimal necessaria = entry.getValue();
            boolean permitirEstoqueNegativo = Boolean.TRUE.equals(produto.getPermitirEstoqueNegativo());

            SimulacaoEstoqueProdutoResponse alerta = new SimulacaoEstoqueProdutoResponse();
            alerta.setProdutoId(produto.getId());
            alerta.setNomeProduto(com.penseprecifique.api.util.NomeMarca.rotulo(produto.getNome(), produto.getMarca()));
            alerta.setEstoqueAtual(produto.getEstoqueAtual());
            alerta.setQuantidadeNecessaria(necessaria);
            alerta.setPermitirEstoqueNegativo(permitirEstoqueNegativo);
            alerta.setSituacao(decidirSituacaoEstoque(produto.getEstoqueAtual(), necessaria, permitirEstoqueNegativo));
            alertas.add(alerta);
        }
        return alertas;
    }

    /**
     * RN-NOVA-8/9/RN-081/RN-NOVA-11 (revisada) — critério único de "situação de estoque" para um
     * Produto vendido em Orçamento, usado por {@link #simularAlertas} (aviso ao adicionar/checkpoint
     * ao criar, nunca bloqueante). RN-NOVA-10 (bloqueio pré-save em {@code criar()}) foi removida —
     * o orçamento nunca é bloqueado por estoque insuficiente; a única trava real é
     * {@link #validarEstoqueParaFinalizar}, no avanço para FINALIZADO.
     */
    private SituacaoAlertaInsumo decidirSituacaoEstoque(BigDecimal estoqueAtual, BigDecimal necessaria,
                                                          boolean permitirEstoqueNegativo) {
        if (estoqueAtual.compareTo(necessaria) >= 0) {
            return SituacaoAlertaInsumo.SUFICIENTE;
        }
        return permitirEstoqueNegativo ? SituacaoAlertaInsumo.AVISO : SituacaoAlertaInsumo.BLOQUEIO_FUTURO;
    }

    /** Resolução de item em construção (Catálogo ou avulso) para um Produto vendido + quantidade necessária. */
    private record ProdutoNecessario(Produto produto, BigDecimal necessaria) {
    }

    /**
     * Resolve a origem XOR de um item em construção (itemCatalogoId ou produtoId) para os Produtos
     * vendidos + quantidade necessária de cada um — mesma resolução usada por {@link #simularAlertas}.
     *
     * <p>V0.13.0 (#516, RN-NOVA-1) — item de Catálogo pode ter N componentes agora, em vez de 1
     * produto principal. Só os componentes Produto-base entram aqui (mesmo critério de
     * {@link #itensSemEstoque}, RN-NOVA-9 — Insumo nunca teve simulação de estoque em Orçamento
     * antes desta versão, e RN-NOVA-9 não estendeu esta simulação específica pra ele).
     */
    private List<ProdutoNecessario> resolverProdutosNecessarios(UUID itemCatalogoId, UUID produtoId, int quantidade,
                                                          UUID usuarioId) {
        boolean temCatalogo = itemCatalogoId != null;
        boolean temProduto = produtoId != null;
        if (temCatalogo == temProduto) {
            throw new BusinessException(
                    "Cada item deve ter exatamente uma origem: itemCatalogoId (Catálogo) ou produtoId (avulso).");
        }

        if (temCatalogo) {
            ItemCatalogo itemCatalogo = itemCatalogoRepository.findByIdAndDeletedAtIsNull(itemCatalogoId)
                    .filter(i -> i.getCatalogo().getUsuario().getId().equals(usuarioId))
                    .orElseThrow(() -> new BusinessException("Item de catálogo não encontrado"));
            BigDecimal quantidadeItem = BigDecimal.valueOf(quantidade);
            List<ProdutoNecessario> resultado = new ArrayList<>();
            for (ItemCatalogoComponente componente : itemCatalogoComponenteRepository.findByItemCatalogoId(itemCatalogo.getId())) {
                if (componente.getProdutoBase() == null) {
                    continue;
                }
                resultado.add(new ProdutoNecessario(
                        componente.getProdutoBase(), componente.getQuantidade().multiply(quantidadeItem)));
            }
            return resultado;
        }
        Produto produto = produtoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(produtoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
        return List.of(new ProdutoNecessario(produto, BigDecimal.valueOf(quantidade)));
    }

    /**
     * UC-037/#126 — aviso informativo (nunca bloqueia) de estoque insuficiente para os produtos
     * vendidos no orçamento, calculado só na criação. Quantidade é acumulada por produto quando o
     * mesmo produto aparece em mais de um item (mesmo critério de RN-059/validarEstoqueParaFinalizar),
     * para refletir a necessidade real somada, não item a item isoladamente.
     */
    private List<AvisoEstoqueResponse> calcularAvisosEstoque(List<OrcamentoItem> itens) {
        Map<UUID, BigDecimal> quantidadeAcumulada = new LinkedHashMap<>();
        Map<UUID, Produto> produtosPorId = new LinkedHashMap<>();
        for (OrcamentoItem item : itens) {
            if (item.getProduto() != null) {
                quantidadeAcumulada.merge(item.getProduto().getId(), calcularQuantidadeMovimentacao(item), BigDecimal::add);
                produtosPorId.putIfAbsent(item.getProduto().getId(), item.getProduto());
            }
        }
        // RN-NOVA-1/9 (V0.13.0, #516) — componentes Produto-base de itens de Catálogo entram no
        // aviso; Insumo fica de fora deste aviso específico (mesmo critério de
        // itensSemEstoque/resolverProdutosNecessarios — Insumo nunca teve este tipo de aviso em
        // Orçamento antes desta versão).
        for (OrcamentoItemComponente c : buscarComponentesDosItens(itens)) {
            if (c.getProdutoBase() == null) {
                continue;
            }
            Produto produto = c.getProdutoBase();
            quantidadeAcumulada.merge(produto.getId(), c.getQuantidade(), BigDecimal::add);
            produtosPorId.putIfAbsent(produto.getId(), produto);
        }
        // Achado do teste manual (V0.10.0) — Customização também consome estoque próprio (tem
        // ficha técnica/rendimento igual a Produto), mas ficava de fora do aviso de estoque.
        for (OrcamentoItemCustomizacao c : buscarCustomizacoesDosItens(itens)) {
            Produto produto = c.getProduto();
            quantidadeAcumulada.merge(produto.getId(), BigDecimal.valueOf(c.getQuantidade()), BigDecimal::add);
            produtosPorId.putIfAbsent(produto.getId(), produto);
        }

        List<AvisoEstoqueResponse> avisos = new ArrayList<>();
        for (Map.Entry<UUID, BigDecimal> entry : quantidadeAcumulada.entrySet()) {
            Produto produto = produtosPorId.get(entry.getKey());
            BigDecimal necessaria = entry.getValue();
            if (produto.getEstoqueAtual().compareTo(necessaria) < 0) {
                AvisoEstoqueResponse aviso = new AvisoEstoqueResponse();
                aviso.setProdutoId(produto.getId());
                aviso.setNomeProduto(com.penseprecifique.api.util.NomeMarca.rotulo(produto.getNome(), produto.getMarca()));
                aviso.setEstoqueAtual(produto.getEstoqueAtual());
                aviso.setQuantidadeNecessaria(necessaria);
                aviso.setMensagem("Estoque insuficiente para " + necessaria.stripTrailingZeros().toPlainString()
                        + " unidades de " + produto.getNome() + ". Estoque atual: "
                        + produto.getEstoqueAtual().stripTrailingZeros().toPlainString());
                avisos.add(aviso);
            }
        }
        return avisos;
    }

    /**
     * RN-054 — a origem do item é XOR: itemCatalogoId (Catálogo) ou produtoId (avulso), nunca os dois nem nenhum.
     * Item avulso exige precoUnitario informado (snapshot definitivo, não recalculado depois).
     */
    private void validarOrigemItem(OrcamentoItemRequest itemReq) {
        boolean temCatalogo = itemReq.getItemCatalogoId() != null;
        boolean temProduto = itemReq.getProdutoId() != null;
        if (temCatalogo == temProduto) {
            throw new BusinessException(
                    "Cada item do orçamento deve ter exatamente uma origem: itemCatalogoId (Catálogo) ou produtoId (avulso).");
        }
        if (temProduto && itemReq.getPrecoUnitario() == null) {
            throw new BusinessException("O preço unitário é obrigatório para item avulso (sem Catálogo).");
        }
    }

    /**
     * RN-045 + RN-046 — busca o item de catálogo do usuário e valida se está liberado para venda.
     * O bloqueio pode vir do produto inativado/excluído (RN-045) ou do catálogo desativado (RN-046);
     * a mensagem diferencia a causa para orientar a artesã no próximo passo.
     */
    private ItemCatalogo buscarItemCatalogoParaVenda(UUID itemCatalogoId, UUID usuarioId) {
        ItemCatalogo item = itemCatalogoRepository.findByIdAndDeletedAtIsNull(itemCatalogoId)
                .filter(i -> i.getCatalogo().getUsuario().getId().equals(usuarioId))
                .orElseThrow(() -> new BusinessException("Item de catálogo não encontrado"));

        // RN-046 — catálogo desativado bloqueia a venda de todos os seus itens.
        if (!Boolean.TRUE.equals(item.getCatalogo().getAtivo())) {
            throw new BusinessException("O catálogo '" + item.getCatalogo().getNome()
                    + "' está desativado. Reative o catálogo antes de adicionar seus itens ao orçamento.");
        }

        // RN-045/RN-NOVA-4 (V0.13.0, #516) — qualquer componente inativado/excluído bloqueia a
        // venda do item inteiro (generaliza para os N componentes de RN-NOVA-1; mesmo critério de
        // ItemCatalogoService#bloqueadoParaVenda).
        for (ItemCatalogoComponente componente : itemCatalogoComponenteRepository.findByItemCatalogoId(item.getId())) {
            if (componente.getInsumo() != null) {
                Insumo insumo = componente.getInsumo();
                if (!Boolean.TRUE.equals(insumo.getAtivo()) || insumo.getDeletedAt() != null) {
                    throw new BusinessException("O insumo '" + insumo.getNome()
                            + "' deste item de catálogo foi inativado. Reative o insumo ou troque o"
                            + " componente do item antes de adicioná-lo ao orçamento.");
                }
            } else {
                Produto produtoBase = componente.getProdutoBase();
                if (!Boolean.TRUE.equals(produtoBase.getAtivo()) || produtoBase.getDeletedAt() != null) {
                    throw new BusinessException("O produto '" + produtoBase.getNome()
                            + "' deste item de catálogo foi inativado. Reative o produto ou troque o"
                            + " componente do item antes de adicioná-lo ao orçamento.");
                }
            }
        }
        return item;
    }

    /**
     * RN-048 — cria uma linha de customização do orçamento com snapshot do preço de venda do
     * produto CUSTOMIZACAO. Usado tanto pelas customizações fixas do pacote quanto pelas ad-hoc
     * (RN-030). Retorna o subtotal da customização para compor o subtotal do item.
     */
    private BigDecimal salvarCustomizacao(OrcamentoItem item, Produto custProduto, int quantidade) {
        BigDecimal precoUnitario = custProduto.getPrecoVenda();
        BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(quantidade));
        orcamentoItemCustomizacaoRepository.save(OrcamentoItemCustomizacao.builder()
                .orcamentoItem(item)
                .produto(custProduto)
                .quantidade(quantidade)
                .precoUnitario(precoUnitario)
                .subtotal(subtotal)
                .build());
        return subtotal;
    }

    public Object avancarStatus(UUID id, AvancaStatusRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        StatusOrcamento atual = orcamento.getStatus();

        switch (atual) {
            case RASCUNHO:
                orcamento.setStatus(StatusOrcamento.ENVIADO);
                if (orcamento.getDataEnvio() == null) {
                    orcamento.setDataEnvio(LocalDateTime.now(clock));
                }
                break;

            case ENVIADO:
                // V0.19.0 (#1174, RN-NOVA-38) — aprovar exige o passo Pagamento; validado antes de qualquer gravação.
                PagamentoOrcamentoValidadoResponse pagamentoAprovado = validarPagamentoDaAprovacao(orcamento, request, usuarioId);
                // RN-NOVA-2 (V0.8.2) — atalho: sinal inativo + sem prazo de produção + estoque
                // suficiente pula APROVADO/AGUARDANDO_SINAL/SINAL_PAGO/EM_PRODUCAO e vai direto pra
                // FINALIZADO, reaproveitando a mesma checagem/baixa de estoque de EM_PRODUCAO→FINALIZADO.
                // Exceção deliberada ao invariante de ORC-005 (fluxo unidirecional, um passo por vez).
                // RN-NOVA-2 (revisada, P-B012) — ignorarAtalhoAprovacaoDireta=true força o fluxo normal
                // mesmo elegível: usuário recusou o atalho na modal de confirmação do frontend.
                if (!request.isIgnorarAtalhoAprovacaoDireta()
                        && elegivelParaAtalhoAprovacaoDireta(orcamento, !pagamentoAprovado.temSinal())) {
                    List<OrcamentoItem> itensAtalho = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
                    List<UUID> confirmadosAtalho = request.getConfirmarEstoqueNegativoProdutoIds() != null
                            ? request.getConfirmarEstoqueNegativoProdutoIds() : List.of();
                    ResultadoValidacaoEstoque resultadoAtalho = validarEstoqueParaFinalizar(itensAtalho, confirmadosAtalho);
                    if (resultadoAtalho.bloqueados().isEmpty()) {
                        if (!resultadoAtalho.avisosPendentes().isEmpty()) {
                            ConfirmacaoEstoqueNegativoResponse respostaAtalho = new ConfirmacaoEstoqueNegativoResponse();
                            respostaAtalho.setAvisos(resultadoAtalho.avisosPendentes());
                            return respostaAtalho;
                        }
                        // RN-033/ORC-019 — data de aprovação é registrada mesmo pulando o status
                        // APROVADO persistido: o orçamento passou pela aprovação conceitualmente, e
                        // essa data aparece nos PDFs de recibo/multa gerados depois de FINALIZADO.
                        orcamento.setDataAprovacao(LocalDateTime.now(clock));
                        gravarPagamentoDaAprovacao(orcamento, pagamentoAprovado, usuarioId);
                        baixarEstoque(orcamento, itensAtalho);
                        orcamento.setStatus(StatusOrcamento.FINALIZADO);
                        if (orcamento.getDataFinalizacao() == null) {
                            orcamento.setDataFinalizacao(LocalDateTime.now(clock));
                        }
                        break;
                    }
                    // bloqueio duro (produto sem permitirEstoqueNegativo e insuficiente) — atalho não
                    // se aplica, sem erro (RN-NOVA-2), segue para a transição normal abaixo.
                }
                // PP-726 / RN-NOVA-40: aprovação com sinal segue direto para AGUARDANDO_SINAL (sem passo extra por APROVADO).
                orcamento.setStatus(pagamentoAprovado.temSinal() ? StatusOrcamento.AGUARDANDO_SINAL : StatusOrcamento.APROVADO);
                orcamento.setDataAprovacao(LocalDateTime.now(clock));
                gravarPagamentoDaAprovacao(orcamento, pagamentoAprovado, usuarioId);
                break;

            case APROVADO:
                if (Boolean.TRUE.equals(orcamento.getSinalAtivo())) {
                    orcamento.setStatus(StatusOrcamento.AGUARDANDO_SINAL);
                } else {
                    orcamento.setStatus(StatusOrcamento.EM_PRODUCAO);
                }
                break;

            case AGUARDANDO_SINAL:
                if (request.getMetodoSinalRecebidoId() == null) {
                    throw BusinessException.noCampo("metodoSinalRecebidoId", "O método de recebimento do sinal é obrigatório");
                }
                // RN-NOVA-42 (#1185): método configurável ATIVO da própria empresa (id inexistente e de outra empresa: mesma resposta)
                MetodoPagamentoConfiguravel metodoSinal = pagamentoValidador.validarMetodo(request.getMetodoSinalRecebidoId(), usuarioId);
                orcamento.setStatus(StatusOrcamento.SINAL_PAGO);
                orcamento.setDataSinalPago(LocalDateTime.now(clock));
                orcamento.setMetodoSinalRecebido(metodoSinal);
                // RN-NOVA-11 — "Recebi" do sinal baixa a parcela Sinal (ORC-014)
                lancamentoFinanceiroService.baixarDoOrcamento(orcamento, Set.of(PapelParcela.SINAL),
                        request.getDataRecebimento(), metodoSinal.getId());
                // RN-NOVA-40 — sinal de 100%: não há saldo; vai direto a PAGO, com o recibo
                if (orcamento.getValorSinal() != null && orcamento.getTotal() != null
                        && orcamento.getValorSinal().compareTo(orcamento.getTotal()) >= 0) {
                    reciboPagamentoRepository.save(ReciboPagamento.builder()
                            .orcamento(orcamento)
                            .valorTotal(orcamento.getTotal())
                            .valorSinalPago(orcamento.getValorSinal())
                            .valorRestantePago(BigDecimal.ZERO.setScale(2))
                            .totalQuitado(orcamento.getTotal())
                            .metodoPagamento(metodoSinal)
                            .build());
                    orcamento.setDataPagamento(LocalDateTime.now(clock));
                    orcamento.setStatus(StatusOrcamento.PAGO);
                }
                break;

            case SINAL_PAGO:
                orcamento.setStatus(StatusOrcamento.EM_PRODUCAO);
                break;

            case EM_PRODUCAO:
                // RN-NOVA-19/20 (V0.8.3, #375+308, P-B004) — só na transição EM_PRODUCAO→FINALIZADO
                // literal; o atalho de aprovação direta (RN-NOVA-2, case ENVIADO) nunca passa por
                // EM_PRODUCAO e fica deliberadamente fora do escopo desta checagem, mesmo precedente
                // já usado por RN-NOVA-6 (ver DECISOES_V0.8.3.md).
                List<ProducaoResumoResponse> vinculosOrfaos = new ArrayList<>();
                List<String> producoesPendentes = new ArrayList<>();
                // ORC-047 (#398) — a lista de produções (pendentes e canceladas) sai sempre pelo número, do menor para o maior.
                List<OrcamentoProducao> vinculosDoOrcamento = new ArrayList<>(orcamentoProducaoRepository.findByOrcamentoId(orcamento.getId()));
                vinculosDoOrcamento.sort(java.util.Comparator.comparing(v -> v.getProducao().getNumero()));
                for (OrcamentoProducao vinculo : vinculosDoOrcamento) {
                    Producao producaoVinculada = vinculo.getProducao();
                    EstadoProducao estadoVinculado = producaoVinculada.getEstado();
                    String identificadorVinculado = IdentificadorFormatter.formatar("PRD", producaoVinculada.getNumero());
                    if (estadoVinculado == EstadoProducao.AGUARDANDO_INICIO || estadoVinculado == EstadoProducao.EM_ANDAMENTO
                            || estadoVinculado == EstadoProducao.TRAVADA) {
                        producoesPendentes.add(identificadorVinculado + " (" + estadoVinculado + ")");
                    } else if (estadoVinculado == EstadoProducao.CANCELADA || estadoVinculado == EstadoProducao.NAO_REALIZADA) {
                        ProducaoResumoResponse resumo = new ProducaoResumoResponse();
                        resumo.setId(producaoVinculada.getId());
                        resumo.setIdentificador(identificadorVinculado);
                        resumo.setEstado(estadoVinculado);
                        vinculosOrfaos.add(resumo);
                    }
                    // FINALIZADA — vínculo saudável, nenhuma ação.
                }
                if (!producoesPendentes.isEmpty()) {
                    boolean varias = producoesPendentes.size() > 1;
                    throw new BusinessException((varias ? "Produções " : "Produção ")
                            + String.join(", ", producoesPendentes)
                            + " ainda não " + (varias ? "foram finalizadas" : "foi finalizada") + ".");
                }

                List<OrcamentoItem> itensParaBaixa = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
                List<UUID> confirmados = request.getConfirmarEstoqueNegativoProdutoIds() != null
                        ? request.getConfirmarEstoqueNegativoProdutoIds() : List.of();
                ResultadoValidacaoEstoque resultado = validarEstoqueParaFinalizar(itensParaBaixa, confirmados);
                if (!resultado.bloqueados().isEmpty()) {
                    throw new BusinessException(
                            "Estoque insuficiente para " + String.join(", ", resultado.bloqueados())
                                    + ". Este(s) produto(s) não permite(m) estoque negativo.");
                }
                // RN-052/RN-NOVA-20 — algum produto ficaria negativo e/ou há vínculo órfão ainda não
                // confirmado: nada foi baixado, devolve os avisos para o usuário confirmar antes de
                // reenviar. Os dois tipos de aviso coexistem na mesma resposta, sem um suprimir o outro.
                // vinculosOrfaos só deixa de barrar quando confirmarVinculosOrfaos=true — diferente de
                // avisosPendentes (que se esvazia sozinho ao confirmar os ids), o vínculo órfão não tem
                // "id resolvido", só ciência agregada.
                if (!resultado.avisosPendentes().isEmpty() || (!vinculosOrfaos.isEmpty() && !request.isConfirmarVinculosOrfaos())) {
                    ConfirmacaoEstoqueNegativoResponse resposta = new ConfirmacaoEstoqueNegativoResponse();
                    resposta.setAvisos(resultado.avisosPendentes());
                    resposta.setVinculosOrfaos(vinculosOrfaos);
                    return resposta;
                }
                baixarEstoque(orcamento, itensParaBaixa);
                orcamento.setStatus(StatusOrcamento.FINALIZADO);
                if (orcamento.getDataFinalizacao() == null) {
                    orcamento.setDataFinalizacao(LocalDateTime.now(clock));
                }
                break;

            case FINALIZADO:
                // RN-NOVA-10 (V0.10.0, #466, altera ORC-005) — PAGO agora vem antes de ENTREGUE
                // (era o inverso). O gatilho de geração do Recibo de Pagamento é o mesmo de sempre
                // (transição PARA PAGO), só o momento no ciclo de vida mudou.
                BigDecimal valorSinalPago = Boolean.TRUE.equals(orcamento.getSinalAtivo()) && orcamento.getValorSinal() != null
                        ? orcamento.getValorSinal()
                        : BigDecimal.ZERO;
                BigDecimal valorRestantePago = orcamento.getTotal().subtract(valorSinalPago);

                // RN-NOVA-43 — forma realmente recebida (se informada); na falta, vale a combinada
                MetodoPagamentoConfiguravel metodoRecebido = request.getMetodoRecebidoId() == null ? null
                        : pagamentoValidador.validarMetodo(request.getMetodoRecebidoId(), usuarioId);
                reciboPagamentoRepository.save(ReciboPagamento.builder()
                        .orcamento(orcamento)
                        .valorTotal(orcamento.getTotal())
                        .valorSinalPago(valorSinalPago)
                        .valorRestantePago(valorRestantePago)
                        .totalQuitado(orcamento.getTotal())
                        .metodoPagamento(metodoRecebido)
                        .build());
                // RN-NOVA-11 — "Recebi" do saldo/total baixa a parcela correspondente (ORC-007)
                MetodoPagamentoConfiguravel metodoDaBaixa = metodoRecebido != null ? metodoRecebido : orcamento.getMetodoPagamento();
                lancamentoFinanceiroService.baixarDoOrcamento(orcamento, Set.of(PapelParcela.SALDO, PapelParcela.TOTAL),
                        request.getDataRecebimento(), metodoDaBaixa == null ? null : metodoDaBaixa.getId());

                // DT-NOVA-4 (V0.10.0, #466) — setado uma única vez, nunca sobrescrito depois; o
                // frontend passa a checar este campo (não o status atual) pra manter o Recibo de
                // Pagamento visível mesmo depois do orçamento avançar pra ENTREGUE.
                orcamento.setDataPagamento(LocalDateTime.now(clock));
                orcamento.setStatus(StatusOrcamento.PAGO);
                break;

            case PAGO:
                // #560/RN-NOVA-22 (V0.15.0) — evento pontual, gravado uma vez (DT-NOVA-10).
                if (orcamento.getDataEntrega() == null) {
                    orcamento.setDataEntrega(LocalDateTime.now(clock)); // #999: relógio de Brasília
                }
                gravarCustoMaterial(orcamento);
                orcamento.setStatus(StatusOrcamento.ENTREGUE);
                break;

            default:
                throw new BusinessException("Transição de status inválida.");
        }

        orcamento = orcamentoRepository.save(orcamento);
        return montarDetalhe(orcamento);
    }

    /**
     * RN-NOVA-2 (revisada, V0.8.2, P-B012) — simula o resultado de {@link #avancarStatus} para o
     * caso {@code ENVIADO} sem persistir nada, para o frontend decidir se mostra a modal de
     * confirmação do atalho antes de aplicar de verdade. Reaproveita
     * {@link #elegivelParaAtalhoAprovacaoDireta} e {@link #validarEstoqueParaFinalizar} por chamada
     * direta — os dois já são puros (só leem a entidade já carregada, nenhum {@code save()}) — e
     * nunca chama {@link #baixarEstoque}. Só suporta status {@code ENVIADO}, que é o único onde
     * RN-NOVA-2 se aplica; outros status não têm o que simular para este fim.
     */
    @Transactional(readOnly = true)
    public SimulacaoAvancoStatusResponse simularAvancarStatus(UUID id, AvancaStatusRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        if (orcamento.getStatus() != StatusOrcamento.ENVIADO) {
            throw new BusinessException("Simulação de atalho só é aplicável a orçamentos em ENVIADO.");
        }

        SimulacaoAvancoStatusResponse resposta = new SimulacaoAvancoStatusResponse();
        resposta.setStatusAtual(StatusOrcamento.ENVIADO);

        boolean semSinal = request.getPagamento() != null
                ? !Boolean.TRUE.equals(request.getPagamento().getTemSinal())
                : !Boolean.TRUE.equals(orcamento.getSinalAtivo());
        boolean elegivel = !request.isIgnorarAtalhoAprovacaoDireta() && elegivelParaAtalhoAprovacaoDireta(orcamento, semSinal);
        if (!elegivel) {
            resposta.setAtalhoAplicavel(false);
            resposta.setStatusResultante(StatusOrcamento.APROVADO);
            resposta.setAvisosEstoque(List.of());
            return resposta;
        }

        List<OrcamentoItem> itens = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        List<UUID> confirmados = request.getConfirmarEstoqueNegativoProdutoIds() != null
                ? request.getConfirmarEstoqueNegativoProdutoIds() : List.of();
        ResultadoValidacaoEstoque resultado = validarEstoqueParaFinalizar(itens, confirmados);

        if (!resultado.bloqueados().isEmpty()) {
            // bloqueio duro — mesmo critério do avancarStatus real: atalho não se aplica, sem erro.
            resposta.setAtalhoAplicavel(false);
            resposta.setStatusResultante(StatusOrcamento.APROVADO);
            resposta.setAvisosEstoque(List.of());
            return resposta;
        }

        resposta.setAtalhoAplicavel(true);
        resposta.setStatusResultante(StatusOrcamento.FINALIZADO);
        resposta.setAvisosEstoque(resultado.avisosPendentes());
        return resposta;
    }

    /**
     * RN-NOVA-6/RN-PROD-VINC-01/02/RN-ORC-VINC-03 (V0.8.2) — vincula uma produção existente do
     * usuário a um orçamento (N:N, tabela de junção {@code orcamento_producoes}) e sincroniza de
     * verdade os produtos do orçamento com a produção via {@link ProducaoService#adicionarProdutosDeOrcamento}
     * — que também aplica a restrição RN-PROD-VINC-02 (só {@code AGUARDANDO_INICIO} aceita item novo;
     * produção em outro estado lança BusinessException antes de qualquer gravação). Não exige nenhum
     * status específico do orçamento — o vínculo pode ser estabelecido a qualquer momento, mesmo sem
     * nunca chegar a bloquear nenhuma transição (RN-ORC-VINC-01).
     *
     * <p><b>Re-sincronização (P-B017, achado de P-B015):</b> vincular a mesma produção mais de uma vez
     * não é mais um no-op puro depois da primeira chamada — {@link #produtosPendentesDeSincronizacao}
     * compara os itens atuais do orçamento contra o que já foi registrado em histórico
     * ({@code ITEM_ADICIONADO}) para aquele par orçamento+produção e só passa adiante a diferença
     * (delta positivo) de cada produto. Item novo desde o último vínculo entra pela primeira vez; item
     * cuja quantidade aumentou entra só pela diferença; item inalterado não gera chamada nenhuma a
     * {@code adicionarProdutosDeOrcamento} (nunca re-soma o que já foi sincronizado). Quantidade que
     * <em>diminuiu</em> no orçamento não decrementa nada aqui — vincular só adiciona, nunca remove;
     * remover é responsabilidade explícita de {@link #desvincularProducao}.
     */
    public List<OrcamentoProducaoResponse> vincularProducao(UUID id, VincularProducaoRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));
        Producao producao = producaoRepository.findByIdAndUsuarioId(request.getProducaoId(), usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Produção não encontrada"));

        List<ProducaoProdutoRequest> pendentes = produtosPendentesDeSincronizacao(orcamento.getId(), producao.getId());
        // #395/D-004: sempre chama adicionarProdutosDeOrcamento, mesmo com pendentes vazio — é onde
        // vive o guard de RN-PROD-VINC-02 (só AGUARDANDO_INICIO aceita vínculo). Pular a chamada
        // quando não há produto a sincronizar deixava esse caminho (ex.: orçamento sem itens, ou
        // link novo sem nada pendente) gravar orcamento_producoes sem checar o estado da produção.
        producaoService.adicionarProdutosDeOrcamento(producao.getId(), pendentes, usuarioId, orcamento);

        if (orcamentoProducaoRepository.findByOrcamentoIdAndProducaoId(orcamento.getId(), producao.getId()).isEmpty()) {
            orcamentoProducaoRepository.save(OrcamentoProducao.builder()
                    .orcamento(orcamento)
                    .producao(producao)
                    .build());
        }

        return montarVinculosProducao(orcamento.getId());
    }

    /**
     * RN-ORC-VINC-03 (V0.8.2, #320) — desfaz o vínculo entre um orçamento e uma produção, revertendo
     * de verdade o que foi adicionado (delegado a {@link ProducaoService#removerProdutosDeOrcamento},
     * mesma divisão de responsabilidade de {@link #vincularProducao} — a regra de estado/reversão de
     * produto é de Produção, não de Orçamento). Restrição de estado simétrica ao vincular
     * (RN-PROD-VINC-02): só aceito com a produção em {@code AGUARDANDO_INICIO} — decisão fechada em
     * chat (não estava na Spec original), ver {@code DECISOES_V0.8.2.md}. A reversão roda primeiro
     * (fail fast — nada é removido se a produção não estiver no estado certo); a linha de
     * {@code orcamento_producoes} só é apagada depois de a reversão ter sucesso.
     *
     * <p>Overload de 2 argumentos preserva o contrato original — {@code manterProdutos=false},
     * comportamento 100% inalterado (inclusive a exceção lançada para produção fora de
     * {@code AGUARDANDO_INICIO}).
     */
    public void desvincularProducao(UUID id, UUID producaoId) {
        desvincularProducao(id, producaoId, false);
    }

    /**
     * RN-NOVA-17 (V0.8.3, #375+308, P-S001c) — extensão opt-in de {@link #desvincularProducao(UUID, UUID)}
     * para o caso "Sim, manter" (produção vinculada já {@code EM_ANDAMENTO}/{@code TRAVADA}): quando
     * {@code manterProdutos=true} E a produção está num desses 2 estados, só a linha
     * {@code OrcamentoProducao} é removida — produto, histórico (`ITEM_ADICIONADO`, append-only) e
     * estoque continuam intocados. Remoções individuais de produto ("Não, remover", por produto) já
     * aconteceram antes desta chamada, via {@link #removerProdutoDeProducaoAtiva} — esta chamada só
     * fecha o vínculo em si, depois de todas as perguntas "por produto" resolvidas.
     *
     * <p>Deliberadamente um parâmetro opt-in em vez de generalizar o comportamento default: existe
     * teste já verde (P-B017/V0.8.2) que trava o comportamento atual (lança {@code BusinessException}
     * para qualquer estado fora de {@code AGUARDANDO_INICIO}) — {@code manterProdutos=false} preserva
     * esse contrato ponta a ponta, sem mudança de comportamento para quem já chama sem o parâmetro.
     * Produção em estado terminal ({@code FINALIZADA}/{@code CANCELADA}/{@code NAO_REALIZADA}) não é
     * tratada por nenhum dos 2 caminhos — fora do escopo desta RN (ver nota de inferência em
     * {@code DECISOES_V0.8.3.md}, P-S001c) — cai no `else` e herda a mensagem de erro de
     * {@link ProducaoService#removerProdutosDeOrcamento}.
     */
    public void desvincularProducao(UUID id, UUID producaoId, boolean manterProdutos) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        OrcamentoProducao vinculo = orcamentoProducaoRepository
                .findByOrcamentoIdAndProducaoId(orcamento.getId(), producaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Vínculo não encontrado"));

        boolean producaoAtiva = vinculo.getProducao().getEstado() == EstadoProducao.EM_ANDAMENTO
                || vinculo.getProducao().getEstado() == EstadoProducao.TRAVADA;

        if (!(manterProdutos && producaoAtiva)) {
            producaoService.removerProdutosDeOrcamento(producaoId, orcamento.getId(), usuarioId);
        }

        orcamentoProducaoRepository.delete(vinculo);
    }

    /**
     * RN-NOVA-17 (V0.8.3, #375+308, P-S001c) — "Não, remover": delega a
     * {@link ProducaoService#removerProdutoDeProducaoAtiva}, mesma divisão de responsabilidade já
     * usada por {@link #desvincularProducao(UUID, UUID)} (regra de estado/reversão de produto é de
     * Produção, não de Orçamento). Não apaga a linha {@code OrcamentoProducao} — o vínculo em si só
     * é desfeito depois, via {@link #desvincularProducao(UUID, UUID, boolean)} com
     * {@code manterProdutos=true}, quando todas as perguntas "por produto" já foram resolvidas.
     */
    public void removerProdutoDeProducaoAtiva(UUID id, UUID producaoId, UUID produtoId) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        orcamentoProducaoRepository.findByOrcamentoIdAndProducaoId(orcamento.getId(), producaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Vínculo não encontrado"));

        producaoService.removerProdutoDeProducaoAtiva(producaoId, produtoId, orcamento.getId(), usuarioId);
    }

    /**
     * P-B017 (#320) — diferença entre os itens atuais do orçamento e o que já foi registrado como
     * {@code ITEM_ADICIONADO} para o par orçamento+produção (via {@link ProducaoService#produtosJaAdicionadosPeloOrcamento}).
     * Mescla duplicatas do orçamento por {@code produtoId} antes de comparar (mesmo produto pode
     * vir de mais de um {@code OrcamentoItem}). Delta zero ou negativo (quantidade não mudou ou
     * diminuiu) não entra na lista — só delta positivo é considerado "pendente".
     */
    private List<ProducaoProdutoRequest> produtosPendentesDeSincronizacao(UUID orcamentoId, UUID producaoId) {
        Map<UUID, BigDecimal> jaSincronizado = producaoService.produtosJaAdicionadosPeloOrcamento(producaoId, orcamentoId);

        Map<UUID, BigDecimal> atual = new LinkedHashMap<>();
        for (ProducaoProdutoRequest item : produtosDoOrcamentoComoRequest(orcamentoId)) {
            atual.merge(item.getProdutoId(), item.getQuantidade(), BigDecimal::add);
        }

        List<ProducaoProdutoRequest> pendentes = new ArrayList<>();
        for (Map.Entry<UUID, BigDecimal> entry : atual.entrySet()) {
            BigDecimal sincronizado = jaSincronizado.getOrDefault(entry.getKey(), BigDecimal.ZERO);
            BigDecimal delta = entry.getValue().subtract(sincronizado);
            if (delta.compareTo(BigDecimal.ZERO) > 0) {
                ProducaoProdutoRequest pendente = new ProducaoProdutoRequest();
                pendente.setProdutoId(entry.getKey());
                pendente.setQuantidade(delta);
                pendentes.add(pendente);
            }
        }
        return pendentes;
    }

    /**
     * RN-PROD-VINC-03 (V0.8.2, #320) — preview do alerta combinado de insumo/rendimento antes de
     * confirmar {@link #vincularProducao}: soma dos produtos já persistidos na produção com os
     * produtos do orçamento, não cada um isoladamente. Não persiste nada — delega o cálculo a
     * {@link ProducaoService#calcularAlertasComAdicao}, que também aplica a mesma restrição de estado
     * (RN-PROD-VINC-02) do vínculo real, para o preview nunca prometer um vínculo que a confirmação
     * não vai conseguir efetivar.
     */
    @Transactional(readOnly = true)
    public List<AlertaInsumoResponse> simularVincularProducao(UUID id, VincularProducaoRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        return producaoService.calcularAlertasComAdicao(
                request.getProducaoId(), produtosDoOrcamentoComoRequest(orcamento.getId()));
    }

    /**
     * RN-ORC-VINC-05 (V0.8.2, #320, P-B020) — cria uma produção nova já vinculada ao orçamento, numa
     * única operação, sem o risco de duplicar quantidade que existiria se o frontend criasse a
     * produção com os itens do orçamento e depois chamasse {@link #vincularProducao} por cima (que
     * sempre soma). A produção nasce sem nenhum {@code ProducaoProduto} ({@link ProducaoService#criarProducaoBase})
     * e só então recebe os produtos via {@link ProducaoService#adicionarProdutosDeOrcamento} — o
     * mesmo método usado por {@link #vincularProducao}, sem nenhuma lógica de gravação duplicada: como
     * a produção acabou de nascer, o merge-por-produto daquele método nunca encontra nada pré-existente,
     * então todo produto entra pela primeira vez (nunca soma). Produtos vêm sempre do orçamento (não do
     * request) — mesma decisão de {@link #vincularProducao}, sem edição pelo usuário neste momento.
     * Não exige nenhum status específico do orçamento, mesmo critério de {@link #vincularProducao}
     * (RN-ORC-VINC-01 — vínculo é sempre opcional, em qualquer status).
     */
    public List<OrcamentoProducaoResponse> criarProducaoVinculada(UUID id, CriarProducaoVinculadaRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        List<ProducaoProdutoRequest> produtos = filtrarPorProdutoIds(
                produtosDoOrcamentoComoRequest(orcamento.getId()), request.getProdutoIds());
        if (produtos.isEmpty()) {
            throw new BusinessException("Orçamento não tem itens para criar uma produção");
        }
        produtos = aplicarQuantidadesProducao(produtos, request.getQuantidadesProducao(), usuarioId);

        Producao producao = producaoService.criarProducaoBase(usuarioId, request.getDataInicio(),
                request.getDataTerminoPrevista(), request.getObservacoes());
        producaoService.adicionarProdutosDeOrcamento(producao.getId(), produtos, usuarioId, orcamento);

        orcamentoProducaoRepository.save(OrcamentoProducao.builder()
                .orcamento(orcamento)
                .producao(producao)
                .build());

        return montarVinculosProducao(orcamento.getId());
    }

    /**
     * RN-NOVA-39 (V0.18.0, #1166) — produto com insumo não fracionável só produz em múltiplos do
     * rendimento. Para cada um, usa a quantidade informada (múltiplo do rendimento e não menor que o
     * pedido) ou, se ausente, o menor múltiplo que cobre o pedido. Produto fracionável mantém o
     * pedido. Produto informado que não é do orçamento é recusado.
     */
    private List<ProducaoProdutoRequest> aplicarQuantidadesProducao(List<ProducaoProdutoRequest> produtos,
                                                                      List<QuantidadeProducaoRequest> informadas,
                                                                      UUID usuarioId) {
        Map<UUID, BigDecimal> pedidos = new LinkedHashMap<>();
        for (ProducaoProdutoRequest p : produtos) {
            pedidos.merge(p.getProdutoId(), p.getQuantidade(), BigDecimal::add);
        }
        Map<UUID, BigDecimal> escolhidas = new LinkedHashMap<>();
        if (informadas != null) {
            for (QuantidadeProducaoRequest q : informadas) {
                if (!pedidos.containsKey(q.getProdutoId())) {
                    throw new BusinessException("Quantidade informada para produto que não está neste pedido");
                }
                if (escolhidas.put(q.getProdutoId(), q.getQuantidade()) != null) {
                    throw new BusinessException("Quantidade informada mais de uma vez para o mesmo produto");
                }
            }
        }

        List<ProducaoProdutoRequest> resultado = new ArrayList<>();
        for (Map.Entry<UUID, BigDecimal> e : pedidos.entrySet()) {
            BigDecimal quantidade = e.getValue();
            Produto produto = produtoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(e.getKey(), usuarioId).orElse(null);
            if (produto != null && exigeMultiploDoRendimento(produto)) {
                BigDecimal rendimento = produto.getRendimento();
                BigDecimal minimo = menorMultiploQueCobre(e.getValue(), rendimento);
                BigDecimal escolhida = escolhidas.getOrDefault(e.getKey(), minimo);
                if (escolhida.remainder(rendimento).compareTo(BigDecimal.ZERO) != 0 || escolhida.compareTo(minimo) < 0) {
                    throw new BusinessException("Produto " + produto.getNome() + " exige quantidade em múltiplos de "
                            + rendimento.stripTrailingZeros().toPlainString() + " unidades (mínimo "
                            + minimo.stripTrailingZeros().toPlainString() + ")");
                }
                quantidade = escolhida;
            } else if (escolhidas.containsKey(e.getKey())) {
                throw new BusinessException("Produto " + (produto != null ? produto.getNome() : "")
                        + " não exige quantidade múltipla do rendimento");
            }
            ProducaoProdutoRequest r = new ProducaoProdutoRequest();
            r.setProdutoId(e.getKey());
            r.setQuantidade(quantidade);
            resultado.add(r);
        }
        return resultado;
    }

    private boolean exigeMultiploDoRendimento(Produto produto) {
        if (produto.getRendimento() == null || produto.getRendimento().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return fichaTecnicaItemRepository.findByProdutoId(produto.getId()).stream()
                .anyMatch(f -> f.getInsumo() != null && Boolean.FALSE.equals(f.getInsumo().getFracionavel()));
    }

    private BigDecimal menorMultiploQueCobre(BigDecimal pedido, BigDecimal rendimento) {
        return pedido.divide(rendimento, 0, RoundingMode.CEILING).multiply(rendimento);
    }

    /** RN-NOVA-39 (V0.18.0, #1166) — sugestão por produto não fracionável do orçamento, para a janela. */
    @Transactional(readOnly = true)
    public List<SugestaoQuantidadeProducaoResponse> sugerirQuantidadesProducao(UUID id, List<UUID> produtoIds) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));
        Map<UUID, BigDecimal> pedidos = new LinkedHashMap<>();
        for (ProducaoProdutoRequest p : filtrarPorProdutoIds(produtosDoOrcamentoComoRequest(orcamento.getId()), produtoIds)) {
            pedidos.merge(p.getProdutoId(), p.getQuantidade(), BigDecimal::add);
        }
        List<SugestaoQuantidadeProducaoResponse> lista = new ArrayList<>();
        for (Map.Entry<UUID, BigDecimal> e : pedidos.entrySet()) {
            Produto produto = produtoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(e.getKey(), usuarioId).orElse(null);
            if (produto == null || !exigeMultiploDoRendimento(produto)) {
                continue;
            }
            SugestaoQuantidadeProducaoResponse r = new SugestaoQuantidadeProducaoResponse();
            r.setProdutoId(produto.getId());
            r.setNomeProduto(produto.getNome());
            r.setQuantidadePedida(e.getValue());
            r.setRendimento(produto.getRendimento());
            r.setQuantidadeSugerida(menorMultiploQueCobre(e.getValue(), produto.getRendimento()));
            r.setSobra(r.getQuantidadeSugerida().subtract(e.getValue()));
            lista.add(r);
        }
        return lista;
    }

    private List<ProducaoProdutoRequest> produtosDoOrcamentoComoRequest(UUID orcamentoId) {
        List<OrcamentoItem> itens = orcamentoItemRepository.findByOrcamentoId(orcamentoId);
        List<ProducaoProdutoRequest> produtos = new ArrayList<>();
        for (OrcamentoItem item : itens) {
            if (item.getProduto() == null) {
                continue;
            }
            ProducaoProdutoRequest produtoRequest = new ProducaoProdutoRequest();
            produtoRequest.setProdutoId(item.getProduto().getId());
            produtoRequest.setQuantidade(BigDecimal.valueOf(item.getQuantidade()));
            produtos.add(produtoRequest);
        }
        // RN-NOVA-1/9 (V0.13.0, #516) — componentes Produto-base de itens de Catálogo também entram
        // na produção sugerida; Insumo fica de fora (mesmo critério de itensSemEstoque — nunca
        // produzível via Produção).
        for (OrcamentoItemComponente c : buscarComponentesDosItens(itens)) {
            if (c.getProdutoBase() == null) {
                continue;
            }
            ProducaoProdutoRequest produtoRequest = new ProducaoProdutoRequest();
            produtoRequest.setProdutoId(c.getProdutoBase().getId());
            produtoRequest.setQuantidade(c.getQuantidade());
            produtos.add(produtoRequest);
        }
        // Achado do teste manual (V0.10.0) — Customização também é produzível (tem ficha técnica/
        // rendimento igual a Produto), mas ficava de fora da criação/sincronização de Produção a
        // partir do Orçamento; downstream (produtosPendentesDeSincronizacao) já mescla por
        // produtoId, então entradas duplicadas do mesmo produto somam corretamente.
        for (OrcamentoItemCustomizacao c : buscarCustomizacoesDosItens(itens)) {
            ProducaoProdutoRequest produtoRequest = new ProducaoProdutoRequest();
            produtoRequest.setProdutoId(c.getProduto().getId());
            produtoRequest.setQuantidade(BigDecimal.valueOf(c.getQuantidade()));
            produtos.add(produtoRequest);
        }
        return produtos;
    }

    /** Achado do teste manual (V0.10.0) — busca em lote (1 query) as customizações anexadas a uma
     *  lista de itens do orçamento; usada por todo o tratamento de estoque/produção que precisa
     *  considerar Customização junto do produto principal de cada item. */
    private List<OrcamentoItemCustomizacao> buscarCustomizacoesDosItens(List<OrcamentoItem> itens) {
        if (itens.isEmpty()) {
            return List.of();
        }
        return orcamentoItemCustomizacaoRepository.findByOrcamentoItemIdIn(
                itens.stream().map(OrcamentoItem::getId).toList());
    }

    /** V0.13.0 (#516, RN-NOVA-1) — busca em lote (1 query) o snapshot dos componentes de catálogo
     *  (Insumo XOR Produto-base) de uma lista de itens de orçamento, mesmo padrão de
     *  {@link #buscarCustomizacoesDosItens}. Item avulso (RN-054) nunca tem linha aqui. */
    private List<OrcamentoItemComponente> buscarComponentesDosItens(List<OrcamentoItem> itens) {
        if (itens.isEmpty()) {
            return List.of();
        }
        return orcamentoItemComponenteRepository.findByOrcamentoItemIdIn(
                itens.stream().map(OrcamentoItem::getId).toList());
    }

    /**
     * RN-NOVA-13 (V0.8.3, #375+308) — restringe a lista de produtos do orçamento a só os
     * {@code produtoId} selecionados, quando o checkpoint (ou, futuramente, o checkbox de
     * RN-NOVA-25) pede uma produção cobrindo só um subconjunto dos itens. {@code null} preserva o
     * comportamento padrão (todos os itens — usado hoje por {@code ModalVincularProducao}); uma
     * lista vazia explícita é sempre um erro de chamada fora do fluxo de UI esperado (o Frontend já
     * desabilita a ação nesse caso, RN-NOVA-13 "caso composto") — nunca silenciosamente ignorada.
     */
    private List<ProducaoProdutoRequest> filtrarPorProdutoIds(List<ProducaoProdutoRequest> produtos,
                                                                List<UUID> produtoIds) {
        if (produtoIds == null) {
            return produtos;
        }
        if (produtoIds.isEmpty()) {
            throw new BusinessException("Selecione ao menos um item para criar a produção");
        }
        Set<UUID> selecionados = new HashSet<>(produtoIds);
        return produtos.stream()
                .filter(p -> selecionados.contains(p.getProdutoId()))
                .toList();
    }

    /**
     * RN-NOVA-2 (V0.8.2) — checagem barata (sem consulta ao banco além do orçamento já carregado) das
     * duas primeiras condições de habilitação do atalho ENVIADO→FINALIZADO: sinal inativo e nenhum
     * prazo de produção informado. {@code prazoProducaoDias == null} é o único sinal confiável de "sem
     * prazo" garantido por {@link #validarRegras} no momento da escrita (RN-NOVA-3). A terceira
     * condição (estoque suficiente para todos os produtos) é mais cara — só verificada em
     * {@link #avancarStatus} quando estas duas primeiras já passaram. Não checa
     * {@link #validarVinculoProducao} de propósito: RN-NOVA-6 se aplica só às duas transições que
     * persistem {@code status=EM_PRODUCAO}, e o atalho nunca passa por esse status — o atalho existe
     * justamente para quando a produção não é necessária.
     *
     * <p>RN-NOVA-19 (achado de P-A005, corrigido em P-B005, V0.8.3, #379) — a premissa acima
     * ("produção não é necessária") nunca era verificada de fato, só assumida: um orçamento podia
     * ganhar vínculo em {@code orcamento_producoes} (via {@link #vincularProducao}/
     * {@link #criarProducaoVinculada}, nenhum dos dois exige status específico do orçamento,
     * RN-ORC-VINC-01) e mesmo assim continuar elegível ao atalho, pulando {@code EM_PRODUCAO} e,
     * com ele, o bloqueio/aviso de RN-NOVA-19/20 inteiro — sem erro, sem aviso. Corrigido
     * acrescentando a 3ª condição: nenhum vínculo com produção em estado <b>não-terminal</b> (mesmo
     * critério de RN-NOVA-19 — {@code AGUARDANDO_INICIO}/{@code EM_ANDAMENTO}/{@code TRAVADA}
     * desqualificam o atalho; {@code FINALIZADA}/{@code CANCELADA}/{@code NAO_REALIZADA} não, por
     * simetria com a regra irmã). Vínculo órfão ({@code CANCELADA}/{@code NAO_REALIZADA}) continua
     * liberando o atalho, deliberadamente — RN-NOVA-20 é só um AVISO informativo (nunca bloqueio), e
     * o atalho já pula por natureza vários passos/avisos intermediários do fluxo normal.
     */
    private boolean elegivelParaAtalhoAprovacaoDireta(Orcamento orcamento, boolean semSinal) {
        if (!semSinal || orcamento.getPrazoProducaoDias() != null) {
            return false;
        }
        return orcamentoProducaoRepository.findByOrcamentoId(orcamento.getId()).stream()
                .map(vinculo -> vinculo.getProducao().getEstado())
                .noneMatch(estado -> estado == EstadoProducao.AGUARDANDO_INICIO
                        || estado == EstadoProducao.EM_ANDAMENTO
                        || estado == EstadoProducao.TRAVADA);
    }

    /**
     * RN-049/RN-050 — baixa de estoque + registro de movimentação para os itens de um orçamento.
     * Reaproveitada tanto pela transição normal EM_PRODUCAO→FINALIZADO quanto pelo atalho de
     * RN-NOVA-2 (ENVIADO direto pra FINALIZADO) — assume que o chamador já obteve um
     * {@link ResultadoValidacaoEstoque} sem bloqueios nem avisos pendentes antes de chamar este método.
     */
    private void baixarEstoque(Orcamento orcamento, List<OrcamentoItem> itens) {
        for (OrcamentoItem item : itens) {
            if (item.getProduto() == null) {
                continue;
            }
            Produto produto = item.getProduto();
            BigDecimal quantidadeBaixa = calcularQuantidadeMovimentacao(item);
            produto.setEstoqueAtual(produto.getEstoqueAtual()
                    .subtract(quantidadeBaixa));
            produtoRepository.save(produto);

            movimentacaoProdutoRepository.save(MovimentacaoProduto.builder()
                    .produto(produto)
                    .tipo(TipoMovimentacaoProduto.SAIDA)
                    .motivo(MotivoMovimentacaoProduto.ORCAMENTO)
                    .quantidade(quantidadeBaixa)
                    // RN-050: snapshot do catálogo (ou "venda sem catálogo") e do preço vendido no
                    // orçamento (nunca o valor atual)
                    .catalogoReferencia(catalogoReferenciaMovimentacao(item))
                    .precoVendido(item.getPrecoUnitario())
                    .referenciaId(orcamento.getId())
                    .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO.name())
                    .estornada(false)
                    .build());
        }
        // RN-NOVA-1/9 (V0.13.0, #516) — item de Catálogo com N componentes (Insumo XOR Produto-base)
        // baixa TODOS os componentes, não só o antigo "produto principal" + customizações anexadas.
        // Sem preço próprio por componente (RN-NOVA-2/3) — precoVendido fica nulo nessas linhas.
        for (OrcamentoItemComponente c : buscarComponentesDosItens(itens)) {
            if (c.getInsumo() != null) {
                Insumo insumo = c.getInsumo();
                insumo.setEstoqueAtual(insumo.getEstoqueAtual().subtract(c.getQuantidade()));
                insumoRepository.save(insumo);
                movimentacaoInsumoRepository.save(MovimentacaoInsumo.builder()
                        .insumo(insumo)
                        .tipo(TipoMovimentacaoInsumo.SAIDA)
                        .motivo(MotivoMovimentacaoInsumo.ORCAMENTO)
                        .quantidade(c.getQuantidade())
                        .custoUnitario(insumo.getCustoUnitario())
                        .referenciaId(orcamento.getId())
                        .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO)
                        .estornada(false)
                        .build());
            } else {
                Produto produtoBase = c.getProdutoBase();
                produtoBase.setEstoqueAtual(produtoBase.getEstoqueAtual().subtract(c.getQuantidade()));
                produtoRepository.save(produtoBase);
                movimentacaoProdutoRepository.save(MovimentacaoProduto.builder()
                        .produto(produtoBase)
                        .tipo(TipoMovimentacaoProduto.SAIDA)
                        .motivo(MotivoMovimentacaoProduto.ORCAMENTO)
                        .quantidade(c.getQuantidade())
                        .catalogoReferencia(catalogoReferenciaMovimentacao(c.getOrcamentoItem()))
                        .referenciaId(orcamento.getId())
                        .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO.name())
                        .estornada(false)
                        .build());
            }
        }
        // Achado do teste manual (V0.10.0) — Customização também precisa baixar o próprio estoque
        // ao finalizar; antes, só o produto principal de cada item baixava.
        for (OrcamentoItemCustomizacao c : buscarCustomizacoesDosItens(itens)) {
            Produto produto = c.getProduto();
            BigDecimal quantidadeBaixa = BigDecimal.valueOf(c.getQuantidade());
            produto.setEstoqueAtual(produto.getEstoqueAtual().subtract(quantidadeBaixa));
            produtoRepository.save(produto);

            movimentacaoProdutoRepository.save(MovimentacaoProduto.builder()
                    .produto(produto)
                    .tipo(TipoMovimentacaoProduto.SAIDA)
                    .motivo(MotivoMovimentacaoProduto.ORCAMENTO)
                    .quantidade(quantidadeBaixa)
                    .catalogoReferencia(IdentificadorFormatter.formatar("PRO", produto.getNumero()) + " - Customização")
                    .precoVendido(c.getPrecoUnitario())
                    .referenciaId(orcamento.getId())
                    .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO.name())
                    .estornada(false)
                    .build());
        }
    }

    public OrcamentoDetalheResponse cancelar(UUID id, AvancaStatusRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));

        StatusOrcamento atual = orcamento.getStatus();
        LocalDateTime now = LocalDateTime.now(clock);
        // V0.19.0 (#1174, RN-NOVA-12/51) — o que o cancelamento faz no financeiro
        boolean tocaFinanceiro = true;
        BigDecimal estornoValor = null;
        LocalDate estornoData = null;
        UUID estornoMetodoId = null;
        BigDecimal multaAReceber = null;
        // V0.19.0 (#692, RN-NOVA-58) — multa em R$ ou em %; vale em SINAL_PAGO, EM_PRODUCAO, PAGO, ENTREGUE e FINALIZADO.
        // Resolvida antes de qualquer efeito: pedido inválido não altera nada.
        MultaInformada multaInformada = aceitaMulta(atual) ? resolverMulta(request, orcamento.getTotal()) : null;
        // Já cancelado cai no erro de negócio do switch; as decisões só são validadas quando há o que decidir.
        Map<UUID, Boolean> decisoes = atual == StatusOrcamento.CANCELADO
                ? new LinkedHashMap<>() : validarDecisoesProducao(orcamento, request);

        switch (atual) {
            case RASCUNHO:
            case ENVIADO:
            case APROVADO:
            case AGUARDANDO_SINAL:
                orcamento.setCancelamentoTipo(TipoCancelamento.SIMPLES);
                orcamento.setCancelamentoMotivo(request.getMotivoCancelamento());
                break;

            case SINAL_PAGO:
                orcamento.setCancelamentoTipo(multaInformada == null ? TipoCancelamento.ESTORNO : TipoCancelamento.MULTA);
                orcamento.setCancelamentoMotivo(request.getMotivoCancelamento());
                BigDecimal sinalRecebido = orcamento.getValorSinal() == null ? BigDecimal.ZERO : orcamento.getValorSinal();
                ResultadoMulta multaSinal = multaInformada == null ? null
                        : aplicarMulta(orcamento, multaInformada, sinalRecebido, request.isEstornarSinal());
                if (multaSinal != null) {
                    multaAReceber = multaSinal.valorMulta();
                }
                if (request.isEstornarSinal()) {
                    if (request.getDataEstornoSinal() == null) {
                        throw new BusinessException("A data do estorno é obrigatória.");
                    }
                    // RN-NOVA-51/58 — estorna o recebido menos a multa; multa >= recebido: nada é estornado.
                    BigDecimal aEstornar = multaSinal == null ? orcamento.getValorSinal() : multaSinal.valorDevolvido();
                    if (aEstornar != null && aEstornar.signum() > 0) {
                        reciboEstornoRepository.save(ReciboEstorno.builder()
                                .orcamento(orcamento)
                                .valorEstornado(aEstornar)
                                .dataEstorno(request.getDataEstornoSinal())
                                .build());
                        orcamento.setEstornoSinal(true);
                        orcamento.setDataEstornoSinal(request.getDataEstornoSinal());
                        estornoValor = aEstornar;
                        estornoData = request.getDataEstornoSinal().toLocalDate();
                    }
                }
                break;

            case EM_PRODUCAO:
            case FINALIZADO:
                orcamento.setCancelamentoTipo(TipoCancelamento.MULTA);
                orcamento.setCancelamentoMotivo(request.getMotivoCancelamento());
                if (multaInformada != null) {
                    BigDecimal sinalPago = Boolean.TRUE.equals(orcamento.getSinalAtivo()) && orcamento.getValorSinal() != null
                            ? orcamento.getValorSinal() : BigDecimal.ZERO;
                    // mini-estorno automático (RN-NOVA-1): o excedente do sinal sobre a multa volta à cliente
                    ResultadoMulta resultadoMulta = aplicarMulta(orcamento, multaInformada, sinalPago, true);
                    multaAReceber = resultadoMulta.valorMulta();
                    estornoValor = resultadoMulta.valorDevolvido();
                } else {
                    orcamento.setValorMulta(BigDecimal.ZERO); // sem multa: RN-NOVA-28 mantém o tipo MULTA com valor 0
                }
                estornoData = LocalDate.now(clock);
                if (atual == StatusOrcamento.FINALIZADO) {
                    reverterEstoque(orcamento, request.getMotivoCancelamento());
                }
                break;

            case ENTREGUE:
            case PAGO:
                String justificativa = request.getJustificativa();
                if (justificativa == null || justificativa.trim().length() < MIN_OBS_OUTRO) {
                    throw new BusinessException(
                            "A justificativa é obrigatória (mín. " + MIN_OBS_OUTRO + " caracteres)");
                }
                // V0.19.0 (#692, RN-NOVA-51) — duas decisões separadas, ambas obrigatórias
                if (request.getEstornarValorRecebido() == null || request.getDevolverEstoque() == null) {
                    throw new BusinessException("Responda se o valor recebido será estornado e se os insumos voltam ao estoque.");
                }
                orcamento.setCancelamentoTipo(TipoCancelamento.JUSTIFICATIVA);
                orcamento.setCancelamentoMotivo(justificativa);
                LancamentoFinanceiroService.RecebidoDoOrcamento recebidoPago = lancamentoFinanceiroService.recebidoDoOrcamento(orcamento);
                boolean estornaRecebido = Boolean.TRUE.equals(request.getEstornarValorRecebido());
                ResultadoMulta multaPago = multaInformada == null ? null
                        : aplicarMulta(orcamento, multaInformada, recebidoPago.valor(), estornaRecebido);
                if (multaPago != null) {
                    multaAReceber = multaPago.valorMulta();
                }
                if (estornaRecebido) {
                    LancamentoFinanceiroService.RecebidoDoOrcamento recebido = recebidoPago;
                    // RN-NOVA-51 — estorno = recebido menos a multa; multa >= recebido: nenhuma saída
                    estornoValor = multaPago == null ? recebido.valor() : multaPago.valorDevolvido();
                    estornoData = LocalDate.now(clock);
                    estornoMetodoId = recebido.metodoId();
                }
                if (Boolean.TRUE.equals(request.getDevolverEstoque())) {
                    reverterEstoque(orcamento, justificativa);
                }
                break;

            case CANCELADO:
                throw new BusinessException("Este orçamento já foi cancelado.");

            default:
                throw new BusinessException("Cancelamento inválido para o status atual.");
        }

        orcamento.setStatus(StatusOrcamento.CANCELADO);
        orcamento.setDataCancelamento(now);
        orcamento = orcamentoRepository.save(orcamento);
        if (tocaFinanceiro) {
            // PP-708 (RN-NOVA-43) — o estorno sai pela forma realmente recebida (a da baixa), nunca pela combinada se houver baixa
            MetodoPagamentoConfiguravel metodoEstorno = orcamento.getMetodoSinalRecebido() != null
                    ? orcamento.getMetodoSinalRecebido() : orcamento.getMetodoPagamento();
            UUID metodoId = estornoMetodoId;
            if (metodoId == null) {
                metodoId = lancamentoFinanceiroService.recebidoDoOrcamento(orcamento).metodoId();
            }
            if (metodoId == null && metodoEstorno != null) {
                metodoId = metodoEstorno.getId();
            }
            lancamentoFinanceiroService.cancelarDoOrcamento(orcamento, estornoValor, estornoData,
                    metodoId, multaAReceber, LocalDate.now(clock));
        }
        aplicarDecisoesProducaoNoCancelamento(orcamento, decisoes);
        return montarDetalhe(orcamento);
    }

    /**
     * RN-NOVA-40 (V0.18.0, #1167) — o orçamento cancelado sempre se desvincula das produções. Para
     * cada produção ainda aberta (aguardando início, em andamento ou travada), a decisão "cancelar"
     * cancela a produção (insumo já consumido não volta ao estoque: consumo total, sem estorno) e a
     * ausência de decisão ou "manter" deixa a produção como está, sem o vínculo; produtos e histórico
     * (com o orçamento de origem) continuam intactos. Finalizada, cancelada e não realizada não
     * entram na pergunta; só perdem o vínculo.
     */
    private void aplicarDecisoesProducaoNoCancelamento(Orcamento orcamento, Map<UUID, Boolean> decisoes) {
        List<OrcamentoProducao> vinculos = new ArrayList<>(orcamentoProducaoRepository.findByOrcamentoId(orcamento.getId()));
        for (OrcamentoProducao vinculo : vinculos) {
            Producao producao = vinculo.getProducao();
            EstadoProducao estado = producao.getEstado();
            boolean aberta = estado == EstadoProducao.AGUARDANDO_INICIO
                    || estado == EstadoProducao.EM_ANDAMENTO
                    || estado == EstadoProducao.TRAVADA;
            if (aberta && Boolean.TRUE.equals(decisoes.get(producao.getId()))) {
                CancelarProducaoRequest cancelamento = new CancelarProducaoRequest();
                cancelamento.setJustificativa("Orçamento ORC-" + orcamento.getNumero()
                        + " cancelado: produção cancelada junto, por decisão da usuária.");
                producaoService.cancelar(producao.getId(), cancelamento);
                // RN-NOVA-42 — lote cancelado inteiro: os outros pedidos mantêm a situação e ficam sem produção vinculada.
                for (OrcamentoProducao outro : orcamentoProducaoRepository.findByProducaoId(producao.getId())) {
                    if (!outro.getId().equals(vinculo.getId())) {
                        orcamentoProducaoRepository.delete(outro);
                    }
                }
            }
            orcamentoProducaoRepository.delete(vinculo);
        }
    }

    private Map<UUID, Boolean> validarDecisoesProducao(Orcamento orcamento, AvancaStatusRequest request) {
        Map<UUID, Boolean> decisoes = new LinkedHashMap<>();
        if (request.getDecisoesProducao() == null || request.getDecisoesProducao().isEmpty()) {
            return decisoes;
        }
        Set<UUID> vinculadas = orcamentoProducaoRepository.findByOrcamentoId(orcamento.getId()).stream()
                .map(v -> v.getProducao().getId())
                .collect(Collectors.toSet());
        for (DecisaoProducaoCancelamentoRequest decisao : request.getDecisoesProducao()) {
            if (!vinculadas.contains(decisao.getProducaoId())) {
                // Mesma resposta para produção inexistente ou de outra conta: nunca revela o dado alheio.
                throw new ResourceNotFoundException("Produção não encontrada neste orçamento");
            }
            decisoes.put(decisao.getProducaoId(), decisao.isCancelar());
        }
        return decisoes;
    }

    private void reverterEstoque(Orcamento orcamento, String motivo) {
        List<OrcamentoItem> itens = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        for (OrcamentoItem item : itens) {
            if (item.getProduto() == null) {
                continue;
            }
            Produto produto = item.getProduto();
            // RN-049: reversão espelha a baixa
            BigDecimal quantidadeReversao = calcularQuantidadeMovimentacao(item);
            produto.setEstoqueAtual(produto.getEstoqueAtual()
                    .add(quantidadeReversao));
            produtoRepository.save(produto);

            movimentacaoProdutoRepository.save(MovimentacaoProduto.builder()
                    .produto(produto)
                    .tipo(TipoMovimentacaoProduto.ENTRADA)
                    .motivo(MotivoMovimentacaoProduto.ORCAMENTO)
                    .quantidade(quantidadeReversao)
                    .observacao(motivo)
                    .referenciaId(orcamento.getId())
                    .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO.name())
                    .estornada(false)
                    .build());
        }
        // RN-NOVA-1/9 (V0.13.0, #516) — espelha baixarEstoque: reversão de item de Catálogo devolve
        // TODOS os componentes (Insumo XOR Produto-base), não só o antigo "produto principal".
        for (OrcamentoItemComponente c : buscarComponentesDosItens(itens)) {
            if (c.getInsumo() != null) {
                Insumo insumo = c.getInsumo();
                insumo.setEstoqueAtual(insumo.getEstoqueAtual().add(c.getQuantidade()));
                insumoRepository.save(insumo);
                movimentacaoInsumoRepository.save(MovimentacaoInsumo.builder()
                        .insumo(insumo)
                        .tipo(TipoMovimentacaoInsumo.ENTRADA)
                        .motivo(MotivoMovimentacaoInsumo.ORCAMENTO)
                        .quantidade(c.getQuantidade())
                        .custoUnitario(insumo.getCustoUnitario())
                        .observacao(motivo)
                        .referenciaId(orcamento.getId())
                        .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO)
                        .estornada(false)
                        .build());
            } else {
                Produto produtoBase = c.getProdutoBase();
                produtoBase.setEstoqueAtual(produtoBase.getEstoqueAtual().add(c.getQuantidade()));
                produtoRepository.save(produtoBase);
                movimentacaoProdutoRepository.save(MovimentacaoProduto.builder()
                        .produto(produtoBase)
                        .tipo(TipoMovimentacaoProduto.ENTRADA)
                        .motivo(MotivoMovimentacaoProduto.ORCAMENTO)
                        .quantidade(c.getQuantidade())
                        .observacao(motivo)
                        .referenciaId(orcamento.getId())
                        .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO.name())
                        .estornada(false)
                        .build());
            }
        }
        // Achado do teste manual (V0.10.0) — espelha baixarEstoque: reversão de Customização
        // também precisa devolver o próprio estoque, mesmo critério da baixa.
        for (OrcamentoItemCustomizacao c : buscarCustomizacoesDosItens(itens)) {
            Produto produto = c.getProduto();
            BigDecimal quantidadeReversao = BigDecimal.valueOf(c.getQuantidade());
            produto.setEstoqueAtual(produto.getEstoqueAtual().add(quantidadeReversao));
            produtoRepository.save(produto);

            movimentacaoProdutoRepository.save(MovimentacaoProduto.builder()
                    .produto(produto)
                    .tipo(TipoMovimentacaoProduto.ENTRADA)
                    .motivo(MotivoMovimentacaoProduto.ORCAMENTO)
                    .quantidade(quantidadeReversao)
                    .observacao(motivo)
                    .referenciaId(orcamento.getId())
                    .referenciaTipo(ReferenciaMovimentacaoTipo.ORCAMENTO.name())
                    .estornada(false)
                    .build());
        }
    }

    /**
     * RN-059 — produto com permitirEstoqueNegativo=false e estoque insuficiente vira bloqueio duro
     * (tudo ou nada, antes de qualquer baixa), sem opção de forçar. Quantidade é acumulada por produto
     * caso o mesmo produto apareça em mais de um item do orçamento, para refletir o efeito real da
     * baixa sequencial. RN-052 — produto com permitirEstoqueNegativo=true cujo resultado ficaria
     * negativo e cujo id não está em idsConfirmados vira aviso pendente, sem bloquear.
     *
     * Devolve um {@link ResultadoValidacaoEstoque} em vez de lançar exceção no bloqueio duro — os dois
     * chamadores (V0.8.2) dão tratamento diferente ao mesmo bloqueio: em EM_PRODUCAO→FINALIZADO é erro
     * real (o chamador lança {@link BusinessException}, preservando o comportamento anterior deste
     * método); no atalho de RN-NOVA-2 (ENVIADO→FINALIZADO) é só "atalho não se aplica", sem erro
     * (Caso 6) — usar exceção para os dois misturaria essas duas semânticas na mesma chamada.
     */
    private ResultadoValidacaoEstoque validarEstoqueParaFinalizar(List<OrcamentoItem> itens, List<UUID> idsConfirmados) {
        Map<UUID, BigDecimal> quantidadeAcumuladaProduto = new LinkedHashMap<>();
        Map<UUID, Produto> produtosPorId = new LinkedHashMap<>();
        Map<UUID, BigDecimal> quantidadeAcumuladaInsumo = new LinkedHashMap<>();
        Map<UUID, Insumo> insumosPorId = new LinkedHashMap<>();

        for (OrcamentoItem item : itens) {
            if (item.getProduto() == null) {
                continue;
            }
            quantidadeAcumuladaProduto.merge(item.getProduto().getId(), calcularQuantidadeMovimentacao(item), BigDecimal::add);
            produtosPorId.putIfAbsent(item.getProduto().getId(), item.getProduto());
        }
        // RN-NOVA-1/9 (V0.13.0, #516) — item de Catálogo com N componentes: os dois tipos
        // (Insumo/Produto-base) entram no mesmo bloqueio/aviso que já existia só pra Produto.
        for (OrcamentoItemComponente c : buscarComponentesDosItens(itens)) {
            if (c.getInsumo() != null) {
                quantidadeAcumuladaInsumo.merge(c.getInsumo().getId(), c.getQuantidade(), BigDecimal::add);
                insumosPorId.putIfAbsent(c.getInsumo().getId(), c.getInsumo());
            } else {
                quantidadeAcumuladaProduto.merge(c.getProdutoBase().getId(), c.getQuantidade(), BigDecimal::add);
                produtosPorId.putIfAbsent(c.getProdutoBase().getId(), c.getProdutoBase());
            }
        }
        // Achado do teste manual (V0.10.0) — mesmo critério de calcularAvisosEstoque: Customização
        // participa do bloqueio/aviso de estoque negativo, não só o produto principal.
        for (OrcamentoItemCustomizacao c : buscarCustomizacoesDosItens(itens)) {
            Produto produto = c.getProduto();
            quantidadeAcumuladaProduto.merge(produto.getId(), BigDecimal.valueOf(c.getQuantidade()), BigDecimal::add);
            produtosPorId.putIfAbsent(produto.getId(), produto);
        }

        List<String> bloqueados = new ArrayList<>();
        List<AvisoEstoqueNegativoResponse> avisosPendentes = new ArrayList<>();
        for (Map.Entry<UUID, BigDecimal> entry : quantidadeAcumuladaProduto.entrySet()) {
            Produto produto = produtosPorId.get(entry.getKey());
            avaliarEstoqueParaFinalizar(produto.getId(), produto.getNome(), produto.getEstoqueAtual(), entry.getValue(),
                    Boolean.TRUE.equals(produto.getPermitirEstoqueNegativo()), idsConfirmados, bloqueados, avisosPendentes);
        }
        for (Map.Entry<UUID, BigDecimal> entry : quantidadeAcumuladaInsumo.entrySet()) {
            Insumo insumo = insumosPorId.get(entry.getKey());
            avaliarEstoqueParaFinalizar(insumo.getId(), insumo.getNome(), insumo.getEstoqueAtual(), entry.getValue(),
                    Boolean.TRUE.equals(insumo.getPermitirEstoqueNegativo()), idsConfirmados, bloqueados, avisosPendentes);
        }
        return new ResultadoValidacaoEstoque(bloqueados, avisosPendentes);
    }

    /** V0.13.0 (#516, RN-NOVA-9) — avaliação de bloqueio/aviso de estoque negativo genérica
     * (Produto ou Insumo), extraída de {@link #validarEstoqueParaFinalizar} pra não duplicar a
     * lógica entre os dois tipos de componente de Item de Catálogo (RN-NOVA-1). */
    private void avaliarEstoqueParaFinalizar(UUID id, String nome, BigDecimal estoqueAtual, BigDecimal necessaria,
                                              boolean permitirEstoqueNegativo, List<UUID> idsConfirmados,
                                              List<String> bloqueados, List<AvisoEstoqueNegativoResponse> avisosPendentes) {
        BigDecimal resultante = estoqueAtual.subtract(necessaria);
        if (resultante.compareTo(BigDecimal.ZERO) >= 0) {
            return;
        }
        if (!permitirEstoqueNegativo) {
            bloqueados.add(nome);
        } else if (!idsConfirmados.contains(id)) {
            AvisoEstoqueNegativoResponse aviso = new AvisoEstoqueNegativoResponse();
            aviso.setComponenteId(id);
            aviso.setNome(nome);
            aviso.setEstoqueAtual(estoqueAtual);
            aviso.setQuantidadeNecessaria(necessaria);
            aviso.setMensagem("A baixa de " + necessaria.stripTrailingZeros().toPlainString()
                    + " de " + nome + " deixará o estoque negativo (atual: "
                    + estoqueAtual.stripTrailingZeros().toPlainString() + "). Confirme para prosseguir.");
            avisosPendentes.add(aviso);
        }
    }

    /**
     * Resultado de {@link #validarEstoqueParaFinalizar}. {@code bloqueados} são nomes de produtos com
     * {@code permitirEstoqueNegativo=false} e estoque insuficiente; {@code avisosPendentes} são
     * produtos que ficariam negativos mas permitem, ainda sem confirmação do chamador.
     */
    private record ResultadoValidacaoEstoque(List<String> bloqueados, List<AvisoEstoqueNegativoResponse> avisosPendentes) {
    }

    /**
     * RN-054 — baixa/reversão de estoque de um item avulso (sem Catálogo): direto pela quantidade
     * do orçamento. Item de Catálogo (RN-NOVA-1/9, V0.13.0/#516) é resolvido por componente — nunca
     * passa por aqui, ver {@link #buscarComponentesDosItens}.
     */
    private BigDecimal calcularQuantidadeMovimentacao(OrcamentoItem item) {
        return BigDecimal.valueOf(item.getQuantidade());
    }

    /**
     * RN-050 + RN-054 — snapshot da origem do item na movimentação: "{CTG-N}" para Catálogo,
     * "{PRO-N} - Venda sem catálogo" para produto avulso.
     */
    private String catalogoReferenciaMovimentacao(OrcamentoItem item) {
        if (item.getItemCatalogo() != null) {
            return IdentificadorFormatter.formatar("CTG", item.getItemCatalogo().getCatalogo().getNumero());
        }
        return IdentificadorFormatter.formatar("PRO", item.getProduto().getNumero()) + " - Venda sem catálogo";
    }

    /**
     * RN-NOVA-3 (V0.8.2) — substitui ORC-018: prazo de produção deixa de ser obrigatório
     * incondicionalmente, passa a depender da resposta a "Vai ter prazo de produção?"
     * ({@code temPrazoProducao}, obrigatório via {@code @NotNull} no DTO). "Sim" preserva o
     * comportamento antigo de ORC-018 (mínimo 1 dia, obrigatório); "Não" exige
     * {@code prazoProducaoDias} ausente — rejeitado como inconsistência se vier preenchido mesmo
     * assim, em vez de ignorado silenciosamente (evita persistir um valor que o front nunca deveria
     * ter mandado). {@code prazoProducaoDias == null} na entidade é, a partir daqui, o único sinal
     * confiável de "sem prazo" em todo o resto do código (ver {@link #avancarStatus}), garantido por
     * esta validação no momento da escrita.
     */
    private void validarRegras(OrcamentoRequest request) {
        if (Boolean.TRUE.equals(request.getTemPrazoProducao())) {
            if (request.getPrazoProducaoDias() == null) {
                throw new BusinessException("O prazo de produção é obrigatório quando há prazo de produção");
            }
        } else if (request.getPrazoProducaoDias() != null) {
            throw new BusinessException(
                    "O prazo de produção deve ficar vazio quando a resposta for 'Não terá prazo de produção'");
        }

        if (!request.isInicioAssimQueAprovado() && request.getDataInicioEstimada() == null) {
            throw new BusinessException("A data de início estimada é obrigatória quando o início não é assim que aprovado");
        }

        if (request.isSinalAtivo()) {
            boolean percentualValido = request.getPercentualSinal() != null
                    && request.getPercentualSinal().compareTo(BigDecimal.ZERO) > 0;
            boolean valorValido = request.getValorSinal() != null
                    && request.getValorSinal().compareTo(BigDecimal.ZERO) > 0;
            if (!percentualValido && !valorValido) {
                throw new BusinessException(
                        "Quando o sinal está ativo, o percentual ou o valor do sinal deve ser maior que zero");
            }
        }
    }

    /**
     * RN-NOVA-12 (V0.18.0, DT-NOVA-4) — "Sinal até" só existe com sinal ativo e não pode ser anterior a hoje; editar
     * um orçamento cujo "Sinal até" já passou mantém o valor gravado sem bloquear.
     */
    private void validarSinalAte(OrcamentoRequest request, LocalDate sinalAteGravado) {
        LocalDate sinalAte = request.getSinalAte();
        if (sinalAte == null) {
            return;
        }
        if (!request.isSinalAtivo()) {
            throw new BusinessException("A data do sinal só vale quando o sinal está ativo");
        }
        if (sinalAte.isBefore(LocalDate.now(clock)) && !sinalAte.equals(sinalAteGravado)) {
            throw BusinessException.noCampo("sinalAte", "A data do sinal não pode ser anterior a hoje");
        }
    }

    private TipoDesconto parseTipoDesconto(String tipoDesconto) {
        if (tipoDesconto == null || tipoDesconto.isBlank()) {
            return TipoDesconto.PERCENTUAL;
        }
        try {
            return TipoDesconto.valueOf(tipoDesconto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Tipo de desconto inválido: " + tipoDesconto);
        }
    }

    /**
     * RN-NOVA-8 (V0.8.2) — bloqueia desconto negativo e desconto (percentual ou em valor) que
     * excede o subtotal do orçamento, em vez de aplicar piso zero silencioso em {@link #calcularTotal}.
     */
    private void validarDesconto(BigDecimal subtotal, TipoDesconto tipoDesconto, BigDecimal descontoValor) {
        BigDecimal desconto = descontoValor != null ? descontoValor : BigDecimal.ZERO;
        if (desconto.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("O desconto não pode ser negativo");
        }
        BigDecimal descontoEmValor = tipoDesconto == TipoDesconto.PERCENTUAL
                ? subtotal.multiply(desconto).divide(CEM, 6, RoundingMode.HALF_UP)
                : desconto;
        if (descontoEmValor.compareTo(subtotal) > 0) {
            throw new BusinessException("O desconto não pode ser maior que o subtotal do orçamento");
        }
    }

    private BigDecimal calcularTotal(BigDecimal subtotal, TipoDesconto tipoDesconto, BigDecimal descontoValor) {
        BigDecimal desconto = descontoValor != null ? descontoValor : BigDecimal.ZERO;
        BigDecimal total;
        if (tipoDesconto == TipoDesconto.PERCENTUAL) {
            BigDecimal fator = BigDecimal.ONE.subtract(desconto.divide(CEM, 6, RoundingMode.HALF_UP));
            total = subtotal.multiply(fator);
        } else {
            total = subtotal.subtract(desconto);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularValorSinal(BigDecimal total, OrcamentoRequest request) {
        BigDecimal valor = request.getPercentualSinal() != null
                ? total.multiply(request.getPercentualSinal()).divide(CEM, 2, RoundingMode.HALF_UP)
                : request.getValorSinal();
        // V0.19.0 (#696, RN-NOVA-39) — sinal de até 100% do total é aceito; acima é recusado
        if (valor != null && total != null && valor.compareTo(total) > 0) {
            throw new BusinessException("O sinal não pode ser maior que o total do orçamento.");
        }
        return valor;
    }

    /** RN-NOVA-1 (V0.8.2) e RN-NOVA-58 — resultado do cálculo de multa: parte a receber + valor devolvido (mini-estorno). */
    private record ResultadoMulta(BigDecimal valorMulta, BigDecimal valorDevolvido) {
    }

    /** RN-NOVA-58 — multa já resolvida: valor total (R$, referência) e percentual equivalente (2 casas). */
    private record MultaInformada(BigDecimal bruta, BigDecimal percentual) {
    }

    private static boolean aceitaMulta(StatusOrcamento status) {
        return status == StatusOrcamento.SINAL_PAGO || status == StatusOrcamento.EM_PRODUCAO
                || status == StatusOrcamento.PAGO || status == StatusOrcamento.ENTREGUE
                || status == StatusOrcamento.FINALIZADO;
    }

    /**
     * RN-NOVA-58 (altera RN-NOVA-50) — "com multa" exige exatamente um entre valor (R$) e percentual; o outro é
     * calculado (2 casas, meio para cima). O valor em R$ é a referência: percentual que resulta em menos de
     * R$ 0,01 é BLOQUEIO; valor em R$ que dá menos de 0,01% é aceito e grava 0,00%. Retorna {@code null} para "sem multa".
     */
    private MultaInformada resolverMulta(AvancaStatusRequest request, BigDecimal totalOrcamento) {
        BigDecimal valor = request.getValorMulta();
        BigDecimal percentual = request.getPercentualMulta();
        // Compatibilidade: sem "comMulta", percentual 0 (legado do toggle "Não") equivale a "sem multa"; o DTO já recusa 0 na API.
        boolean percentualZeroLegado = request.getComMulta() == null && valor == null
                && percentual != null && percentual.signum() == 0;
        boolean comMulta = request.getComMulta() != null ? request.getComMulta()
                : !percentualZeroLegado && (valor != null || percentual != null);
        if (!comMulta) {
            return null;
        }
        if ((valor == null) == (percentual == null)) {
            throw new BusinessException("Informe a multa em valor ou em percentual, não os dois.");
        }
        BigDecimal total = totalOrcamento == null ? BigDecimal.ZERO : totalOrcamento;
        BigDecimal umCentavo = new BigDecimal("0.01");
        if (percentual != null) {
            if (percentual.compareTo(umCentavo) < 0) {
                throw new BusinessException("Informe uma multa maior que zero ou escolha cancelar sem multa.");
            }
            if (percentual.stripTrailingZeros().scale() > 2) {
                throw new BusinessException("A multa deve ter no máximo duas casas decimais.");
            }
            if (percentual.compareTo(CEM) > 0) {
                throw new BusinessException("A multa não pode ser maior que o total do orçamento.");
            }
            BigDecimal bruta = total.multiply(percentual).divide(CEM, 2, RoundingMode.HALF_UP);
            if (bruta.compareTo(umCentavo) < 0) {
                throw new BusinessException("A multa resulta em menos de R$ 0,01.");
            }
            return new MultaInformada(bruta, percentual.setScale(2, RoundingMode.HALF_UP));
        }
        if (valor.compareTo(umCentavo) < 0) {
            throw new BusinessException("Informe uma multa maior que zero ou escolha cancelar sem multa.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new BusinessException("A multa deve ter no máximo duas casas decimais.");
        }
        if (valor.compareTo(total) > 0) {
            throw new BusinessException("A multa não pode ser maior que o total do orçamento.");
        }
        BigDecimal bruta = valor.setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal pct = bruta.multiply(CEM).divide(total, 2, RoundingMode.HALF_UP);
        return new MultaInformada(bruta, pct);
    }

    /**
     * RN-NOVA-51/58 — grava a multa no orçamento e devolve a parte a receber (multa menos o recebido, piso zero) e
     * o valor a estornar (recebido menos a multa, piso zero; só quando {@code estorna}; {@code null} se não há).
     * Mantém o que o orçamento já gravava: {@code valorMulta} é a parte a receber.
     */
    private ResultadoMulta aplicarMulta(Orcamento orcamento, MultaInformada multa, BigDecimal recebido, boolean estorna) {
        BigDecimal aReceber = multa.bruta().subtract(recebido).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal diferenca = recebido.subtract(multa.bruta()).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal devolvido = estorna && diferenca.signum() > 0 ? diferenca : null;
        orcamento.setPercentualMulta(multa.percentual());
        orcamento.setValorMultaBruta(multa.bruta());
        orcamento.setValorMulta(aReceber);
        orcamento.setValorDevolvidoMulta(devolvido);
        return new ResultadoMulta(aReceber, devolvido);
    }

    private OrcamentoDetalheResponse montarDetalhe(Orcamento orcamento) {
        List<OrcamentoItem> itens = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        List<OrcamentoItemResponse> itensResponse = new ArrayList<>();
        for (OrcamentoItem item : itens) {
            List<OrcamentoItemCustomizacao> customizacoes =
                    orcamentoItemCustomizacaoRepository.findByOrcamentoItemId(item.getId());
            // V0.13.0 (#516, RN-NOVA-1) — item de Catálogo não tem mais "o produto vendido" único;
            // fichaTecnicaProduto (origem avulsa) e componentesCatalogo (origem Catálogo) são
            // mutuamente exclusivos, mesma XOR de item.getProduto()/item.getItemCatalogo().
            if (item.getItemCatalogo() != null) {
                List<OrcamentoItemComponente> componentes =
                        orcamentoItemComponenteRepository.findByOrcamentoItemId(item.getId());
                itensResponse.add(orcamentoMapper.toItemResponse(item, customizacoes, null, componentes));
            } else {
                List<FichaTecnicaItem> fichaTecnicaProduto =
                        fichaTecnicaItemRepository.findByProdutoId(item.getProduto().getId());
                itensResponse.add(orcamentoMapper.toItemResponse(item, customizacoes, fichaTecnicaProduto, null));
            }
        }
        OrcamentoDetalheResponse response = orcamentoMapper.toDetalheResponse(orcamento, itens);
        response.setItens(itensResponse);
        response.setProducoesVinculadas(montarVinculosProducao(orcamento.getId()));
        response.setParcelas(lancamentoFinanceiroService.parcelasDoOrcamento(orcamento.getId()));
        return response;
    }

    /**
     * RN-NOVA-41 (V0.18.0, #1168) — vínculos do orçamento com situação, datas e os produtos/quantidades de
     * cada produção, lidos de uma vez só (sem consulta por produção).
     */
    private List<OrcamentoProducaoResponse> montarVinculosProducao(UUID orcamentoId) {
        List<OrcamentoProducaoResponse> respostas = orcamentoProducaoRepository.findByOrcamentoId(orcamentoId).stream()
                .map(orcamentoMapper::toOrcamentoProducaoResponse)
                .toList();
        if (respostas.isEmpty()) {
            return respostas;
        }
        Map<UUID, List<OrcamentoProducaoResponse.ProdutoProducao>> porProducao = new LinkedHashMap<>();
        for (var pp : producaoProdutoRepository.findComProdutoByProducaoIdIn(
                respostas.stream().map(OrcamentoProducaoResponse::getProducaoId).toList())) {
            var item = new OrcamentoProducaoResponse.ProdutoProducao();
            item.setProdutoId(pp.getProduto().getId());
            item.setNomeProduto(pp.getProduto().getNome());
            item.setQuantidade(pp.getQuantidade());
            porProducao.computeIfAbsent(pp.getProducao().getId(), k -> new ArrayList<>()).add(item);
        }
        for (OrcamentoProducaoResponse r : respostas) {
            List<OrcamentoProducaoResponse.ProdutoProducao> produtos = porProducao.getOrDefault(r.getProducaoId(), List.of());
            r.setProdutos(produtos);
            // RN-NOVA-42 — quanto deste pedido há no lote e com quais outros pedidos ele divide a produção.
            var pedidos = producaoService.pedidosAtendidosDaProducao(r.getProducaoId());
            Set<String> outros = new LinkedHashSet<>();
            for (var pedido : pedidos) {
                if (pedido.getOrcamentoId().equals(orcamentoId)) {
                    produtos.stream().filter(p -> p.getProdutoId().equals(pedido.getProdutoId()))
                            .forEach(p -> p.setQuantidadePedido(pedido.getQuantidade()));
                } else {
                    outros.add(pedido.getIdentificadorOrcamento());
                }
            }
            r.setOutrosOrcamentos(new ArrayList<>(outros));
        }
        return respostas;
    }

    /** #161 — lockPorId serializa por usuario_id antes de ler o MAX(numero), evitando race condition. */
    private Integer proximoNumero(UUID usuarioId) {
        usuarioRepository.lockPorId(usuarioId);
        return orcamentoRepository.findTopByUsuarioIdOrderByNumeroDesc(usuarioId)
                .map(o -> o.getNumero() != null ? o.getNumero() + 1 : 1)
                .orElse(1);
    }

    /** RN-NOVA-38 — sem o passo Pagamento não há aprovação; valida sem gravar nada. */
    private PagamentoOrcamentoValidadoResponse validarPagamentoDaAprovacao(Orcamento orcamento, AvancaStatusRequest request, UUID usuarioId) {
        if (request.getPagamento() == null) {
            throw BusinessException.noCampo("pagamento", "Informe como será o pagamento para aprovar.");
        }
        return pagamentoValidador.validar(orcamento, request.getPagamento(), usuarioId);
    }

    /** RN-NOVA-38/10 — na transação da aprovação: grava o pagamento no orçamento e cria as parcelas, antes de mudar o status. */
    private void gravarPagamentoDaAprovacao(Orcamento orcamento, PagamentoOrcamentoValidadoResponse v, UUID usuarioId) {
        aplicarPagamento(orcamento, v);
        lancamentoFinanceiroService.gerarParcelasDoOrcamento(orcamento,
                new PagamentoDoOrcamento(v.total(), v.valorSinal(), v.sinalAte(), v.vencimentoSaldo()));
    }

    private void aplicarPagamento(Orcamento orcamento, PagamentoOrcamentoValidadoResponse v) {
        orcamento.setMetodoPagamento(pagamentoValidador.validarMetodo(v.metodoPagamento().id(), getUsuarioIdAutenticado()));
        orcamento.setSinalAtivo(v.temSinal());
        orcamento.setPercentualSinal(v.percentualSinal());
        orcamento.setValorSinal(v.valorSinal());
        orcamento.setSinalAte(v.sinalAte());
    }

    /**
     * V0.19.0 (#1174, RN-NOVA-41, CEN-NOVO-20/21) — "Alterar pagamento" depois de aprovado: só sem parcela Recebida; o sinal não
     * pode ser incluído se a aprovação foi sem sinal; removê-lo em AGUARDANDO_SINAL leva a EM_PRODUCAO. As parcelas Em aberto são refeitas.
     */
    public OrcamentoDetalheResponse alterarPagamento(UUID id, PagamentoOrcamentoRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));
        StatusOrcamento status = orcamento.getStatus();
        if (status == StatusOrcamento.RASCUNHO || status == StatusOrcamento.ENVIADO || status == StatusOrcamento.CANCELADO) {
            throw new BusinessException("O pagamento só pode ser alterado depois da aprovação, em um orçamento não cancelado.");
        }
        if (request == null) {
            throw BusinessException.noCampo("pagamento", "Informe como será o pagamento.");
        }
        if (status == StatusOrcamento.SINAL_PAGO || status == StatusOrcamento.PAGO || status == StatusOrcamento.ENTREGUE
                || lancamentoFinanceiroService.orcamentoTemParcelaRecebida(orcamento.getId())) {
            throw new BusinessException("Já há pagamento recebido; use o estorno para desfazer.");
        }
        PagamentoOrcamentoValidadoResponse v = pagamentoValidador.validar(orcamento, request, usuarioId);
        if (v.temSinal() && !Boolean.TRUE.equals(orcamento.getSinalAtivo())) {
            throw new BusinessException("O sinal é combinado na aprovação; esta já foi feita sem sinal.");
        }
        aplicarPagamento(orcamento, v);
        lancamentoFinanceiroService.gerarParcelasDoOrcamento(orcamento,
                new PagamentoDoOrcamento(v.total(), v.valorSinal(), v.sinalAte(), v.vencimentoSaldo()));
        if (status == StatusOrcamento.AGUARDANDO_SINAL && !v.temSinal()) {
            orcamento.setStatus(StatusOrcamento.EM_PRODUCAO);
        }
        return montarDetalhe(orcamentoRepository.save(orcamento));
    }

    /**
     * V0.19.0 (#1174, RN-NOVA-11) — "Recebi" na tela do Financeiro numa parcela de orçamento: executa a mesma transição do
     * orçamento (ORC-014 no Sinal; ORC-007 no Saldo/Total), que baixa a parcela. Fora do passo certo é BLOQUEIO.
     */
    public void receberParcela(OrcamentoDaParcela parcela, java.time.LocalDate dataBaixa, UUID metodoId) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(parcela.orcamentoId(), usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Parcela não encontrada."));
        AvancaStatusRequest pedido = new AvancaStatusRequest();
        pedido.setDataRecebimento(dataBaixa);
        if (parcela.papel() == PapelParcela.SINAL) {
            if (orcamento.getStatus() != StatusOrcamento.AGUARDANDO_SINAL) {
                throw new BusinessException("O sinal só pode ser recebido com o orçamento aguardando o sinal.");
            }
            pedido.setMetodoSinalRecebidoId(metodoId);
        } else {
            if (orcamento.getStatus() != StatusOrcamento.FINALIZADO) {
                throw new BusinessException("O saldo só pode ser recebido com o orçamento finalizado.");
            }
            pedido.setMetodoRecebidoId(metodoId);
        }
        avancarStatus(orcamento.getId(), pedido);
    }

    /**
     * V0.19.0 (#1185, RN-NOVA-38/39/42, UC-NOVO-4) — valida o passo Pagamento da aprovação de um orçamento ENVIADO da
     * própria empresa SEM gravar nada nem mudar o status (a gravação, as parcelas e o status são da #1174).
     */
    @Transactional(readOnly = true)
    public PagamentoOrcamentoValidadoResponse validarPagamento(UUID id, PagamentoOrcamentoRequest request) {
        UUID usuarioId = getUsuarioIdAutenticado();
        Orcamento orcamento = orcamentoRepository.findByIdAndUsuarioIdAndDeletedAtIsNull(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado"));
        if (orcamento.getStatus() != StatusOrcamento.ENVIADO) {
            throw new BusinessException("O pagamento só é informado ao aprovar um orçamento enviado.");
        }
        return pagamentoValidador.validar(orcamento, request, usuarioId);
    }

    private UUID getUsuarioIdAutenticado() {
        return getUsuarioAutenticado().getId();
    }

    private Usuario getUsuarioAutenticado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new BusinessException("Usuário autenticado não encontrado"));
    }

    /**
     * #575/RN-NOVA-26 (V0.15.0) — ao passar a contar como venda (PAGO → ENTREGUE), grava o custo de
     * material por unidade de cada item e customização. Só o que ainda não tem valor: gravado uma vez.
     */
    private void gravarCustoMaterial(Orcamento orcamento) {
        CustoMaterialService.Calculo calculo = custoMaterialService.novoCalculo();
        List<OrcamentoItem> itens = orcamentoItemRepository.findByOrcamentoId(orcamento.getId());
        if (itens.isEmpty()) {
            return;
        }
        List<UUID> ids = itens.stream().map(OrcamentoItem::getId).toList();
        Map<UUID, List<OrcamentoItemComponente>> componentes = orcamentoItemComponenteRepository.findByOrcamentoItemIdIn(ids)
                .stream().collect(Collectors.groupingBy(c -> c.getOrcamentoItem().getId()));
        for (OrcamentoItem item : itens) {
            if (item.getCustoMaterialUnitario() != null) {
                continue;
            }
            if (item.getItemCatalogo() != null) {
                List<OrcamentoItemComponente> doItem = componentes.getOrDefault(item.getId(), List.of());
                item.setCustoMaterialUnitario(doItem.isEmpty()
                        ? calculo.itemCatalogoAtual(item.getItemCatalogo())
                        : calculo.itemCatalogo(doItem.stream()
                                .map(c -> new CustoMaterialService.Componente(c.getInsumo(), c.getProdutoBase(), c.getQuantidade()))
                                .toList(), BigDecimal.valueOf(item.getQuantidade())));
            } else if (item.getProduto() != null) {
                item.setCustoMaterialUnitario(calculo.produto(item.getProduto()));
            }
        }
        orcamentoItemRepository.saveAll(itens);
        List<OrcamentoItemCustomizacao> customizacoes = orcamentoItemCustomizacaoRepository.findByOrcamentoItemIdIn(ids);
        customizacoes.stream().filter(c -> c.getCustoMaterialUnitario() == null && c.getProduto() != null)
                .forEach(c -> c.setCustoMaterialUnitario(calculo.produto(c.getProduto())));
        orcamentoItemCustomizacaoRepository.saveAll(customizacoes);
    }

}
