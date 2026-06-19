package com.example.library.Model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor

public class ClientResponse {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
}
