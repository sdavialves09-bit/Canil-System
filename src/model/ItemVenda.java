package model;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class ItemVenda {

    public static final String TIPO_CACHORRO = "cachorro";
    public static final String TIPO_ENTREGA = "entrega";

    private Integer idItemVenda;
    private Integer idVenda;
    private String tipoItem = TIPO_CACHORRO;
    private Integer idCachorro;
    private Integer idEntrega;
    private BigDecimal valorUnitario;

  
    public String validar() {
        if (valorUnitario != null) {
            valorUnitario = valorUnitario.setScale(2, RoundingMode.HALF_UP);
        }

        String erro = Validacao.primeiro(
                Validacao.obrigatorioId(idVenda, "A venda"),
                Validacao.escolha(tipoItem, "O tipo do item", TIPO_CACHORRO, TIPO_ENTREGA),
                Validacao.numero(valorUnitario, "O valor unitário", true, true));

        if (erro == null && TIPO_CACHORRO.equals(tipoItem) && (idCachorro == null || idEntrega != null)) {
            erro = "Item do tipo cachorro deve ter só o cachorro escolhido (entrega em \"(nenhum)\").";
        }
        if (erro == null && TIPO_ENTREGA.equals(tipoItem) && (idEntrega == null || idCachorro != null)) {
            erro = "Item do tipo entrega deve ter só a entrega escolhida (cachorro em \"(nenhum)\").";
        }
        return erro;
    }

    public Integer getIdItemVenda() { return idItemVenda; }
    public void setIdItemVenda(Integer idItemVenda) { this.idItemVenda = idItemVenda; }

    public Integer getIdVenda() { return idVenda; }
    public void setIdVenda(Integer idVenda) { this.idVenda = idVenda; }

    public String getTipoItem() { return tipoItem; }
    public void setTipoItem(String tipoItem) { this.tipoItem = tipoItem; }

    public Integer getIdCachorro() { return idCachorro; }
    public void setIdCachorro(Integer idCachorro) { this.idCachorro = idCachorro; }

    public Integer getIdEntrega() { return idEntrega; }
    public void setIdEntrega(Integer idEntrega) { this.idEntrega = idEntrega; }

    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
}
