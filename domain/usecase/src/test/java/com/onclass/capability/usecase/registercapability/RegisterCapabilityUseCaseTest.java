package com.onclass.capability.usecase.registercapability;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.gateways.CapabilityRepository;
import com.onclass.capability.model.exception.BusinessException;
import com.onclass.capability.model.technology.Technology;
import com.onclass.capability.model.technology.exception.TechnologiesUnavailableException;
import com.onclass.capability.model.technology.gateways.TechnologyGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Arrays;
import java.util.List;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterCapabilityUseCaseTest {

    private static final String NAME = "Backend";
    private static final String DESCRIPTION = "Desarrollo de servicios";
    private static final List<Long> TECHNOLOGY_IDS = List.of(1L, 2L, 3L);

    @Mock
    private CapabilityRepository capabilityRepository;

    @Mock
    private TechnologyGateway technologyGateway;

    @InjectMocks
    private RegisterCapabilityUseCase useCase;

    @Test
    @DisplayName("Registra la capacidad sin espacios en los extremos y devuelve el id generado")
    void shouldRegisterNormalizedCapability() {
        Capability saved = new Capability(1L, NAME, DESCRIPTION, TECHNOLOGY_IDS);
        when(capabilityRepository.existsByName(NAME)).thenReturn(Mono.just(false));
        when(technologyGateway.findByIds(TECHNOLOGY_IDS)).thenReturn(technologies(TECHNOLOGY_IDS));
        when(capabilityRepository.save(new Capability(null, NAME, DESCRIPTION, TECHNOLOGY_IDS)))
                .thenReturn(Mono.just(saved));

        StepVerifier.create(useCase.register("  Backend ", " Desarrollo de servicios  ", TECHNOLOGY_IDS))
                .expectNext(saved)
                .verifyComplete();
    }

    @Test
    @DisplayName("Acepta 20 tecnologías, un nombre de 50 caracteres y una descripción de 90")
    void shouldAcceptValuesAtLimit() {
        Capability capability = new Capability(null, "a".repeat(50), "b".repeat(90), idsUpTo(20));
        when(capabilityRepository.existsByName(capability.name())).thenReturn(Mono.just(false));
        when(technologyGateway.findByIds(capability.technologyIds()))
                .thenReturn(technologies(capability.technologyIds()));
        when(capabilityRepository.save(capability)).thenReturn(Mono.just(capability));

        StepVerifier.create(useCase.register(capability.name(), capability.description(),
                        capability.technologyIds()))
                .expectNext(capability)
                .verifyComplete();
    }

    @Test
    @DisplayName("Rechaza una capacidad sin tecnologías")
    void shouldRejectMissingTechnologies() {
        assertRejected(NAME, DESCRIPTION, null, "CAPABILITY_TECHNOLOGIES_BELOW_MINIMUM");
    }

    @Test
    @DisplayName("Rechaza 2 tecnologías")
    void shouldRejectTechnologiesBelowMinimum() {
        assertRejected(NAME, DESCRIPTION, idsUpTo(2), "CAPABILITY_TECHNOLOGIES_BELOW_MINIMUM");
    }

    @Test
    @DisplayName("Rechaza 21 tecnologías")
    void shouldRejectTechnologiesAboveMaximum() {
        assertRejected(NAME, DESCRIPTION, idsUpTo(21), "CAPABILITY_TECHNOLOGIES_ABOVE_MAXIMUM");
    }

    @Test
    @DisplayName("Rechaza tecnologías repetidas")
    void shouldRejectRepeatedTechnologies() {
        assertRejected(NAME, DESCRIPTION, List.of(1L, 2L, 3L, 2L), "CAPABILITY_TECHNOLOGIES_REPEATED");
    }

    @Test
    @DisplayName("Rechaza un id de tecnología nulo")
    void shouldRejectNullTechnologyId() {
        assertRejected(NAME, DESCRIPTION, Arrays.asList(1L, null, 3L), "CAPABILITY_TECHNOLOGY_ID_REQUIRED");
    }

    @Test
    @DisplayName("Rechaza tecnologías inexistentes, indica cuáles son y no guarda")
    void shouldRejectUnknownTechnologies() {
        List<Long> ids = List.of(1L, 98L, 3L, 99L);
        when(capabilityRepository.existsByName(NAME)).thenReturn(Mono.just(false));
        when(technologyGateway.findByIds(ids)).thenReturn(technologies(List.of(1L, 3L)));

        StepVerifier.create(useCase.register(NAME, DESCRIPTION, ids))
                .expectErrorSatisfies(error -> {
                    assertCode("TECHNOLOGIES_NOT_FOUND", error);
                    assertEquals("No existen las tecnologías con id: 98, 99", error.getMessage());
                })
                .verify();

        verify(capabilityRepository, never()).save(any());
    }

    @Test
    @DisplayName("No guarda si no se pueden consultar las tecnologías")
    void shouldNotSaveWhenTechnologiesAreUnavailable() {
        when(capabilityRepository.existsByName(NAME)).thenReturn(Mono.just(false));
        when(technologyGateway.findByIds(TECHNOLOGY_IDS))
                .thenReturn(Flux.error(new TechnologiesUnavailableException(new IllegalStateException())));

        StepVerifier.create(useCase.register(NAME, DESCRIPTION, TECHNOLOGY_IDS))
                .verifyError(TechnologiesUnavailableException.class);

        verify(capabilityRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechaza un nombre ya registrado sin consultar tecnologías ni guardar")
    void shouldRejectRepeatedName() {
        when(capabilityRepository.existsByName(NAME)).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.register(NAME, DESCRIPTION, TECHNOLOGY_IDS))
                .expectErrorSatisfies(error -> assertCode("CAPABILITY_ALREADY_EXISTS", error))
                .verify();

        verifyNoInteractions(technologyGateway);
        verify(capabilityRepository, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Rechaza un nombre ausente o vacío")
    void shouldRejectMissingName(String name) {
        assertRejected(name, DESCRIPTION, TECHNOLOGY_IDS, "CAPABILITY_NAME_REQUIRED");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Rechaza una descripción ausente o vacía")
    void shouldRejectMissingDescription(String description) {
        assertRejected(NAME, description, TECHNOLOGY_IDS, "CAPABILITY_DESCRIPTION_REQUIRED");
    }

    @Test
    @DisplayName("Rechaza un nombre de 51 caracteres")
    void shouldRejectNameOverLimit() {
        assertRejected("a".repeat(51), DESCRIPTION, TECHNOLOGY_IDS, "CAPABILITY_NAME_TOO_LONG");
    }

    @Test
    @DisplayName("Rechaza una descripción de 91 caracteres")
    void shouldRejectDescriptionOverLimit() {
        assertRejected(NAME, "a".repeat(91), TECHNOLOGY_IDS, "CAPABILITY_DESCRIPTION_TOO_LONG");
    }

    private void assertRejected(String name, String description, List<Long> technologyIds, String expectedCode) {
        StepVerifier.create(useCase.register(name, description, technologyIds))
                .expectErrorSatisfies(error -> assertCode(expectedCode, error))
                .verify();

        verifyNoInteractions(capabilityRepository, technologyGateway);
    }

    private static void assertCode(String expectedCode, Throwable error) {
        BusinessException exception = assertInstanceOf(BusinessException.class, error);
        assertEquals(expectedCode, exception.getCode());
    }

    private static List<Long> idsUpTo(int count) {
        return LongStream.rangeClosed(1, count).boxed().toList();
    }

    private static Flux<Technology> technologies(List<Long> ids) {
        return Flux.fromIterable(ids).map(id -> new Technology(id, "Tecnología " + id));
    }
}
