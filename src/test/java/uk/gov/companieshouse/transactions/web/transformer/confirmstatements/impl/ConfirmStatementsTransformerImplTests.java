package uk.gov.companieshouse.transactions.web.transformer.confirmstatements.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.transactions.web.model.statement.Statement;
import uk.gov.companieshouse.transactions.web.transformer.confirmstatements.ConfirmStatementsTransformer;

class ConfirmStatementsTransformerImplTests {
    private ConfirmStatementsTransformer confirmStatementsTransformer;

    @BeforeEach
    void setUp() {
        confirmStatementsTransformer = new ConfirmStatementsTransformerImpl();
    }

    @Test
    void findCorrectConfirmStatementsFromPresenterDetails() {
        PresenterDetails samplePresDetails = new PresenterDetails();
        samplePresDetails.addStatementsItem("verified-statement");
        List<Statement> completedStatementList = confirmStatementsTransformer
                .getPresenterConfirmStatements(samplePresDetails);
        assertEquals("verified-statement", completedStatementList.get(0).getId());
        assertEquals("My identity is verified", completedStatementList.get(0).getStatementText());
    }
}
