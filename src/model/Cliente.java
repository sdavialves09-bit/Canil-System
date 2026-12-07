package model;

public class Cliente {

    private Integer idCliente;
    private String nome;
    private String cpf;
    private String telefone;
    private String cep;
    private String logradouro;
    private String numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private String uf;

    public Cliente() {
    }


    public String validar() {
        nome = aparar(nome);
        cpf = digitos(cpf);
        telefone = aparar(telefone);
        cep = digitos(cep);
        logradouro = aparar(logradouro);
        numero = aparar(numero);
        complemento = aparar(complemento);
        bairro = aparar(bairro);
        cidade = aparar(cidade);
        uf = aparar(uf).toUpperCase();

        String erro = obrigatorio(nome, "O nome", 100);
        if (erro == null && cpf.length() != 11) {
            erro = "O CPF deve ter 11 dígitos.";
        }
        if (erro == null) {
            erro = obrigatorio(telefone, "O telefone", 15);
        }
        if (erro == null && cep.length() != 8) {
            erro = "O CEP deve ter 8 dígitos.";
        }
        if (erro == null) {
            erro = obrigatorio(logradouro, "O logradouro", 100);
        }
        if (erro == null) {
            erro = obrigatorio(numero, "O número", 10);
        }
        if (erro == null && complemento.length() > 50) {
            erro = "O complemento pode ter no máximo 50 caracteres.";
        }
        if (erro == null) {
            erro = obrigatorio(bairro, "O bairro", 60);
        }
        if (erro == null) {
            erro = obrigatorio(cidade, "A cidade", 60);
        }
        if (erro == null && !uf.matches("[A-Z]{2}")) {
            erro = "A UF deve ter 2 letras.";
        }

        if (complemento.isEmpty()) {
            complemento = null; 
        }
        return erro;
    }

    private static String obrigatorio(String valor, String campo, int max) {
        if (valor.isEmpty()) {
            return campo + " é obrigatório.";
        }
        if (valor.length() > max) {
            return campo + " pode ter no máximo " + max + " caracteres.";
        }
        return null;
    }

    private static String aparar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private static String digitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }

    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
}
