package com.praveen.community.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCommunityRequest {
    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 80)
    private String code;

    @Size(max = 100)
    private String city;

    @Size(max = 300)
    private String address;
}

