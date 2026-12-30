package com.onclass.capability.api;

import com.onclass.capability.api.dto.CapabilityPageResponse;
import com.onclass.capability.api.dto.CapabilityResponse;
import com.onclass.capability.api.dto.ErrorResponse;
import com.onclass.capability.api.dto.RegisterCapabilityRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class CapabilityRouter {

    public static final String CAPABILITIES_PATH = "/api/v1/capabilities";

    @Bean
    @RouterOperations({
            @RouterOperation(path = CAPABILITIES_PATH, method = RequestMethod.POST, operation = @Operation(
                    operationId = "registerCapability",
                    summary = "Registrar una capacidad",
                    description = "Solo para administradores. Agrupa entre 3 y 20 tecnologías existentes, sin repetir.",
                    tags = "Capacidades",
                    requestBody = @RequestBody(required = true,
                            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = RegisterCapabilityRequest.class))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Capacidad registrada",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = CapabilityResponse.class))),
                            @ApiResponse(responseCode = "400", description = "Datos inválidos o tecnologías inexistentes",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "403", description = "El usuario no es administrador",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "409", description = "El nombre ya está registrado",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Error interno",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "503", description = "No fue posible consultar las tecnologías",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class)))
                    })),
            @RouterOperation(path = CAPABILITIES_PATH, method = RequestMethod.GET, operation = @Operation(
                    operationId = "listCapabilities",
                    summary = "Listar capacidades",
                    description = "Solo para administradores. Devuelve una página con los nombres de las tecnologías.",
                    tags = "Capacidades",
                    parameters = {
                            @Parameter(name = CapabilityHandler.PAGE_PARAM, in = ParameterIn.QUERY,
                                    description = "Número de la página, desde 0",
                                    schema = @Schema(type = "integer", defaultValue = "0", minimum = "0")),
                            @Parameter(name = CapabilityHandler.SIZE_PARAM, in = ParameterIn.QUERY,
                                    description = "Capacidades por página",
                                    schema = @Schema(type = "integer", defaultValue = "10", minimum = "1",
                                            maximum = "20")),
                            @Parameter(name = CapabilityHandler.SORT_BY_PARAM, in = ParameterIn.QUERY,
                                    description = "Ordenar por nombre o por cantidad de tecnologías",
                                    schema = @Schema(type = "string", defaultValue = "name",
                                            allowableValues = {"name", "technologyCount"})),
                            @Parameter(name = CapabilityHandler.DIRECTION_PARAM, in = ParameterIn.QUERY,
                                    description = "Orden ascendente o descendente",
                                    schema = @Schema(type = "string", defaultValue = "asc",
                                            allowableValues = {"asc", "desc"}))
                    },
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Página de capacidades",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = CapabilityPageResponse.class))),
                            @ApiResponse(responseCode = "400", description = "Página, tamaño u orden inválido",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "403", description = "El usuario no es administrador",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Error interno",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "503", description = "No fue posible consultar las tecnologías",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class)))
                    }))
    })
    public RouterFunction<ServerResponse> capabilityRoutes(CapabilityHandler handler) {
        return RouterFunctions.route()
                .POST(CAPABILITIES_PATH, handler::register)
                .GET(CAPABILITIES_PATH, handler::list)
                .build();
    }
}
