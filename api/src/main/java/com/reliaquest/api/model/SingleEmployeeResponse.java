package com.reliaquest.api.model;

import lombok.Data;

@Data
public class SingleEmployeeResponse {
    private String status;
    private Employee data;
}