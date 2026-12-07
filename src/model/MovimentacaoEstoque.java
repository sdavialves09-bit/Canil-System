package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class MovimentacaoEstoque {

    public static final String ENTRADA = "entrada";
    public static final String SAIDA = "saida";

    private Integer idMovimentacao;
    private Integer idInsumo;
    private Integer idCompra;
    private String tipo = ENTRADA;
    private BigDecimal quantidade;
    private LocalDateTime dataMovimentacao = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

    
    public String validar() {
        if (quantidade != null) {
            quantidade = quantidade.setScale(2, RoundingMode.HALF_UP);
        }

        String erro = Validacao.primeiro(
                Validacao.obrigatorioId(idInsumo, "O insumo"),
                Validacao.escolha(tipo, "O tipo", ENTRADA, SAIDA),
                Validacao.numero(quantidade, "A quantidade", true, false));
        if (erro == null && dataMovimentacao == null) {
            erro = "A data da movimentação é obrigatória.";
        }
        return erro;
    }

    public Integer getIdMovimentacao() { return idMovimentacao; }
    public void setIdMovimentacao(Integer idMovimentacao) { this.idMovimentacao = idMovimentacao; }

    public Integer getIdInsumo() { return idInsumo; }
    public void setIdInsumo(Integer idInsumo) { this.idInsumo = idInsumo; }

    public Integer getIdCompra() { return idCompra; }
    public void setIdCompra(Integer idCompra) { this.idCompra = idCompra; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }

    public LocalDateTime getDataMovimentacao() { return dataMovimentacao; }
    public void setDataMovimentacao(LocalDateTime dataMovimentacao) { this.dataMovimentacao = dataMovimentacao; }
}
