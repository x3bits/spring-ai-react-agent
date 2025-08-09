package com.x3bits.springaireactagent.evaluation.loader;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.x3bits.springaireactagent.evaluation.Case;
import com.x3bits.springaireactagent.evaluation.CaseStep;
import com.x3bits.springaireactagent.evaluation.CaseStepAction;
import com.x3bits.springaireactagent.evaluation.CaseStepAssertion;
import com.x3bits.springaireactagent.evaluation.action.ActionSelector;
import com.x3bits.springaireactagent.evaluation.action.PrebuiltActions;
import com.x3bits.springaireactagent.evaluation.assertion.AssertionSelector;
import com.x3bits.springaireactagent.evaluation.assertion.PrebuiltAssertions;
import com.x3bits.springaireactagent.evaluation.loader.meta.ActionMeta;
import com.x3bits.springaireactagent.evaluation.loader.meta.AssertionMeta;
import com.x3bits.springaireactagent.evaluation.loader.meta.CaseMeta;
import com.x3bits.springaireactagent.evaluation.loader.meta.CaseStepMeta;

import java.util.List;

public class YamlStringCaseListLoader implements CaseListLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper(new YAMLFactory());

    private final String yaml;
    private final ActionSelector actionSelector;
    private final AssertionSelector assertionSelector;

    public YamlStringCaseListLoader(String yaml) {
        this(
                yaml,
                ActionSelector.builder().addActions(PrebuiltActions.ACTIONS).build(),
                AssertionSelector.builder().addAssertions(PrebuiltAssertions.ASSERTIONS).build()
        );
    }

    public YamlStringCaseListLoader(String yaml, ActionSelector actionSelector, AssertionSelector assertionSelector) {
        this.yaml = yaml;
        this.actionSelector = actionSelector;
        this.assertionSelector = assertionSelector;
    }

    @Override
    public List<Case> load() {
        List<CaseMeta> metaList = yamlToMeta(yaml);
        return metaList.stream().map(this::toCase).toList();
    }

    private Case toCase(CaseMeta meta) {
        return new Case(
                meta.name(),
                meta.description(),
                meta.steps().stream().map(this::toCaseStep).toList()
        );
    }

    private CaseStep toCaseStep(CaseStepMeta meta) {
        return new CaseStep(
                meta.actions() == null ? List.of() : meta.actions().stream()
                        .map(this::toCaseStepAction)
                        .toList(),
                meta.assertions() == null ? List.of() : meta.assertions().stream()
                        .map(this::toCaseStepAssertion)
                        .toList()
        );
    }

    private CaseStepAction toCaseStepAction(ActionMeta meta) {
        return new CaseStepAction(
                actionSelector.select(meta.type()),
                meta.parameters()
        );
    }

    private CaseStepAssertion toCaseStepAssertion(AssertionMeta meta) {
        return new CaseStepAssertion(
                assertionSelector.select(meta.type()),
                meta.parameters()
        );
    }

    private List<CaseMeta> yamlToMeta(String yaml) {
        try {
            return MAPPER.readValue(yaml, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
