package com.onclass.capability.usecase.listcapabilities;

import com.onclass.capability.model.capability.Capability;
import com.onclass.capability.model.capability.CapabilityDetail;
import com.onclass.capability.model.capability.gateways.CapabilityRepository;
import com.onclass.capability.model.capability.query.CapabilityQuery;
import com.onclass.capability.model.capability.query.CapabilitySort;
import com.onclass.capability.model.capability.query.SortDirection;
import com.onclass.capability.model.exception.BusinessException;
import com.onclass.capability.model.page.Page;
import com.onclass.capability.model.technology.Technology;
import com.onclass.capability.model.technology.exception.TechnologiesUnavailableException;
import com.onclass.capability.model.technology.gateways.TechnologyGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListCapabilitiesUseCaseTest {

    private static final CapabilityQuery DEFAULT_QUERY =
            new CapabilityQuery(0, 10, CapabilitySort.NAME, SortDirection.ASCENDING);
    private static final Technology JAVA = new Technology(1L, "Java");
    private static final Technology SPRING = new Technology(2L, "Spring");
    private static final Technology DOCKER = new Technology(3L, "Docker");
    private static final Technology REACT = new Technology(4L, "React");

    @Mock
    private CapabilityRepository capabilityRepository;

    @Mock
    private TechnologyGateway technologyGateway;

    @InjectMocks
    private ListCapabilitiesUseCase useCase;

    @Test
    @DisplayName("Conserva el orden de la página y pide una sola vez las tecnologías, sin ids repetidos")
    void shouldAddTechnologiesWithSingleCall() {
        Capability frontend = new Capability(8L, "Frontend", "Interfaces", List.of(4L, 1L, 3L));
        Capability backend = new Capability(7L, "Backend", "Servicios", List.of(1L, 2L, 3L));
        when(capabilityRepository.findPage(DEFAULT_QUERY))
                .thenReturn(Mono.just(new Page<>(List.of(frontend, backend), 0, 10, 2)));
        when(technologyGateway.findByIds(List.of(4L, 1L, 3L, 2L)))
                .thenReturn(Flux.just(JAVA, SPRING, DOCKER, REACT));

        StepVerifier.create(useCase.list(null, null, null, null))
                .expectNext(new Page<>(List.of(
                        new CapabilityDetail(8L, "Frontend", "Interfaces", List.of(REACT, JAVA, DOCKER)),
                        new CapabilityDetail(7L, "Backend", "Servicios", List.of(JAVA, SPRING, DOCKER))), 0, 10, 2))
                .verifyComplete();
    }

    @Test
    @DisplayName("Omite una tecnología que el otro servicio no devuelve")
    void shouldOmitMissingTechnology() {
        Capability backend = new Capability(7L, "Backend", "Servicios", List.of(1L, 2L, 3L));
        when(capabilityRepository.findPage(DEFAULT_QUERY))
                .thenReturn(Mono.just(new Page<>(List.of(backend), 0, 10, 1)));
        when(technologyGateway.findByIds(List.of(1L, 2L, 3L))).thenReturn(Flux.just(JAVA, DOCKER));

        StepVerifier.create(useCase.list(null, null, null, null))
                .expectNext(new Page<>(List.of(
                        new CapabilityDetail(7L, "Backend", "Servicios", List.of(JAVA, DOCKER))), 0, 10, 1))
                .verifyComplete();
    }

    @Test
    @DisplayName("No consulta tecnologías si la página está vacía y conserva el total")
    void shouldNotRequestTechnologiesForEmptyPage() {
        when(capabilityRepository.findPage(new CapabilityQuery(5, 10, CapabilitySort.NAME, SortDirection.ASCENDING)))
                .thenReturn(Mono.just(new Page<>(List.of(), 5, 10, 21)));

        StepVerifier.create(useCase.list(5, null, null, null))
                .expectNext(new Page<>(List.of(), 5, 10, 21))
                .verifyComplete();

        verifyNoInteractions(technologyGateway);
    }

    @Test
    @DisplayName("Falla si no se pueden consultar las tecnologías")
    void shouldFailWhenTechnologiesAreUnavailable() {
        Capability backend = new Capability(7L, "Backend", "Servicios", List.of(1L, 2L, 3L));
        when(capabilityRepository.findPage(DEFAULT_QUERY))
                .thenReturn(Mono.just(new Page<>(List.of(backend), 0, 10, 1)));
        when(technologyGateway.findByIds(List.of(1L, 2L, 3L)))
                .thenReturn(Flux.error(new TechnologiesUnavailableException(new IllegalStateException())));

        StepVerifier.create(useCase.list(null, null, null, null))
                .verifyError(TechnologiesUnavailableException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "name, asc, NAME, ASCENDING",
            "name, desc, NAME, DESCENDING",
            "technologyCount, asc, TECHNOLOGY_COUNT, ASCENDING",
            "technologyCount, desc, TECHNOLOGY_COUNT, DESCENDING"
    })
    @DisplayName("Ordena por nombre o por cantidad de tecnologías, ascendente o descendente")
    void shouldApplyRequestedSort(String sortBy, String direction, CapabilitySort sort,
                                  SortDirection sortDirection) {
        assertQueryAccepted(0, 10, sortBy, direction, new CapabilityQuery(0, 10, sort, sortDirection));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 20})
    @DisplayName("Acepta los tamaños de página 1 y 20")
    void shouldAcceptSizeAtLimits(int size) {
        assertQueryAccepted(0, size, null, null,
                new CapabilityQuery(0, size, CapabilitySort.NAME, SortDirection.ASCENDING));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 21})
    @DisplayName("Rechaza un tamaño de página fuera del rango de 1 a 20")
    void shouldRejectSizeOutOfRange(int size) {
        assertRejected(0, size, null, null, "CAPABILITY_PAGE_SIZE_OUT_OF_RANGE");
    }

    @Test
    @DisplayName("Rechaza una página negativa")
    void shouldRejectNegativePage() {
        assertRejected(-1, 10, null, null, "CAPABILITY_PAGE_NEGATIVE");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "description", "name; DROP TABLE capabilities"})
    @DisplayName("Rechaza un campo de orden no permitido")
    void shouldRejectInvalidSort(String sortBy) {
        assertRejected(0, 10, sortBy, null, "CAPABILITY_SORT_INVALID");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "up"})
    @DisplayName("Rechaza una dirección de orden no permitida")
    void shouldRejectInvalidDirection(String direction) {
        assertRejected(0, 10, null, direction, "CAPABILITY_SORT_DIRECTION_INVALID");
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 1", "10, 1", "11, 2", "20, 2", "21, 3"})
    @DisplayName("Calcula el total de páginas para un tamaño de 10")
    void shouldCalculateTotalPages(long totalElements, long expectedPages) {
        when(capabilityRepository.findPage(DEFAULT_QUERY))
                .thenReturn(Mono.just(new Page<>(List.of(), 0, 10, totalElements)));

        StepVerifier.create(useCase.list(null, null, null, null).map(Page::totalPages))
                .expectNext(expectedPages)
                .verifyComplete();
    }

    private void assertQueryAccepted(Integer page, Integer size, String sortBy, String direction,
                                     CapabilityQuery expectedQuery) {
        Page<Capability> emptyPage = new Page<>(List.of(), expectedQuery.page(), expectedQuery.size(), 0);
        when(capabilityRepository.findPage(expectedQuery)).thenReturn(Mono.just(emptyPage));

        StepVerifier.create(useCase.list(page, size, sortBy, direction))
                .expectNextCount(1)
                .verifyComplete();
    }

    private void assertRejected(Integer page, Integer size, String sortBy, String direction, String expectedCode) {
        StepVerifier.create(useCase.list(page, size, sortBy, direction))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(expectedCode, exception.getCode());
                })
                .verify();

        verifyNoInteractions(capabilityRepository, technologyGateway);
    }
}
