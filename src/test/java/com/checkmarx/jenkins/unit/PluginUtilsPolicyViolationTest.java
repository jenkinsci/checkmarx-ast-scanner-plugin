package com.checkmarx.jenkins.unit;

import com.checkmarx.jenkins.PluginUtils;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PluginUtilsPolicyViolationTest {

    private static final String POLICY_LINE =
            "              Policy: Default Security Gate | Break Build: true | Violated Rules: SCA Critical & High;\n";
    private static final String PLAIN_HEADER = "            Policy Management Violation:                     \n";
    private static final String BREAK_HEADER = "            Policy Management Violation - Break Build Enabled:                     \n";

    @Test
    public void exemptedViolation_plainHeader_doesNotBreakBuild() {
        assertFalse(PluginUtils.isPolicyViolated(PLAIN_HEADER + POLICY_LINE));
    }

    @Test
    public void breakBuildEnabledHeader_breaksBuild() {
        assertTrue(PluginUtils.isPolicyViolated(BREAK_HEADER + POLICY_LINE));
    }

    @Test
    public void breakHeader_withAllPolicyLinesBreakBuildFalse_stillBreaksBuild() {
        assertTrue(PluginUtils.isPolicyViolated(BREAK_HEADER + POLICY_LINE.replace("Break Build: true", "Break Build: false")));
    }

    @Test
    public void outcomeBlock_plainHeader_breaksBuild() {
        assertTrue(PluginUtils.isPolicyViolated(
                "            Policy Evaluation Outcome: Block the build. Below are the Policy & Rule Details:\n" + PLAIN_HEADER + POLICY_LINE));
    }

    @Test
    public void outcomeBlock_alone_breaksBuild() {
        assertTrue(PluginUtils.isPolicyViolated("            Policy Evaluation Outcome: Block the build.\n"));
    }

    @Test
    public void outcomeAllow_overridesBreakHeader() {
        assertFalse(PluginUtils.isPolicyViolated(
                "            Policy Evaluation Outcome: Allow the build to pass. Below are the Policy & Rule Details:\n" + BREAK_HEADER + POLICY_LINE));
    }

    @Test
    public void outcomeAllow_withBreakBuildTrueOnPolicyLine_doesNotBreakBuild() {
        assertFalse(PluginUtils.isPolicyViolated(
                "            Policy Evaluation Outcome: Allow the build to pass. Below are the Policy & Rule Details:\n" + PLAIN_HEADER + POLICY_LINE));
    }

    @Test
    public void outcomeAllow_noViolations_doesNotBreakBuild() {
        assertFalse(PluginUtils.isPolicyViolated("            Policy Evaluation Outcome: Allow the build to pass.\n"));
    }

    @Test
    public void matching_isCaseInsensitive_tabTolerant_andCrlfSafe() {
        assertTrue(PluginUtils.isPolicyViolated("\tPOLICY EVALUATION OUTCOME:\tBLOCK THE BUILD\r\n"));
        assertTrue(PluginUtils.isPolicyViolated("  policy management violation \t-  break build enabled:\r\n"));
    }

    @Test
    public void echoedTextMidLine_isIgnored() {
        assertFalse(PluginUtils.isPolicyViolated("Project Name: Policy Management Violation - Break Build Enabled\n"));
        assertTrue(PluginUtils.isPolicyViolated(
                "Project Name: Policy Evaluation Outcome: Allow the build to pass\n" + BREAK_HEADER));
    }

    @Test
    public void textSplitAcrossLines_isNotMatched() {
        assertFalse(PluginUtils.isPolicyViolated("Policy Management Violation\n- Break Build Enabled\n"));
        assertFalse(PluginUtils.isPolicyViolated("Policy Evaluation Outcome:\nBlock the build\n"));
    }

    @Test
    public void cliFinalErrorLine_breaksBuild() {
        assertTrue(PluginUtils.isPolicyViolated("Policy Violation - Break Build Enabled. To bypass the policy evaluation, use --ignore-policy.\n"));
    }

    @Test
    public void noPolicyInfo_doesNotBreakBuild() {
        assertFalse(PluginUtils.isPolicyViolated("Scan completed"));
    }

    @Test
    public void nullLogs_doesNotBreakBuild() {
        assertFalse(PluginUtils.isPolicyViolated(null));
    }
}
