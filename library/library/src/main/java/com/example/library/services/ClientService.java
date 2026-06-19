package com.example.library.services;


import com.example.library.Model.dto.request.ClientRequest;
import com.example.library.Model.dto.response.ClientResponse;
import com.example.library.Model.entity.Client;
import com.example.library.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientResponse toResponse(Client client){
        return new ClientResponse(
                client.getClientId(),
                client.getClientName(),
                client.getEmail(),
                client.getPhoneNumber()
        );
    }

    public ClientResponse addClient(ClientRequest request){


        Client client = new Client(null, request.getName(),request.getEmail(),request.getPhoneNumber());

        return toResponse(clientRepository.save(client));

    }

    public ClientResponse updateClient(Long id , ClientResponse request){
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException( "Client not found with id: " +
                        id));

        if (request.getName() != null) {
            client.setClientName(request.getName());
        }
        if (request.getEmail() != null) {
            client.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            client.setPhoneNumber(request.getPhoneNumber());
        }

        return toResponse(clientRepository.save(client));
    }

    public ClientResponse viewClient(Long id){

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException( "Client not found with id: " +
                id));

        return toResponse(client);

    }

    public List<ClientResponse> viewAllClients() {
        List<ClientResponse> responses = new ArrayList<>();
        for (Client client : clientRepository.findAll()) {
            responses.add(toResponse(client));
        }
        return responses;
    }

    public void deleteClient(Long id){
        if(!clientRepository.existsById(id)){
            throw new RuntimeException("Client not found with id: " + id);
        }
        clientRepository.deleteById(id);
    }








}
