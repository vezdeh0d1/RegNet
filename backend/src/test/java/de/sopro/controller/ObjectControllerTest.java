package de.sopro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.beans.Transient;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import de.sopro.model.JsonUtil;
import de.sopro.model.entity.Account;
import de.sopro.model.entity.Objekt;
import de.sopro.model.entity.User;
import de.sopro.repository.AccountRepository;
import de.sopro.repository.ObjektRepository;
import de.sopro.requests.ObjektDTO;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; 
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;


@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // Deaktiviert Sicherheitsfilter für Tests
public class ObjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ObjektRepository objRepo;

    @MockBean
    private AccountRepository accRepo;

    private ObjectMapper objectMapper;

    void setup() {
        objectMapper = new ObjectMapper();
    }

    @Test
    @WithMockUser(roles = "USER") // Um @PreAuthorize zu erfüllen
    public void testShowObjectsToUser_ShouldReturnUserAndGlobalObjects() throws Exception {
        // Setup
        User mockAccount = new User("Maxima", "Musterfrau", "email", "password", "Sesamstraße");
        mockAccount.setAccountID(3); 
        int userId = mockAccount.getAccountID();

        Objekt userObj = new Objekt(false, mockAccount, false, "Benutzerobjekt");
        Objekt globalObj = new Objekt(true, null, false, "Globales Objekt");

        when(accRepo.findByAccountID(userId)).thenReturn(mockAccount);
        when(objRepo.findByAccount(mockAccount)).thenReturn(List.of(userObj));
        when(objRepo.findByGlobal(true)).thenReturn(List.of(globalObj));

        List<String> expectedInhalte = List.of("Benutzerobjekt", "Globales Objekt");
        String expectedJson = JsonUtil.toJson(expectedInhalte);
        
        mockMvc.perform(get("/api/objects/{userID}", userId))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testShowObjectsToUser_ShouldReturnNoObjectsMessage() throws Exception {
        //Setup
        User mockAccount = new User("Maxima", "Musterfrau", "Sesamstraße", "email", "password");
        mockAccount.setAccountID(3);
        int userId = mockAccount.getAccountID();

        when(accRepo.findByAccountID(userId)).thenReturn(mockAccount);
        when(objRepo.findByAccount(mockAccount)).thenReturn(List.of());
        when(objRepo.findByGlobal(true)).thenReturn(List.of());

        mockMvc.perform(get("/api/objects/{userID}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("User sieht keine Objekte")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testShowObject_shouldReturnObject() throws Exception {
        //Setup
        User mockAccount = new User("Maxima", "Musterfrau", "Sesamstraße", "email", "password");
        Objekt userObj = new Objekt(false, mockAccount ,false, "Inhalt");
        userObj.setObjektID(42);
        int objectId = userObj.getObjektID();

        when(objRepo.findById(objectId)).thenReturn(Optional.of(userObj));

        mockMvc.perform(get("/api/object/{objectId}", objectId))
            .andExpect(status().isOk())
            .andExpect(content().string("Inhalt"));


    }

    @Test
    @WithMockUser(roles = "REPORTER")
    public void testShowObject_ObjectDoesNotExist() throws Exception {
        int objectId = 99;

        when(objRepo.findById(objectId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/object/{objectId}", objectId))
            .andExpect(status().isNotFound())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Objekt nicht vorhanden")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateObject_ShouldReturnObjectNotFound() throws Exception {
        int userID = 1, objectID = 100;
        when(objRepo.findById(objectID)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/object/{userID}/{objectID}", userID, objectID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"some\": \"json\"}"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Object 100 doesn't exist"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateObject_ShouldReturnWrongUser() throws Exception {
        int userID = 1, objectID = 100;
        Objekt existingObj = new Objekt();
        User creator = new User("Maxima", "Musterfrau", "Sesamstraße", "email", "password");
        creator.setAccountID(2); //Besitzer des Objekts ist jemand anderes
        existingObj.setAccount(creator);

        when(objRepo.findById(objectID)).thenReturn(Optional.of(existingObj));

        mockMvc.perform(put("/api/object/{userID}/{objectID}", userID, objectID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"some\": \"json\"}"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Wrong User"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateObject_ShouldReturnSuccess() throws Exception {
        int userID = 1, objectID = 100;
        Objekt oldObj = new Objekt();
        oldObj.setObjektID(objectID);
        oldObj.setInhalt("alt");

        User userAccount = new User("Maxima", "Musterfrau", "Sesamstraße", "email", "password");
        userAccount.setAccountID(userID);
        oldObj.setAccount(userAccount);

        when(objRepo.findById(objectID)).thenReturn(Optional.of(oldObj));
        when(accRepo.findByAccountID(userID)).thenReturn(userAccount);

        mockMvc.perform(put("/api/object/{userID}/{objectID}", userID, objectID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("neuer Inhalt"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Object 100 successfully changed to")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetRevisionForObject_ShouldReturnMessage() throws Exception {
        int objectId = 42;
        Objekt obj = new Objekt();
        obj.setObjektID(objectId);

        when(objRepo.findById(objectId)).thenReturn(Optional.of(obj));
        when(objRepo.findByRevision(obj)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/object/revision/{objectID}", objectId))
                .andExpect(status().isOk())
                .andExpect(content().string("Object 42 has no revisions"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetRevisionForObject_ShouldReturnJsonList() throws Exception {
        int objectId = 100;
        Objekt newest = new Objekt(); 
        newest.setObjektID(objectId);
        Objekt rev1 = new Objekt();
        rev1.setInhalt("Revision 1");
        rev1.setRevision(newest);
        Objekt rev2 = new Objekt(); 
        rev2.setInhalt("Revision 2");
        rev2.setRevision(rev1);

        when(objRepo.findById(objectId)).thenReturn(Optional.of(newest));
        when(objRepo.findByRevision(newest)).thenReturn(Optional.of(rev1));
        when(objRepo.findByRevision(rev1)).thenReturn(Optional.of(rev2));
        when(objRepo.findByRevision(rev2)).thenReturn(Optional.empty());

        List<String> expectedContent = List.of("Revision 1", "Revision 2");
        String expectedJson = JsonUtil.toJson(expectedContent);

        mockMvc.perform(get("/api/object/revision/{objectID}", objectId))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }
/*
    @Test
    @WithMockUser(username = "user1",roles = "USER")
    public void testAddObject_ShouldReturnSuccessMessage() throws Exception {
        // Setup
        int userId = 3;
        User mockAccount = new User("Maxima", "Musterfrau", "Sesamstraße", "email", "password");
        mockAccount.setAccountID(userId);

        String objektInhalt = "Testinhalt";
        Objekt gespeichertesObjekt = new Objekt(false, mockAccount, false, objektInhalt);
        gespeichertesObjekt.setObjektID(123);

        when(accRepo.findByAccountID(userId)).thenReturn(mockAccount);
        when(objRepo.save(any(Objekt.class))).thenReturn(gespeichertesObjekt);

        // Test Return 
        mockMvc.perform(post("/api/object/{userID}", userId)
                .contentType("application/json")
                .content("\"" + objektInhalt + "\""))
            .andDo(print()) // zeigt Request + Response in der Konsole
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Added Objekt")));

    }*/
/*
    @Test
    @WithMockUser(username = "user1", roles = "USER")
    public void testAddObject_ShouldHandleMissingAccount() throws Exception {
        // Setup
        int userId = 3;

        when(accRepo.findByAccountID(userId)).thenReturn(null); // Benutzer existiert nicht
        String objektInhalt = "Testinhalt";

        // Test Return
        mockMvc.perform(post("/api/object/{userID}", userId)
                .contentType("application/json")
                .content("\"" + objektInhalt + "\""))
            .andDo(print())
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Benutzer nicht vorhanden")));
    }
            */

    
    @Test
    void testAddObject_ValidValues() throws Exception {
        // Mock User
        User mockAccount = new User("Maxima", "Musterfrau", "Sesamstraße", "email", "password");
        mockAccount.setAccountID(3);
        when(accRepo.findByAccountID(3)).thenReturn(mockAccount);

        // DTO mit gültigen Werten
        ObjektDTO.TriggerDTO triggerDTO = new ObjektDTO.TriggerDTO(true, 2, 5);
        ObjektDTO.ZahlenfeldDTO zahlenfeldDTO = new ObjektDTO.ZahlenfeldDTO("Zahl1", triggerDTO, 3);
        ObjektDTO.TextfeldDTO textfeldDTO = new ObjektDTO.TextfeldDTO("Text1", triggerDTO, "abc");
        ObjektDTO objektDTO = new ObjektDTO(
                "Formular1",
                List.of(textfeldDTO),
                List.of(zahlenfeldDTO),
                List.of(),
                List.of()
        );

        
        String jsonContent = new ObjectMapper().writeValueAsString(objektDTO);

        mockMvc.perform(post("/api/object/3")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonContent))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Added Objekt")));

    }

}
