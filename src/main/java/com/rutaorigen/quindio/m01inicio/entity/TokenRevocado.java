package com.rutaorigen.quindio.m01inicio.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tokens_revocados")
public class TokenRevocado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    @Column(name = "fecha_revocacion", nullable = false, updatable = false)
    private LocalDateTime fechaRevocacion;

    public TokenRevocado() {
    }

    public TokenRevocado(String tokenHash, LocalDateTime expiraEn) {
        this.tokenHash = tokenHash;
        this.expiraEn = expiraEn;
    }

    @PrePersist
    protected void onCreate() {
        if (this.fechaRevocacion == null) {
            this.fechaRevocacion = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public String getTokenHash() { return tokenHash; }
    public LocalDateTime getExpiraEn() { return expiraEn; }
    public LocalDateTime getFechaRevocacion() { return fechaRevocacion; }
}
