package com.x3bits.springaireactagent.evaluation;

import java.util.List;

public record CaseStep(
        List<CaseStepAction> actions,
        List<CaseStepAssertion> assertions
) {

}
