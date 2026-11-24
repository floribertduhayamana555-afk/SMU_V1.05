package com.smu.league.user.query.api.repository;

import com.smu.league.user.core.model.BlacklistedToken;
import org.springframework.data.r2dbc.repository.R2dbcRepository;   // ✅ R2DBC
import org.springframework.stereotype.Repository;

@Repository
public interface BlackListedTokenRepository extends R2dbcRepository<BlacklistedToken, String> {
    // Les méthodes CRUD (save, findById, delete, existsById, etc.) sont héritées.
    // Ajoutez ici les requêtes dérivées ou @Query si besoin.
}