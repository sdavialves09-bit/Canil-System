package model;

import java.math.BigDecimal;
import java.time.LocalDate;


public class LinhaRelatorio {

    private final Integer codigo;
    private final LocalDate data;
    private final String nome;     
    private final String detalhe;  
    private final BigDecimal valor;

    public LinhaRelatorio(Integer codigo, LocalDate data, String nome, String detalhe, BigDecimal valor) {
        this.codigo = codigo;
        this.data = data;
        this.nome = nome;
        this.detalhe = detalhe;
        this.valor = valor;
    }

    public Integer getCodigo() { return codigo; }
    public LocalDate getData() { return data; }
    public String getNome() { return nome; }
    public String getDetalhe() { return detalhe; }
    public BigDecimal getValor() { return valor; }
}
