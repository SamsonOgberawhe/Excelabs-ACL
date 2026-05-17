package com.excelabs.keycloak.service.payloads.request;

import lombok.Data;

@Data
public class Credential {
   private String type;
   private String value;
   private boolean temporary;
}
