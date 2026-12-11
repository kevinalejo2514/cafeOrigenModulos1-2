package com.rutaorigen.quindio.m01inicio.repository;

import com.rutaorigen.quindio.m01inicio.entity.TokenRevocado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRevocadoRepository extends JpaRepository<TokenRevocado, Long> {

    boolean existsByTokenHash(String tokenHash);
}
