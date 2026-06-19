package com.example.library.controller;


import com.example.library.Model.dto.request.ClientRequest;
import com.example.library.Model.dto.response.ClientResponse;
import com.example.library.services.ClientService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/client")
@RequiredArgsConstructor
@Tag(name = "Borrowers", description = "Manage borrowers")

public class ClientController {

    private final ClientService clientService;

    @PostMapping
    public ResponseEntity<ClientResponse> addClient(@Valid @RequestBody ClientRequest request){
        return ResponseEntity.ok(clientService.addClient(request));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> viewClient(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.viewClient(id));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<ClientResponse> updateClient(@PathVariable Long id ,  ClientResponse request){
        return ResponseEntity.ok(clientService.updateClient(id,request));
    }
    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients(){
        return ResponseEntity.ok(clientService.viewAllClients());

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        clientService.deleteClient(id);

        return ResponseEntity.noContent().build();
    }
}
