package uk.gov.companieshouse.transactions.web.service.presentertype.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;
import uk.gov.companieshouse.logging.util.DataMap;
import uk.gov.companieshouse.api.error.ApiErrorResponseException;
import uk.gov.companieshouse.api.handler.exception.URIValidationException;
import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.api.presenters.model.PresenterTypes;
import uk.gov.companieshouse.transactions.web.TransactionsWebApplication;
import uk.gov.companieshouse.transactions.web.api.ApiClientService;
import uk.gov.companieshouse.transactions.web.exception.ServiceException;
import uk.gov.companieshouse.transactions.web.service.presentertype.PresenterApiService;

@Service
public class PresenterApiServiceImpl implements PresenterApiService {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionsWebApplication.APPLICATION_NAME_SPACE);

    private final ApiClientService apiClientService;

    public PresenterApiServiceImpl(ApiClientService apiClientService) {
        this.apiClientService = apiClientService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PresenterTypes getPresenterTypes(String chsUserId, String formType, String xRequestId)
            throws ServiceException {

        DataMap dataMap = new DataMap.Builder().chsUserId(chsUserId).build();

        try {
            LOG.infoContext(xRequestId, "Retrieving presenter types for form type " + formType, dataMap.getLogMap());

            PresenterTypes presenterTypes = apiClientService.getInternalApiClient()
                    .privatePresentersResourceHandler()
                    .getPresenterTypes(formType)
                    .execute()
                    .getData();

            List<String> types = presenterTypes == null ? null : presenterTypes.getTypes();
            if (types == null) {
                throw new ServiceException("No presenter types returned for form type " + formType);
            }

            return presenterTypes;

        } catch (ApiErrorResponseException e) {
            LOG.errorContext(xRequestId, "Error retrieving presenter types for form type " + formType, e,
                    dataMap.getLogMap());
            throw new ServiceException("Error retrieving presenter types", e);
        } catch (URIValidationException e) {
            LOG.errorContext(xRequestId, "Invalid URI for presenter types resource", e, dataMap.getLogMap());
            throw new ServiceException("Invalid URI for presenter types resource", e);
        }
    }

    public PresenterDetails getPresenterDetails(String xRequestId, String formType, String presenterType)
            throws ServiceException {
        DataMap dataMap = new DataMap.Builder().build();
        try {
            return apiClientService.getInternalApiClient()
                    .privatePresentersResourceHandler().getPresenterDetails(formType, presenterType).execute()
                    .getData();
        } catch (ApiErrorResponseException e) {
            LOG.errorContext(xRequestId, "Error retrieving presenter details for confirm statements", e,
                    dataMap.getLogMap());
            throw new ServiceException("Error fetch presenter details", e);
        } catch (URIValidationException e) {
            LOG.errorContext(xRequestId,
                    "Invalid URI for presenter types resources for confirm statements", e,
                    dataMap.getLogMap());
            throw new ServiceException("Invalid uri for presenter details", e);
        }
    }
}
