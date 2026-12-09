package uk.gov.companieshouse.transactions.web.transformer.confirmstatements;

import java.util.List;

import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.transactions.web.model.statement.Statement;

public interface ConfirmStatementsTransformer {

    public List<Statement> getPresenterConfirmStatements(PresenterDetails presenterDetails);

}