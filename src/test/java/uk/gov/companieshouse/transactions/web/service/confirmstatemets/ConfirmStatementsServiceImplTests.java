package uk.gov.companieshouse.transactions.web.service.confirmstatemets;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import uk.gov.companieshouse.transactions.web.exception.ServiceException;
import uk.gov.companieshouse.transactions.web.service.confirmstatements.ConfirmStatementsService;
import uk.gov.companieshouse.transactions.web.transformer.confirmstatements.ConfirmStatementsTransformer;
import uk.gov.companieshouse.transactions.web.transformer.confirmstatements.impl.ConfirmStatementsImplTests;

public class ConfirmStatementsServiceImplTests {

    @Mock
    private ConfirmStatementsTransformer confirmStatementsTransformer;

    @InjectMocks
    private ConfirmStatementsService confirmStatementsService;

    private static final String FORM_TYPE = "AA01";
    private static final String ROLE = "id";

    @Test
    void getConfirmStatementsSuccess() throws ServiceException {

    }
}
