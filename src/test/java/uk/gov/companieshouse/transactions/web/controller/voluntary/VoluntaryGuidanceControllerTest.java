package uk.gov.companieshouse.transactions.web.controller.voluntary;

import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.servlet.http.HttpServletRequest;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uk.gov.companieshouse.transactions.web.utils.constants.UrlConstants.VOLUNTARY_GUIDANCE_PATH;

@ExtendWith(MockitoExtension.class)
public class VoluntaryGuidanceControllerTest {

    private static final String USER_ID = "1234";

    private static final String FORM_TYPE = "AD01";

    private static final String TRANSACTION_ID = "123456-654321-123456";

    private static final String TOKEN = "incoming.chs.token";

    private static final String NEW_TOKEN = "new.transactions-web.token";

    private static final String ROLE = "officer-employee";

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
    public void testGetVoluntaryGuidance() throws Exception {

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
    public void testGetVoluntaryGuidanceNoToken() throws Exception {
        MvcResult result = mockMvc.perform(get(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID).param("token", TOKEN))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Test
    @DisplayName("post user input for the guidance")
    public void testPostVoluntaryGuidance() throws Exception {

        JWTClaimsSet claims = givenValidToken();
        givenSessionUserId(USER_ID);

        when(tokenService.createTransactionsWebToken(claims, ROLE)).thenReturn(NEW_TOKEN);

        String expectedPath = VOLUNTARY_GUIDANCE_PATH.replace(TRANSACTION_ID_PLACEHOLDER, TRANSACTION_ID) + "?token=" + NEW_TOKEN;
        mockMvc.perform(post(VOLUNTARY_GUIDANCE_PATH, TRANSACTION_ID).param("token", NEW_TOKEN))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(expectedPath));

        verify(tokenService).createTransactionsWebToken(claims, ROLE);
    }


    private JWTClaimsSet givenValidToken() {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim("form_type", FORM_TYPE)
                .claim("transaction_id", TRANSACTION_ID)
                .build();
        when(tokenService.verifyChsToken(TOKEN, TRANSACTION_ID)).thenReturn(claims);
        return claims;
    }

    private void givenSessionUserId(String userId) {
        when(sessionService.getUserId()).thenReturn(userId);
    }
}
