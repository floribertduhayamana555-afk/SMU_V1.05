package com.smu.league.operations.incident.query.api.repository;
import com.smu.league.operations.incident.core.model.Incident;
import com.smu.league.operations.operation.core.model.Operation;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface IncidentRepository extends R2dbcRepository<Incident, String> {
    @Query("SELECT * FROM incidents ORDER BY incident_code DESC")
    Flux<Incident> findByCodeDesc();
    Mono<Incident> findByIncidentCode(String incidentCode);
    Flux<Incident> findByIncidentNameContainingIgnoreCase(String incidentName);
}
