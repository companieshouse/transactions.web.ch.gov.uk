package uk.gov.companieshouse.transactions.web.controller.voluntary;

import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.UrlBasedViewResolver;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;
import uk.gov.companieshouse.logging.util.DataMap;
import uk.gov.companieshouse.transactions.web.TransactionsWebApplication;
import uk.gov.companieshouse.transactions.web.service.token.TokenService;
import uk.gov.companieshouse.transactions.web.session.SessionService;

import static uk.gov.companieshouse.transactions.web.utils.constants.TokenClaims.LANG;
import static uk.gov.companieshouse.transactions.web.utils.constants.TokenClaims.RETURN_URL;
import static uk.gov.companieshouse.transactions.web.utils.constants.UrlConstants.VOLUNTARY_GUIDANCE_PATH;
import static uk.gov.companieshouse.transactions.web.utils.constants.UrlConstants.WHAT_IS_YOUR_ROLE_PATH;

@Controller
@RequestMapping(VOLUNTARY_GUIDANCE_PATH)
public class VoluntaryGuidanceController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionsWebApplication.APPLICATION_NAME_SPACE);

    private static final String ERROR_PAGE = "error";

    private static final String GUIDANCE_PAGE = "voluntaryGuidance";

    private static final String TOKEN_PARAM = "token";

    private static final String TRANSACTION_ID_PLACEHOLDER = "{transactionId}";

    private final SessionService sessionService;

    private final TokenService tokenService;

    public VoluntaryGuidanceController(SessionService sessionService, TokenService tokenService) {
        this.sessionService = sessionService;
        this.tokenService = tokenService;
    }

    @GetMapping
    public String getVoluntaryGuidance(
            @RequestHeader(value = "X_REQUEST_ID", required = false) String xRequestId,
            @RequestParam(value = TOKEN_PARAM) String jwToken,
            @PathVariable("transactionId") String transactionId,
            HttpServletRequest request,
            Model model) {

        JWTClaimsSet claims = tokenService.verifyChsToken(jwToken, transactionId);

        if (claims == null) {
            LOGGER.errorContext(xRequestId, "Voluntary guidance request received with an invalid token", null, null);
            return ERROR_PAGE;
        }

        String chsUserId = sessionService.getUserId();
        if (chsUserId == null || chsUserId.isBlank() || transactionId == null || transactionId.isBlank()) {
            LOGGER.errorContext(xRequestId,
                    "Voluntary guidance received without a user id in the session or a transaction id", null, null);
            return ERROR_PAGE;
        }

        model.addAttribute(TOKEN_PARAM, jwToken);
        model.addAttribute("formAction", VOLUNTARY_GUIDANCE_PATH.replace(TRANSACTION_ID_PLACEHOLDER, transactionId));
        model.addAttribute("volunteered", "false");
        model.addAttribute("backLink", TokenService.getStringClaim(claims, "back_url"));

        DataMap confirmStatementsDataMap = new DataMap.Builder().chsUserId(chsUserId).transactionId(transactionId)
                .build();
        LOGGER.infoContext(xRequestId,
                "Voluntary guidance request received for " + transactionId,
                confirmStatementsDataMap.getLogMap());
        return GUIDANCE_PAGE;
    }

    @PostMapping
    public String postVoluntaryGuidance(
            @RequestHeader(value = "X_REQUEST_ID", required = false) String xRequestId,
            @RequestParam(value = TOKEN_PARAM) String jwToken,
            @PathVariable("transactionId") String transactionId,
            @RequestParam(value = "volunteered") boolean volunteered,
            HttpServletRequest request) {

        String chsUserId = sessionService.getUserId();
        if (chsUserId == null || chsUserId.isBlank() || transactionId == null || transactionId.isBlank()) {
            LOGGER.errorContext(xRequestId,
                    "Voluntary guidance submission received without a user id in the session or a transaction id",
                    null, null);
            return ERROR_PAGE;
        }

        JWTClaimsSet claims = tokenService.verifyChsToken(jwToken, transactionId);

        if (claims == null) {
            LOGGER.errorContext(xRequestId, "Voluntary guidance submission received with an invalid token", null, null);
            return ERROR_PAGE;
        }

        String redirectUrl;
        if (volunteered) {
            redirectUrl = WHAT_IS_YOUR_ROLE_PATH.replace(TRANSACTION_ID_PLACEHOLDER, transactionId);
        } else {
            redirectUrl = TokenService.getStringClaim(claims, RETURN_URL);
        }

        String lang = TokenService.getStringClaim(claims, LANG);
        return UrlBasedViewResolver.REDIRECT_URL_PREFIX + redirectUrl +
                "?lang=" + lang +
                "&token=" + jwToken;

//        if (volunteered) {
//            String lang = TokenService.getStringClaim(claims, LANG);
//            return UrlBasedViewResolver.REDIRECT_URL_PREFIX + WHAT_IS_YOUR_ROLE_PATH.replace(TRANSACTION_ID_PLACEHOLDER, transactionId) +
//                    "?lang=" + lang +
//                    "&token=" + jwToken;
//        } else {
//            String redirectUrl = TokenService.getStringClaim(claims, RETURN_URL);
//            String lang = TokenService.getStringClaim(claims, LANG);
//            return UrlBasedViewResolver.REDIRECT_URL_PREFIX + redirectUrl +
//                    "?lang=" + lang +
//                    "&token=" + jwToken;
//        }
    }

}
