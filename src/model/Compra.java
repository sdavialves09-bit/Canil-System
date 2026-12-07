package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Compra {

    public static final String VETERINARIO = "veterinario";
    public static final String RACAO_ESTOQUE = "racao_estoque";
    public static final String COMPRA_CACHORRO = "compra_cachorro";
    public static final String COMBUSTIVEL = "combustivel";

    private Integer idCompra;
    private Integer idFornecedor;
    private String categoria = VETERINARIO;
    private String descricao;
    private BigDecimal valor;
    private LocalDate dataCompra = LocalDate.now();
    
    public String validar() {
        descricao = Validacao.aparar(descricao);
        if (valor != null) {
            valor = valor.setScale(2, RoundingMode.HALF_UP);
        }

        String erro = Validacao.primeiro(
                Validacao.obrigatorioId(idFornecedor, "O fornecedor"),
                Validacao.escolha(categoria, "A categoria", VETERINARIO, RACAO_ESTOQUE, COMPRA_CACHORRO, COMBUSTIVEL),
                Validacao.opcional(descricao, "A descrição", 200),
                Validacao.numero(valor, "O valor", true, false));
        if (erro == null && dataCompra == null) {
            erro = "A data da compra é obrigatória.";
        }

        if (descricao.isEmpty()) {
            descricao = null;
        }
        return erro;
    }

    public Integer getIdCompra() { return idCompra; }
    public void setIdCompra(Integer idCompra) { this.idCompra = idCompra; }

    public Integer getIdFornecedor() { return idFornecedor; }
    public void setIdFornecedor(Integer idFornecedor) { this.idFornecedor = idFornecedor; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getDataCompra() { return dataCompra; }
    public void setDataCompra(LocalDate dataCompra) { this.dataCompra = dataCompra; }
}
