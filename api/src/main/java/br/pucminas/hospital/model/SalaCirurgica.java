package br.pucminas.hospital.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
@Entity
public class SalaCirurgica {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Column(unique=true, nullable=false) private String nome;
 private boolean ativa=true;
 public Long getId(){return id;}
 public String getNome(){return nome;}
 public void setNome(String nome){this.nome=nome;}
 public boolean isAtiva(){return ativa;}
 public void setAtiva(boolean ativa){this.ativa=ativa;}
}
