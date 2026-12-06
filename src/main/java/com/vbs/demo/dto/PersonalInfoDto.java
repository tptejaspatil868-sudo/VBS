package com.vbs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonalInfoDto {

    private int id;
    private String username;
    private String name;
    private String email;
    private String role;
    private double balance;
}