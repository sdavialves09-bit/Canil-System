package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Entrega {

    public static final String PENDENTE = "pendente";
    public static final String EM_ROTA = "em_rota";
    public static final String ENTREGUE = "entregue";

    private Integer idEntrega;
    private Integer idVenda;
    private String enderecoEntrega;
    private LocalDate dataEntrega = LocalDate.now();
    private BigDecimal custoTransporte = BigDecimal.ZERO;
    private String status = PENDENTE;

   
    public String validar() {
        enderecoEntrega = Validacao.aparar(enderecoEntrega);
        if (custoTransporte == null) {
            custoTransporte = BigDecimal.ZERO; 
        }
        custoTransporte = custoTransporte.setScale(2, RoundingMode.HALF_UP);

        String erro = Validacao.primeiro(
                Validacao.obrigatorioId(idVenda, "A venda"),
                Validacao.obrigatorio(enderecoEntrega, "O endereço de entrega", 250),
                Validacao.numero(custoTransporte, "O custo de transporte", true, true),
                Validacao.escolha(status, "O status", PENDENTE, EM_ROTA, ENTREGUE));
        if (erro == null && dataEntrega == null) {
            erro = "A data de entrega é obrigatória.";
        }
        return erro;
    }

    public Integer getIdEntrega() { return idEntrega; }
    public void setIdEntrega(Integer idEntrega) { this.idEntrega = idEntrega; }

    public Integer getIdVenda() { return idVenda; }
    public void setIdVenda(Integer idVenda) { this.idVenda = idVenda; }

    public String getEnderecoEntrega() { return enderecoEntrega; }
    public void setEnderecoEntrega(String enderecoEntrega) { this.enderecoEntrega = enderecoEntrega; }

    public LocalDate getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(LocalDate dataEntrega) { this.dataEntrega = dataEntrega; }

    public BigDecimal getCustoTransporte() { return custoTransporte; }
    public void setCustoTransporte(BigDecimal custoTransporte) { this.custoTransporte = custoTransporte; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
