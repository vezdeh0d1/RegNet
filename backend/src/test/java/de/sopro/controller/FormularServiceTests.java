package de.sopro.controller;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import de.sopro.FormularService;
import de.sopro.model.entity.Formular;
import de.sopro.repository.*;

@ExtendWith(MockitoExtension.class)
class FormularServiceTest {

    @Mock
    private FormularRepository formRepo;
    @Mock
    private ZahlenfeldRepository zahlRepo;
    @Mock
    private TextfeldRepository textRepo;
    @Mock
    private ButtonRepository buttRepo;
    @Mock
    private DatumfeldRepository datumRepo;

    @InjectMocks
    private FormularService formularService;

    @Test
    void testGetAlleFormulare() {
        Formular f1 = mock(Formular.class);
        Formular f2 = mock(Formular.class);
        when(formRepo.findAll()).thenReturn(List.of(f1, f2));
        List<Formular> response = formularService.getAlleFormulare();
        assertEquals(2, response.size());
    }

    @Test
    void testGetFormularByName_found() {
        Formular f = mock(Formular.class);
        when(formRepo.findByName("Test")).thenReturn(Optional.of(f));
        Formular response = formularService.getFormularByName("Test");
        assertEquals(f, response);
    }

    @Test
    void testGetFormularByName_notFound() {
        when(formRepo.findByName("Test")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> formularService.getFormularByName("Test"));
    }

    @Test
    void testGetFormularById_found() {
        Formular f = mock(Formular.class);
        when(formRepo.findById(1)).thenReturn(Optional.of(f));
        Formular response = formularService.getFormularById(1);
        assertEquals(f, response);
    }

    @Test
    void testGetFormularById_notFound() {
        when(formRepo.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> formularService.getFormularById(1));
    }

}