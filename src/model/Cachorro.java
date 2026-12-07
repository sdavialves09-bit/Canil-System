package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Cachorro {

    public static final String DISPONIVEL = "disponivel";
    public static final String VENDIDO = "vendido";
    public static final String EM_TREINAMENTO = "em_treinamento";

    private Integer idCachorro;
    private String nome;
    private String raca;
    private LocalDate dataNascimento;
    private String linhagemPedigree;
    private BigDecimal custoAquisicao;
    private String status = DISPONIVEL;

  
    public String validar() {
        nome = Validacao.aparar(nome);
        raca = Validacao.aparar(raca);
        linhagemPedigree = Validacao.aparar(linhagemPedigree);
        if (custoAquisicao != null) {
            custoAquisicao = custoAquisicao.setScale(2, RoundingMode.HALF_UP);
        }

        String erro = Validacao.primeiro(
                Validacao.opcional(nome, "O nome", 50),
                Validacao.obrigatorio(raca, "A raça", 50),
                Validacao.opcional(linhagemPedigree, "A linhagem", 100),
                Validacao.numero(custoAquisicao, "O custo de aquisição", false, true),
                Validacao.escolha(status, "O status", DISPONIVEL, VENDIDO, EM_TREINAMENTO));
        if (erro == null && dataNascimento == null) {
            erro = "A data de nascimento é obrigatória.";
        }
        if (erro == null && dataNascimento.isAfter(LocalDate.now())) {
            erro = "A data de nascimento não pode ser futura.";
        }

        // campos opcionais vazios viram null no banco
        if (nome.isEmpty()) {
            nome = null;
        }
        if (linhagemPedigree.isEmpty()) {
            linhagemPedigree = null;
        }
        return erro;
    }

    public Integer getIdCachorro() { 
    	return idCachorro; 
    	}
    public void setIdCachorro(Integer idCachorro) { 
    	this.idCachorro = idCachorro; 
    	}

    public String getNome() { 
    	return nome; 
    	}
    public void setNome(String nome) {
    	this.nome = nome; 
    	}

    public String getRaca() {
    	return raca; 
    	}
    public void setRaca(String raca) {
    	this.raca = raca; 
    	}

    public LocalDate getDataNascimento() { 
    	return dataNascimento; 
    	}
    public void setDataNascimento(LocalDate dataNascimento) {
    	this.dataNascimento = dataNascimento; 
    	}

    public String getLinhagemPedigree() { 
    	return linhagemPedigree; 
    	}
    public void setLinhagemPedigree(String linhagemPedigree) {
    	this.linhagemPedigree = linhagemPedigree; 
    	}

    public BigDecimal getCustoAquisicao() {
    	return custoAquisicao; 
    	}
    public void setCustoAquisicao(BigDecimal custoAquisicao) { 
    	this.custoAquisicao = custoAquisicao; 
    	}

    public String getStatus() {
    	return status;
    	}
    public void setStatus(String status) {
    	this.status = status; 
    	}
}
