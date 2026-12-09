package uk.gov.companieshouse.transactions.web.transformer.confirmstatements.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import uk.gov.companieshouse.api.presenters.model.PresenterDetails;
import uk.gov.companieshouse.transactions.web.model.statement.Statement;
import uk.gov.companieshouse.transactions.web.transformer.confirmstatements.ConfirmStatementsTransformer;

public class ConfirmStatementsTransformerImpl implements ConfirmStatementsTransformer {
    private static HashMap<String, String> statementsMap = new HashMap<>();

    static {
        statementsMap.put("verified-statement", "My identity is verified");
        statementsMap.put("delivery-on-behalf-of-firm", "I am delivering on behalf of a firm");
        statementsMap.put("delivery-on-behalf-of-individual", "I am delivering on behalf of am individaul");
        statementsMap.put("officer-employee-statement", "I am an officer or employee of a firm");
        statementsMap.put("corporate-director-employee-statement",
                "I am an officer or employee of a corporate officer of the firm");
        statementsMap.put("judicial-factor-statement", "I am a judicial factor appointed to act on behalf of the firm");
        statementsMap.put("officer-employee-same-group-statement",
                "I am an officer or employee of a firm in the same corporate group");
        statementsMap.put("official-receiver-statement", "I am exempt from IDV requirements");
        statementsMap.put("acsp-statement", "I am an officer or employee of an ACSP");
    }

    public List<Statement> getPresenterConfirmStatements(PresenterDetails presenterDetails) {
        List<String> statementIds = presenterDetails.getStatements();
        ArrayList<Statement> statementList = new ArrayList<Statement>();
        for (String statementId : statementIds) {
            statementList.add(new Statement(statementId, statementsMap.get(statementId)));
        }
        return statementList;
    }
}
