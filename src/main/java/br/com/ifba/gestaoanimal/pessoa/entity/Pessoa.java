/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.gestaoanimal.pessoa.entity;

import br.com.ifba.gestaoanimal.enums.StatusVoluntarioEnum;
import br.com.ifba.gestaoanimal.infrastructure.entity.PersistenceEntity;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

/**
 *
 * @author m
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@EqualsAndHashCode(callSuper = true)
@Table(name = "pessoa")
public class Pessoa extends PersistenceEntity {

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "cpf", nullable = false, unique = true)
    private String cpf;

    @Column(name = "email")
    private String email;

    @Column(name = "telefone")
    private String telefone;

    // Endereço separado em partes (antes era um texto só, na coluna "endereco")
    @Column(name = "rua")
    private String rua;

    @Column(name = "numero", length = 10)
    private String numero;

    @Column(name = "bairro")
    private String bairro;

    @Column(name = "cidade")
    private String cidade;

    @Column(name = "estado", length = 2)
    private String estado;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @CreationTimestamp
   @Column(name = "data_cadastro", nullable = false, updatable = false)
   private LocalDate dataCadastro;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status_voluntario")
    private StatusVoluntarioEnum statusVoluntario;
    
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    // Ignorado no JSON para evitar recursão infinita (Pessoa -> Usuario -> Pessoa -> ...)
    @JsonIgnore
    @OneToOne(mappedBy = "pessoa")
    private Usuario usuario;
}
