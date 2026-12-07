package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Venda {

    private Integer idVenda;
    private Integer idCliente;
    private LocalDate dataVenda = LocalDate.now();
    private BigDecimal valorTotal;
    private String formaPagamento;

  
    public String validar() {
        formaPagamento = Validacao.aparar(formaPagamento);
        if (valorTotal != null) {
            valorTotal = valorTotal.setScale(2, RoundingMode.HALF_UP);
        }

        String erro = Validacao.primeiro(
                Validacao.obrigatorioId(idCliente, "O cliente"),
                Validacao.numero(valorTotal, "O valor total", true, true),
                Validacao.obrigatorio(formaPagamento, "A forma de pagamento", 20));
        if (erro == null && dataVenda == null) {
            erro = "A data da venda é obrigatória.";
        }
        return erro;
    }

    public Integer getIdVenda() { return idVenda; }
    public void setIdVenda(Integer idVenda) { this.idVenda = idVenda; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public LocalDate getDataVenda() { return dataVenda; }
    public void setDataVenda(LocalDate dataVenda) { this.dataVenda = dataVenda; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
}
