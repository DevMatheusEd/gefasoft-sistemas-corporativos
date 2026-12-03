package br.com.gefasoft.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="tb_industria")
public class MicroAgroIndustria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,length = 100)
    private String nome;
    @ManyToOne(optional = false)
    @JoinColumn(name = "proprietario_id", nullable = false)   // tem um dono
    private Proprietario proprietario;

    @OneToMany(mappedBy = "microAgroIndustria")
    private List<Funcionario> funcionarios;
}
