package uk.gov.companieshouse.transactions.web.service.confirmstatements.impl;

import java.util.List;

import uk.gov.companieshouse.api.InternalApiClient;
import uk.gov.companieshouse.api.error.ApiErrorResponseException;
import uk.gov.companieshouse.api.handler.exception.URIValidationException;
import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.transactions.web.api.ApiClientService;
import uk.gov.companieshouse.transactions.web.exception.ServiceException;
import uk.gov.companieshouse.transactions.web.model.statement.Statement;
import uk.gov.companieshouse.transactions.web.service.confirmstatements.ConfirmStatementsService;
import uk.gov.companieshouse.transactions.web.transformer.confirmstatements.ConfirmStatementsTransformer;

public class ConfirmStatementsServiceImpl implements ConfirmStatementsService {
    ApiClientService apiClientService;

    ConfirmStatementsTransformer confirmStatementsTransformer;

    ConfirmStatementsServiceImpl(ApiClientService apiClientService,
            ConfirmStatementsTransformer confirmStatementsTransformer) {
        this.apiClientService = apiClientService;
        this.confirmStatementsTransformer = confirmStatementsTransformer;
    }

    public List<Statement> getConfirmStatements(String formType, String presenterType)
            throws ServiceException {
        InternalApiClient apiClient = apiClientService.getInternalApiClient();
        List<Statement> presStatements;
        try {
            PresenterDetails foundPresDetails = apiClient.privatePresentersResourceHandler()
                    .getPresenterDetails(formType, presenterType).execute().getData();
            presStatements = confirmStatementsTransformer
                    .getPresenterConfirmStatements(foundPresDetails);
        } catch (ApiErrorResponseException e) {
            throw new ServiceException("Error fetch presenter details", e);
        } catch (URIValidationException e) {
            throw new ServiceException("Invalid uri for presenter details", e);
        }
        return presStatements;
    }
}
