package tn.esprit.tpfoyer.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer.domain.Client;
import tn.esprit.tpfoyer.repository.IClientRepository;
import tn.esprit.tpfoyer.service.IClientService;
import tn.esprit.tpfoyer.web.dto.ClientRequest;
import tn.esprit.tpfoyer.web.dto.ClientResponse;
import tn.esprit.tpfoyer.web.dto.TopClientResponse;
import tn.esprit.tpfoyer.web.mapper.ClientMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl extends AbstractCrudService<Client, ClientRequest, ClientResponse>
        implements IClientService {

    private final IClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    protected JpaRepository<Client, Long> repository() {
        return clientRepository;
    }

    @Override
    protected ClientMapper mapper() {
        return clientMapper;
    }

    @Override
    protected String entityName() {
        return "Client";
    }

    @Override
    protected void validate(Client client) {
        if (client.getNom() == null || client.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        if (client.getEmail() == null || client.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email du client est obligatoire");
        }
    }

    @Override
    protected void copyMutableFields(Client existing, Client updates) {
        existing.setNom(updates.getNom());
        existing.setPrenom(updates.getPrenom());
        existing.setEmail(updates.getEmail());
        existing.setTelephone(updates.getTelephone());
        existing.setNumPermis(updates.getNumPermis());
        existing.setDateInscription(updates.getDateInscription());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientResponse> findTop5ClientsParReservations() {
        return clientRepository.findClientsClassesParReservations(PageRequest.of(0, 5)).stream()
                .map(projection -> new TopClientResponse(
                        projection.getIdClient(),
                        projection.getNom(),
                        projection.getPrenom(),
                        projection.getNombreReservations()))
                .toList();
    }
}
