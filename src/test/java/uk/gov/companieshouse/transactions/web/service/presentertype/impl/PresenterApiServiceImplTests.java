package uk.gov.companieshouse.transactions.web.service.presentertype.impl;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.companieshouse.api.InternalApiClient;
import uk.gov.companieshouse.api.error.ApiErrorResponseException;
import uk.gov.companieshouse.api.handler.exception.URIValidationException;
import uk.gov.companieshouse.api.handler.presenters.PrivatePresentersResourceHandler;
import uk.gov.companieshouse.api.handler.presenters.request.PrivatePresenterDetailsGet;
import uk.gov.companieshouse.api.handler.presenters.request.PrivatePresenterTypesGet;
import uk.gov.companieshouse.api.model.ApiResponse;
import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.api.presenters.model.PresenterTypes;
import uk.gov.companieshouse.transactions.web.api.ApiClientService;
import uk.gov.companieshouse.transactions.web.exception.ServiceException;

@ExtendWith(MockitoExtension.class)
class PresenterApiServiceImplTests {

    private static final String USER_ID = "1234";
    private static final String FORM_TYPE = "AD01";
    private static final String X_REQUEST_ID = "req-1";

    @Mock
    private ApiClientService apiClientService;

    @Mock
    private InternalApiClient internalApiClient;

    @Mock
    private PrivatePresentersResourceHandler presentersResourceHandler;

    @Mock
    private PrivatePresenterTypesGet presenterTypesGet;

    @Mock
    private PrivatePresenterDetailsGet presenterDetailsGet;

    @Mock
    private ApiResponse<PresenterTypes> presTypesApiResponse;

    @Mock
    private ApiResponse<PresenterDetails> presDetailsApiResponse;

    @InjectMocks
    private PresenterApiServiceImpl service;

    @BeforeEach
    void setUp() {
        when(apiClientService.getInternalApiClient()).thenReturn(internalApiClient);
        when(internalApiClient.privatePresentersResourceHandler()).thenReturn(presentersResourceHandler);
    }

    @Test
    @DisplayName("Presenter types from the API are returned")
    void getPresenterTypes() throws Exception {
        when(presentersResourceHandler.getPresenterTypes(FORM_TYPE)).thenReturn(presenterTypesGet);
        PresenterTypes presenterTypes = new PresenterTypes(List.of("officer-employee", "ascp"));
        when(presenterTypesGet.execute()).thenReturn(presTypesApiResponse);
        when(presTypesApiResponse.getData()).thenReturn(presenterTypes);

        assertSame(presenterTypes, service.getPresenterTypes(USER_ID, FORM_TYPE, X_REQUEST_ID));
    }

    @Test
    @DisplayName("A ServiceException is thrown when the API returns no data")
    void getPresenterTypesNoData() throws Exception {
        when(presentersResourceHandler.getPresenterTypes(FORM_TYPE)).thenReturn(presenterTypesGet);
        when(presenterTypesGet.execute()).thenReturn(presTypesApiResponse);
        when(presTypesApiResponse.getData()).thenReturn(null);

        assertThrows(ServiceException.class, () -> service.getPresenterTypes(USER_ID, FORM_TYPE, X_REQUEST_ID));
    }

    @Test
    @DisplayName("A ServiceException is thrown when the API returns a null list of types")
    void getPresenterTypesNullTypes() throws Exception {
        when(presentersResourceHandler.getPresenterTypes(FORM_TYPE)).thenReturn(presenterTypesGet);
        when(presenterTypesGet.execute()).thenReturn(presTypesApiResponse);
        when(presTypesApiResponse.getData()).thenReturn(new PresenterTypes(null));

        assertThrows(ServiceException.class, () -> service.getPresenterTypes(USER_ID, FORM_TYPE, X_REQUEST_ID));
    }

    @Test
    @DisplayName("A ServiceException is thrown when the API call fails")
    void getPresenterTypesApiError() throws Exception {
        when(presentersResourceHandler.getPresenterTypes(FORM_TYPE)).thenReturn(presenterTypesGet);
        when(presenterTypesGet.execute()).thenThrow(ApiErrorResponseException.class);

        assertThrows(ServiceException.class, () -> service.getPresenterTypes(USER_ID, FORM_TYPE, X_REQUEST_ID));
    }

    @Test
    @DisplayName("A ServiceException is thrown when the URI is invalid")
    void getPresenterTypesInvalidUri() throws Exception {
        when(presentersResourceHandler.getPresenterTypes(FORM_TYPE)).thenReturn(presenterTypesGet);
        when(presenterTypesGet.execute()).thenThrow(URIValidationException.class);

        assertThrows(ServiceException.class, () -> service.getPresenterTypes(USER_ID, FORM_TYPE, X_REQUEST_ID));
    }

    @Test
    @DisplayName("Presenter details from the API are returned")
    void getPresenterDetails() throws Exception {
        when(presentersResourceHandler.getPresenterDetails(USER_ID, FORM_TYPE)).thenReturn(presenterDetailsGet);

        PresenterDetails presenterDetails = new PresenterDetails(List.of("statement-1"));
        when(presenterDetailsGet.execute()).thenReturn(presDetailsApiResponse);
        when(presDetailsApiResponse.getData()).thenReturn(presenterDetails);

        assertSame(presenterDetails, service.getPresenterDetails(X_REQUEST_ID, USER_ID, FORM_TYPE));
    }

    @Test
    @DisplayName("Presenter details get throws a ServiceException when the API call fails")
    void getPresenterDetailsApiError() throws Exception {
        when(presentersResourceHandler.getPresenterDetails(USER_ID, FORM_TYPE)).thenReturn(presenterDetailsGet);

        when(presenterDetailsGet.execute()).thenThrow(ApiErrorResponseException.class);

        assertThrows(ServiceException.class, () -> service.getPresenterDetails(X_REQUEST_ID, USER_ID, FORM_TYPE));
    }

    @Test
    @DisplayName("Presenter Details Get throws a ServiceException when the URI is invalid")
    void getPresenterDetailsInvalidURI() throws Exception {
        when(presentersResourceHandler.getPresenterDetails(USER_ID, FORM_TYPE)).thenReturn(presenterDetailsGet);

        when(presenterDetailsGet.execute()).thenThrow(URIValidationException.class);
        assertThrows(ServiceException.class, () -> service.getPresenterDetails(X_REQUEST_ID, USER_ID, FORM_TYPE));
    }
}
