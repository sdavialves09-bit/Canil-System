package model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


public class Ocorrencia {

    private Integer idOcorrencia;
    private Integer idVenda;
    private Integer idCompra;
    private Integer idEntrega;
    private String descricao;
    private LocalDateTime dataOcorrencia = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

   
    public String validar() {
        descricao = Validacao.aparar(descricao);

        String erro = Validacao.obrigatorio(descricao, "A descrição", 5000);
        if (erro == null && idVenda == null && idCompra == null && idEntrega == null) {
            erro = "Escolha a venda, a compra ou a entrega da ocorrência.";
        }
        if (erro == null && dataOcorrencia == null) {
            erro = "A data da ocorrência é obrigatória.";
        }
        return erro;
    }

    public Integer getIdOcorrencia() { return idOcorrencia; }
    public void setIdOcorrencia(Integer idOcorrencia) { this.idOcorrencia = idOcorrencia; }

    public Integer getIdVenda() { return idVenda; }
    public void setIdVenda(Integer idVenda) { this.idVenda = idVenda; }

    public Integer getIdCompra() { return idCompra; }
    public void setIdCompra(Integer idCompra) { this.idCompra = idCompra; }

    public Integer getIdEntrega() { return idEntrega; }
    public void setIdEntrega(Integer idEntrega) { this.idEntrega = idEntrega; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getDataOcorrencia() { return dataOcorrencia; }
    public void setDataOcorrencia(LocalDateTime dataOcorrencia) { this.dataOcorrencia = dataOcorrencia; }
}
