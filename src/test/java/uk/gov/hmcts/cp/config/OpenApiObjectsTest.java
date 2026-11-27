package uk.gov.hmcts.cp.config;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.cp.openapi.api.RootApi;
import uk.gov.hmcts.cp.openapi.api.ValidationApi;
import uk.gov.hmcts.cp.openapi.api.ValidationRulesApi;
import uk.gov.hmcts.cp.openapi.model.AffectedDefendant;
import uk.gov.hmcts.cp.openapi.model.AffectedOffence;
import uk.gov.hmcts.cp.openapi.model.DefendantDto;
import uk.gov.hmcts.cp.openapi.model.DraftValidationRequest;
import uk.gov.hmcts.cp.openapi.model.DraftValidationResponse;
import uk.gov.hmcts.cp.openapi.model.ErrorResponse;
import uk.gov.hmcts.cp.openapi.model.OffenceDto;
import uk.gov.hmcts.cp.openapi.model.Prompt;
import uk.gov.hmcts.cp.openapi.model.ResultLineDto;
import uk.gov.hmcts.cp.openapi.model.RuleDetailResponse;
import uk.gov.hmcts.cp.openapi.model.RuleListResponse;
import uk.gov.hmcts.cp.openapi.model.UpdateRuleRequest;
import uk.gov.hmcts.cp.openapi.model.ValidationErrors;
import uk.gov.hmcts.cp.openapi.model.ValidationIssue;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
class OpenApiObjectsTest {

    @Test
    void generated_error_response_should_have_expected_fields() {
        assertThat(ErrorResponse.class).hasDeclaredMethods("error", "message", "details", "traceId");
    }

    @Test
    void generated_error_response_timestamp_should_be_instant() throws Exception {
        Field timestampField = ErrorResponse.class.getDeclaredField("timestamp");
        assertThat(timestampField.getType())
                .as("timestamp field type")
                .isEqualTo(Instant.class);
    }

    @Test
    void generated_root_api_should_have_expected_methods() {
        assertThat(RootApi.class).hasDeclaredMethods("getRoot");
    }

    @Test
    void generated_validation_api_should_have_expected_methods() {
        assertThat(ValidationApi.class).hasDeclaredMethods("validateDraftResults");
    }

    @Test
    void generated_validation_rules_api_should_have_expected_methods() {
        assertThat(ValidationRulesApi.class).hasDeclaredMethods("listValidationRules", "getValidationRuleById", "updateValidationRule");
    }

    @Test
    void generated_update_rule_request_should_have_expected_fields() {
        assertThat(UpdateRuleRequest.class).hasDeclaredFields("enabled", "severity");
    }

    @Test
    void generated_draft_validation_request_should_have_expected_fields() {
        assertThat(DraftValidationRequest.class).hasDeclaredFields(
                "hearingId", "caseId", "hearingDay", "courtType", "resultLines", "defendants", "offences"
        );
    }

    @Test
    void generated_draft_validation_response_should_have_expected_fields() {
        assertThat(DraftValidationResponse.class).hasDeclaredFields(
                "validationId", "timestamp", "mode", "rulesEvaluated", "isValid", "errors", "warnings", "processingTimeMs"
        );
    }

    @Test
    void generated_validation_errors_should_have_expected_fields() {
        assertThat(ValidationErrors.class).hasDeclaredFields("errorMessages", "validationIssues");
    }

    @Test
    void generated_validation_errors_error_messages_should_be_required() throws Exception {
        var getErrorMessages = ValidationErrors.class.getDeclaredMethod("getErrorMessages");
        assertThat(getErrorMessages.getAnnotations())
                .as("errorMessages should carry @NotNull (i.e. be required)")
                .anyMatch(a -> a.annotationType().getSimpleName().equals("NotNull"));
    }

    @Test
    void generated_validation_issue_should_have_expected_fields() {
        assertThat(ValidationIssue.class).hasDeclaredFields(
                "ruleId", "severity", "affectedResultCodes", "affectedOffences", "affectedDefendants", "validationLevel"
        );
    }

    @Test
    void generated_prompt_should_have_expected_fields() {
        assertThat(Prompt.class).hasDeclaredFields("promptRef", "promptValue");
    }

    @Test
    void generated_result_line_dto_should_have_expected_fields() {
        assertThat(ResultLineDto.class).hasDeclaredFields(
                "resultLineId", "shortCode", "label", "defendantId", "offenceId", "isConcurrent", "consecutiveToOffence", "category", "prompts"
        );
    }

    @Test
    void generated_prompts_should_have_prompt_ref_as_required() throws Exception {
        var getPromptRef = Prompt.class.getDeclaredMethod("getPromptRef");
        assertThat(getPromptRef.getAnnotations())
                .as("promptRef should carry @NotNull (i.e. be required)")
                .anyMatch(a -> a.annotationType().getSimpleName().equals("NotNull"));
    }

    @Test
    void generated_defendant_dto_should_have_expected_fields() {
        assertThat(DefendantDto.class).hasDeclaredFields("defendantId", "firstName", "lastName", "dateOfBirth");
    }

    @Test
    void generated_defendant_dto_date_of_birth_should_be_local_date() throws Exception {
        Field dateOfBirthField = DefendantDto.class.getDeclaredField("dateOfBirth");
        assertThat(dateOfBirthField.getType())
                .as("dateOfBirth field type")
                .isEqualTo(java.time.LocalDate.class);
    }

    @Test
    void generated_offence_dto_should_have_expected_fields() {
        assertThat(OffenceDto.class).hasDeclaredFields(
                "offenceId", "offenceCode", "offenceTitle", "hasActiveElectronicMonitoring", "orderIndex", "caseUrn",
                "caseMarkers", "hasExistingCtlRecord", "isConvicted", "isCivil", "bailStatus"
        );
    }

    @Test
    void generated_offence_dto_is_civil_should_be_boolean() throws Exception {
        assertThat(OffenceDto.class.getDeclaredField("isCivil").getType()).isEqualTo(Boolean.class);
    }

    @Test
    void generated_offence_dto_case_markers_should_be_list_of_strings() throws Exception {
        Field caseMarkersField = OffenceDto.class.getDeclaredField("caseMarkers");
        assertThat(caseMarkersField.getType()).isEqualTo(List.class);
        assertThat(caseMarkersField.getGenericType().getTypeName()).isEqualTo("java.util.List<java.lang.String>");
    }

    @Test
    void generated_offence_dto_case_markers_should_default_to_empty_list() {
        assertThat(new OffenceDto().getCaseMarkers()).isNotNull().isEmpty();
        assertThat(OffenceDto.builder().build().getCaseMarkers()).isNotNull().isEmpty();
    }

    @Test
    void generated_offence_dto_case_markers_should_accept_null() {
        OffenceDto offence = OffenceDto.builder().caseMarkers(null).build();
        assertThat(offence.getCaseMarkers()).isNull();

        offence.addCaseMarkersItem("DV");
        assertThat(offence.getCaseMarkers()).containsExactly("DV");
    }

    @Test
    void generated_offence_dto_case_markers_should_accept_empty_list() {
        OffenceDto offence = OffenceDto.builder().caseMarkers(List.of()).build();
        assertThat(offence.getCaseMarkers()).isNotNull().isEmpty();
    }

    @Test
    void generated_offence_dto_case_markers_should_accept_single_item() {
        OffenceDto offence = OffenceDto.builder().caseMarkers(List.of("DV")).build();
        assertThat(offence.getCaseMarkers()).containsExactly("DV");

        assertThat(new OffenceDto().addCaseMarkersItem("DV").getCaseMarkers()).containsExactly("DV");
    }

    @Test
    void generated_offence_dto_case_markers_should_accept_multiple_items() {
        OffenceDto offence = OffenceDto.builder().caseMarkers(List.of("DV", "VUL", "HAT")).build();
        assertThat(offence.getCaseMarkers()).containsExactly("DV", "VUL", "HAT");

        OffenceDto added = new OffenceDto().addCaseMarkersItem("DV").addCaseMarkersItem("VUL").addCaseMarkersItem("HAT");
        assertThat(added.getCaseMarkers()).containsExactly("DV", "VUL", "HAT");
    }

    @Test
    void generated_offence_dto_case_markers_should_deserialise_all_json_variants() {
        JsonMapper mapper = JsonMapper.builder().build();

        assertThat(mapper.readValue("{\"offenceId\":\"o1\"}", OffenceDto.class).getCaseMarkers())
                .as("absent caseMarkers")
                .isNotNull().isEmpty();
        assertThat(mapper.readValue("{\"caseMarkers\":null}", OffenceDto.class).getCaseMarkers())
                .as("null caseMarkers")
                .isNull();
        assertThat(mapper.readValue("{\"caseMarkers\":[]}", OffenceDto.class).getCaseMarkers())
                .as("empty caseMarkers")
                .isEmpty();
        assertThat(mapper.readValue("{\"caseMarkers\":[\"DV\"]}", OffenceDto.class).getCaseMarkers())
                .as("single caseMarker")
                .containsExactly("DV");
        assertThat(mapper.readValue("{\"caseMarkers\":[\"DV\",\"VUL\",\"HAT\"]}", OffenceDto.class).getCaseMarkers())
                .as("multiple caseMarkers")
                .containsExactly("DV", "VUL", "HAT");
    }

    @Test
    void generated_offence_dto_ctl_fields_should_be_boolean() throws Exception {
        assertThat(OffenceDto.class.getDeclaredField("hasExistingCtlRecord").getType()).isEqualTo(Boolean.class);
        assertThat(OffenceDto.class.getDeclaredField("isConvicted").getType()).isEqualTo(Boolean.class);
    }

    @Test
    void generated_offence_dto_bail_status_enum_should_have_expected_count() {
        assertThat(OffenceDto.BailStatusEnum.values()).hasSize(12);
    }

    @Test
    void generated_offence_dto_bail_status_enum_should_contain_all_expected_values() {
        assertThat(OffenceDto.BailStatusEnum.values())
                .extracting(OffenceDto.BailStatusEnum::getValue)
                .containsExactlyInAnyOrder("A", "B", "C", "D", "F", "I", "L", "P", "R", "S", "U", "V");
    }

    @Test
    void generated_rule_list_response_should_have_expected_fields() {
        assertThat(RuleListResponse.class).hasDeclaredFields("count", "enabledCount", "rules");
    }

    @Test
    void generated_rule_detail_response_should_have_expected_fields() {
        assertThat(RuleDetailResponse.class).hasDeclaredFields(
                "ruleId", "title", "description", "priority", "severity", "enabled"
        );
    }

    @Test
    void generated_affected_offence_should_have_expected_fields() {
        assertThat(AffectedOffence.class).hasDeclaredFields("offenceId", "offenceTitle", "message");
    }

    @Test
    void generated_affected_defendant_should_have_expected_fields() {
        assertThat(AffectedDefendant.class).hasDeclaredFields("defendantId", "message");
    }
}
