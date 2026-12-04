package com.alves_dev.sos.repository;

import com.alves_dev.sos.model.Client;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.List;

public interface ClientRepository extends MongoRepository<Client, String> {
    Optional<Client> findByApiKeyHash(String apiKeyHash);
    Optional<Client> findByClientId(String clientId);
    List<Client> findAllByOrderByCreatedAtDesc();
    boolean existsByClientId(String clientId);
}
