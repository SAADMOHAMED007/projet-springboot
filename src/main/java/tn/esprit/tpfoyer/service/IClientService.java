package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.web.dto.ClientRequest;
import tn.esprit.tpfoyer.web.dto.ClientResponse;
import tn.esprit.tpfoyer.web.dto.TopClientResponse;

import java.util.List;

public interface IClientService extends CrudService<ClientRequest, ClientResponse> {

    /**
     * Top 5 des clients par nombre de réservations.
     */
    List<TopClientResponse> findTop5ClientsParReservations();
}
