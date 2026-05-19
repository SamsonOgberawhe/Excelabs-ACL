package com.excelabs.keycloak.service.payloads.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KeyCloakCredential {
   private String type;
   private String value;
   private boolean temporary;
}
