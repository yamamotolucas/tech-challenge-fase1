package br.com.fiap.usermanager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_enderecos")
public class Endereco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cep;

    @Column(nullable = false)
    private String cidade;

    @Column(nullable = false)
    private String rua;

    @Column(nullable = false)
    private String numero;

    @Column(nullable = false)
    private String complemento;

    public Endereco() {}

    public Long getId() {return id;}

    public void setId(Long id) {this.id = id;}

    public String getCep() {return cep;}

    public void setCep(String cep) {this.cep = cep;}

    public String getCidade() {return cidade;}

    public void setCidade(String cidade) {this.cidade = cidade;}

    public String getRua() {return rua;}

    public void setRua(String rua) {this.rua = rua;}

    public String getNumero() {return numero;}

    public void setNumero(String numero) {this.numero = numero;}

    public String getComplemento() {return complemento;}

    public void setComplemento(String complemento) {this.complemento = complemento;}
}
