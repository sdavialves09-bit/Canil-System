package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Insumo {

    public static final String RACAO = "racao";
    public static final String MEDICAMENTO = "medicamento";
    public static final String LIMPEZA = "limpeza";

    private Integer idInsumo;
    private String nome;
    private String tipo = RACAO;
    private String unidadeMedida;
    private BigDecimal quantidadeAtual = BigDecimal.ZERO;
    private BigDecimal quantidadeMinima;

   
    public String validar() {
        nome = Validacao.aparar(nome);
        unidadeMedida = Validacao.aparar(unidadeMedida);
        if (quantidadeAtual == null) {
            quantidadeAtual = BigDecimal.ZERO;
        }
        quantidadeAtual = quantidadeAtual.setScale(2, RoundingMode.HALF_UP);
        if (quantidadeMinima != null) {
            quantidadeMinima = quantidadeMinima.setScale(2, RoundingMode.HALF_UP);
        }

        return Validacao.primeiro(
                Validacao.obrigatorio(nome, "O nome", 80),
                Validacao.escolha(tipo, "O tipo", RACAO, MEDICAMENTO, LIMPEZA),
                Validacao.obrigatorio(unidadeMedida, "A unidade de medida", 10),
                Validacao.numero(quantidadeAtual, "A quantidade atual", true, true),
                Validacao.numero(quantidadeMinima, "A quantidade mínima", true, true));
    }

    public Integer getIdInsumo() { return idInsumo; }
    public void setIdInsumo(Integer idInsumo) { this.idInsumo = idInsumo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getUnidadeMedida() { return unidadeMedida; }
    public void setUnidadeMedida(String unidadeMedida) { this.unidadeMedida = unidadeMedida; }

    public BigDecimal getQuantidadeAtual() { return quantidadeAtual; }
    public void setQuantidadeAtual(BigDecimal quantidadeAtual) { this.quantidadeAtual = quantidadeAtual; }

    public BigDecimal getQuantidadeMinima() { return quantidadeMinima; }
    public void setQuantidadeMinima(BigDecimal quantidadeMinima) { this.quantidadeMinima = quantidadeMinima; }
}
