package br.com.smartneighborhood.web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Pessoa da comunidade: morador, moderador ou administrador do bairro (RS-03). */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    /** Login do sistema (RS-02). Guardado sempre em minúsculas. */
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** Hash BCrypt da senha, nunca o texto puro. */
    @Column(nullable = false, length = 100)
    private String senha;

    @Column(length = 20)
    private String telefone;

    /** Obrigatório para MORADOR (mesma regra do usuarios-service da Sprint 07). */
    @Column(length = 150)
    private String endereco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Perfil perfil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConta status;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    public Usuario(String nome, String email, String senha, Perfil perfil, StatusConta status, LocalDateTime criadoEm) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfil = perfil;
        this.status = status;
        this.criadoEm = criadoEm;
    }

    public boolean isAtivo() {
        return status == StatusConta.ATIVA;
    }

    public boolean isAdmin() {
        return perfil == Perfil.ADMIN;
    }

    public boolean isMorador() {
        return perfil == Perfil.MORADOR;
    }

    /** ADMIN e MODERADOR publicam avisos e criam enquetes. */
    public boolean isGestor() {
        return perfil == Perfil.ADMIN || perfil == Perfil.MODERADOR;
    }
}
