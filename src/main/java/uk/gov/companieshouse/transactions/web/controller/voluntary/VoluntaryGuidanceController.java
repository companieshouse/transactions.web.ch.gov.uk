package uk.gov.companieshouse.transactions.web.controller.voluntary;

import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.UrlBasedViewResolver;
import uk.gov.companieshouse.api.model.transaction.ProtectedData;
import uk.gov.companieshouse.api.model.transaction.Transaction;
import uk.gov.companieshouse.api.model.transaction.TransactionWithProtectedData;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;
import uk.gov.companieshouse.logging.util.DataMap;
import uk.gov.companieshouse.transactions.web.TransactionsWebApplication;
import uk.gov.companieshouse.transactions.web.exception.ServiceException;
import uk.gov.companieshouse.transactions.web.model.statement.Statement;
import uk.gov.companieshouse.transactions.web.service.confirmstatements.ConfirmStatementsService;
import uk.gov.companieshouse.transactions.web.service.token.TokenService;
import uk.gov.companieshouse.transactions.web.service.transaction.TransactionsService;
import uk.gov.companieshouse.transactions.web.session.SessionService;
import uk.gov.companieshouse.transactions.web.utils.constants.TokenClaims;

import java.util.List;

import static uk.gov.companieshouse.transactions.web.utils.constants.TokenClaims.LANG;
import static uk.gov.companieshouse.transactions.web.utils.constants.TokenClaims.RETURN_URL;
import static uk.gov.companieshouse.transactions.web.utils.constants.UrlConstants.CONFIRM_STATEMENTS_PATH;
import static uk.gov.companieshouse.transactions.web.utils.constants.UrlConstants.VOLUNTARY_GUIDANCE_PATH;

@Controller
@RequestMapping(VOLUNTARY_GUIDANCE_PATH)
public class VoluntaryGuidanceController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionsWebApplication.APPLICATION_NAME_SPACE);

    private static final String ERROR_PAGE = "error";

    private static final String GUIDANCE_PAGE = "voluntaryGuidance";

    private static final String TOKEN_PARAM = "token";

    private static final String CLAIM_FORM_TYPE = TokenClaims.FORM_TYPE;

    private static final String TRANSACTION_ID_PLACEHOLDER = "{transactionId}";

    private final ConfirmStatementsService confirmStatementsService;

    private final SessionService sessionService;

    private final TokenService tokenService;

    private final TransactionsService transactionsService;

    public VoluntaryGuidanceController(ConfirmStatementsService confirmStatementsService,
                                       SessionService sessionService, TokenService tokenService,
                                       TransactionsService transactionsService) {
        this.confirmStatementsService = confirmStatementsService;
        this.sessionService = sessionService;
        this.tokenService = tokenService;
        this.transactionsService = transactionsService;
    }

    @GetMapping
    public String getVoluntaryGuidance(
            @RequestHeader(value = "X_REQUEST_ID", required = false) String xRequestId,
            @RequestParam(value = TOKEN_PARAM, required = true) String jwToken,
            @PathVariable("transactionId") String transactionId,
            HttpServletRequest request,
            Model model) {

        JWTClaimsSet claims = tokenService.verifyChsToken(jwToken, transactionId);

        if (claims == null) {
            LOGGER.errorContext(xRequestId, "Voluntary guidance request received with an invalid token", null, null);
            return ERROR_PAGE;
        }

        String chsUserId = sessionService.getUserId();
        String formType = TokenService.getStringClaim(claims, CLAIM_FORM_TYPE);

        if (chsUserId == null || chsUserId.isBlank() || transactionId == null || transactionId.isBlank()) {
            LOGGER.errorContext(xRequestId,
                    "Voluntary guidance received without a user id in the session or a transaction id", null, null);
            return ERROR_PAGE;
        }

        DataMap confirmStatementsDataMap = new DataMap.Builder().chsUserId(chsUserId).transactionId(transactionId)
                .build();
        LOGGER.infoContext(xRequestId,
                "Voluntary guidance request received for " + transactionId + " and form type " + formType,
                confirmStatementsDataMap.getLogMap());

        model.addAttribute(TOKEN_PARAM, jwToken);
        model.addAttribute("formAction", VOLUNTARY_GUIDANCE_PATH.replace(TRANSACTION_ID_PLACEHOLDER, transactionId));
        model.addAttribute("volunteered", "false");
        return GUIDANCE_PAGE;
    }

    @PostMapping
    public String postVoluntaryGuidance(
            @RequestHeader(value = "X_REQUEST_ID", required = false) String xRequestId,
            @RequestParam(value = TOKEN_PARAM, required = true) String jwToken,
            @PathVariable("transactionId") String transactionId,
            @RequestParam(value = "volunteered", required = false) boolean volunteered,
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

        if (volunteered) {
            return CONFIRM_STATEMENTS_PATH.replace(TRANSACTION_ID_PLACEHOLDER, transactionId);
        } else {
            String redirectUrl = TokenService.getStringClaim(claims, RETURN_URL);
            String lang = TokenService.getStringClaim(claims, LANG);
            return UrlBasedViewResolver.REDIRECT_URL_PREFIX + redirectUrl +
                    "?lang=" + lang +
                    "&token=" + jwToken;
        }
    }

}
