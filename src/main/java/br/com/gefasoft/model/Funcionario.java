package br.com.gefasoft.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_funcionario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;
    @Column(nullable = false)
    private String funcao;
    @Column(nullable = false)
    private Boolean ativo = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "micro_agroindustria_id", nullable = false)
    private MicroAgroIndustria microAgroIndustria;
}