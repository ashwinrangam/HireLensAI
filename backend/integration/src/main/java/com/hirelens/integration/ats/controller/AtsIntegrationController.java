package com.hirelens.integration.ats.controller;

import com.hirelens.common.model.ApiResponse;
import com.hirelens.integration.ats.dto.AtsConnectionResponse;
import com.hirelens.integration.ats.dto.ConnectAtsRequest;
import com.hirelens.integration.ats.service.AtsConnectionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/integrations/ats")
public class AtsIntegrationController {

    private final AtsConnectionService connectionService;

    public AtsIntegrationController(AtsConnectionService connectionService) {
        this.connectionService = connectionService;
    }

    @PostMapping("/connect")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AtsConnectionResponse> connect(@Valid @RequestBody ConnectAtsRequest request) {
        return ApiResponse.ok(connectionService.connect(request));
    }

    @GetMapping
    public ApiResponse<List<AtsConnectionResponse>> listConnections() {
        return ApiResponse.ok(connectionService.listConnections());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disconnect(@PathVariable Long id) {
        connectionService.disconnect(id);
    }
}
