package uk.gov.companieshouse.transactions.web.controller.voluntary;

import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import uk.gov.companieshouse.transactions.web.service.token.TokenService;
import uk.gov.companieshouse.transactions.web.session.SessionService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uk.gov.companieshouse.transactions.web.utils.constants.UrlConstants.VOLUNTARY_GUIDANCE_PATH;

@ExtendWith(MockitoExtension.class)
class VoluntaryGuidanceControllerTest {

    private static final String USER_ID = "1234";

    private static final String FORM_TYPE = "AD01";

    private static final String TRANSACTION_ID = "123456-654321-123456";

    private static final String TOKEN = "incoming.chs.token";

    private static final String TRANSACTION_ID_PLACEHOLDER = "{transactionId}";

    private MockMvc mockMvc;

    @Mock
    private SessionService sessionService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private VoluntaryGuidanceController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("gets the voluntary guidance page")
    void testGetVoluntaryGuidance() throws Exception {

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim("form_type", FORM_TYPE)
                .claim("transaction_id", TRANSACTION_ID)
                .build();
        when(tokenService.verifyChsToken(TOKEN, TRANSACTION_ID)).thenReturn(claims);
        when(sessionService.getUserId()).thenReturn(USER_ID);

        MvcResult result = mockMvc.perform(get(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID).param("token", TOKEN))
                .andExpect(status().isOk())
                .andReturn();

        String expectedPath = VOLUNTARY_GUIDANCE_PATH.replace(TRANSACTION_ID_PLACEHOLDER, TRANSACTION_ID);
        assertEquals("false", result.getModelAndView().getModel().get("volunteered").toString());
        assertEquals(expectedPath, result.getModelAndView().getModel().get("formAction").toString());
        assertEquals("incoming.chs.token", result.getModelAndView().getModel().get("token").toString());
    }

    @Test
    @DisplayName("gets the voluntary guidance page without the token")
    void testGetVoluntaryGuidanceNoToken() throws Exception {
        mockMvc.perform(get(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID).param("token", TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("post user input for the guidance")
    void testPostVoluntaryGuidance() throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim("form_type", FORM_TYPE)
                .claim("transaction_id", TRANSACTION_ID)
                .build();
        when(sessionService.getUserId()).thenReturn(USER_ID);
        when(tokenService.verifyChsToken(TOKEN, TRANSACTION_ID)).thenReturn(claims);
        when(sessionService.getUserId()).thenReturn(USER_ID);

        mockMvc.perform(post(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID)
                        .param("token", TOKEN)
                        .param("volunteered", "true"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("post user input for the guidance with null token claims")
    void testPostVoluntaryGuidanceNoClaims() throws Exception {
        when(sessionService.getUserId()).thenReturn(USER_ID);
        when(tokenService.verifyChsToken(TOKEN, TRANSACTION_ID)).thenReturn(null);
        when(sessionService.getUserId()).thenReturn(USER_ID);

        mockMvc.perform(post(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID)
                        .param("token", TOKEN)
                        .param("volunteered", "true"))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @DisplayName("post user input for the guidance with no user id")
    void testPostVoluntaryGuidanceNoUserId() throws Exception {
        when(sessionService.getUserId()).thenReturn(null);
        mockMvc.perform(post(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID)
                        .param("token", TOKEN)
                        .param("volunteered", "true"))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @DisplayName("post user input for the guidance")
    void testPostVoluntaryGuidanceNotVolunteered() throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim("form_type", FORM_TYPE)
                .claim("transaction_id", TRANSACTION_ID)
                .build();
        when(sessionService.getUserId()).thenReturn(USER_ID);
        when(tokenService.verifyChsToken(TOKEN, TRANSACTION_ID)).thenReturn(claims);
        when(sessionService.getUserId()).thenReturn(USER_ID);

        mockMvc.perform(post(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID)
                        .param("token", TOKEN)
                        .param("volunteered", "false"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("post user input for the guidance")
    void testPostVoluntaryGuidanceNoVolunteered() throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim("form_type", FORM_TYPE)
                .claim("transaction_id", TRANSACTION_ID)
                .build();
        when(sessionService.getUserId()).thenReturn(USER_ID);
        when(tokenService.verifyChsToken(TOKEN, TRANSACTION_ID)).thenReturn(claims);
        when(sessionService.getUserId()).thenReturn(USER_ID);

        mockMvc.perform(post(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID)
                        .param("token", TOKEN))
                .andExpect(status().is3xxRedirection());
    }
}
