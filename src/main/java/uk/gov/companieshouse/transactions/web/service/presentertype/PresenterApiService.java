package uk.gov.companieshouse.transactions.web.service.presentertype;

import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.api.presenters.model.PresenterTypes;
import uk.gov.companieshouse.transactions.web.exception.ServiceException;

public interface PresenterApiService {

    /**
     * Retrieves the presenter types available to a user for a form type
     * 
     * @param chsUserId  The id of the CHS user
     * @param formType   The type of form being filed, e.g. AD01
     * @param xRequestId The id of the request, used for logging
     * @return The {@link PresenterTypes} returned by the API
     * @throws ServiceException if the presenter types cannot be retrieved
     */
    PresenterTypes getPresenterTypes(String chsUserId, String formType, String xRequestId) throws ServiceException;

    /**
     * Retrieves the statements for a specific form and presenter type
     * 
     * @param formType      The type of form being filed
     * @param presenterType The presenter type selected from whatisyourrole.
     * @param
     * @return The list of statements returned by the API
     * @throws ServiceException
     */
    PresenterDetails getPresenterDetails(String xRequestId, String formType, String presenterType)
            throws ServiceException;
}
