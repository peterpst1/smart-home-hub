package com.smarthomehub.automation;

import com.smarthomehub.automation.dto.RuleForm;
import com.smarthomehub.automation.dto.TriggerForm;
import com.smarthomehub.automation.dto.ActionForm;

import com.smarthomehub.automation.model.Rule;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/automation")
public class AutomationController {

    private final AutomationService automationService;

    public AutomationController(
            AutomationService automationService
    ) {
        this.automationService = automationService;
    }

    // RULE QUERIES

    @GetMapping
    public String listRules(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long cid,
            Model model
    ) {

        model.addAttribute(
                "rules",
                automationService.findAllRules(keyword, cid)
        );

        model.addAttribute(
                "customers",
                automationService.findAllCustomers()
        );

        model.addAttribute(
                "stats",
                automationService.getStatistics()
        );

        model.addAttribute("keyword", keyword);
        model.addAttribute("cid", cid);

        return "automation/index";
    }

    @GetMapping("/{rid}")
    public String showRule(
            @PathVariable Long rid,
            Model model
    ) {

        prepareRuleDetails(rid, model);

        return "automation/details";
    }

    // RULE CREATION

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("ruleForm", new RuleForm());

        prepareRuleForm(model, false, null);

        return "automation/form";
    }

    @PostMapping
    public String createRule(
            @Valid @ModelAttribute("ruleForm") RuleForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            prepareRuleForm(model, false, null);

            return "automation/form";
        }

        try {

            Long rid = automationService.createRule(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Rule created successfully."
            );

            return "redirect:/automation/" + rid;

        } catch (IllegalArgumentException ex) {

            bindingResult.reject(
                    "rule.invalid",
                    ex.getMessage()
            );

            prepareRuleForm(model, false, null);

            return "automation/form";
        }
    }

    // RULE UPDATE

    @GetMapping("/{rid}/edit")
    public String showEditForm(
            @PathVariable Long rid,
            Model model
    ) {

        model.addAttribute(
                "ruleForm",
                automationService.getRuleForm(rid)
        );

        prepareRuleForm(model, true, rid);

        return "automation/form";
    }

    @PostMapping("/{rid}/edit")
    public String updateRule(
            @PathVariable Long rid,
            @Valid @ModelAttribute("ruleForm") RuleForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            prepareRuleForm(model, true, rid);

            return "automation/form";
        }

        try {

            automationService.updateRule(rid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Rule updated successfully."
            );

            return "redirect:/automation/" + rid;

        } catch (IllegalArgumentException ex) {

            bindingResult.reject(
                    "rule.invalid",
                    ex.getMessage()
            );

            prepareRuleForm(model, true, rid);

            return "automation/form";
        }
    }

    // RULE DELETION

    @PostMapping("/{rid}/delete")
    public String deleteRule(
            @PathVariable Long rid,
            RedirectAttributes redirectAttributes
    ) {

        automationService.deleteRule(rid);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Rule deleted successfully."
        );

        return "redirect:/automation";
    }

    // TRIGGER CREATION

    @PostMapping("/{rid}/triggers")
    public String createTrigger(
            @PathVariable Long rid,
            @Valid @ModelAttribute("triggerForm") TriggerForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            addValidationError(
                    bindingResult,
                    redirectAttributes
            );

            return "redirect:/automation/" + rid;
        }

        try {

            automationService.createTrigger(rid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Trigger created successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // TRIGGER UPDATE

    @PostMapping("/{rid}/triggers/{tid}/edit")
    public String updateTrigger(
            @PathVariable Long rid,
            @PathVariable Long tid,
            @Valid @ModelAttribute("triggerForm") TriggerForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            addValidationError(
                    bindingResult,
                    redirectAttributes
            );

            return "redirect:/automation/" + rid;
        }

        try {

            automationService.updateTrigger(rid, tid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Trigger updated successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // TRIGGER DELETION

    @PostMapping("/{rid}/triggers/{tid}/delete")
    public String deleteTrigger(
            @PathVariable Long rid,
            @PathVariable Long tid,
            RedirectAttributes redirectAttributes
    ) {

        try {

            automationService.deleteTrigger(rid, tid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Trigger deleted successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // RULE-TRIGGER RELATIONSHIPS

    @PostMapping("/{rid}/triggers/associate")
    public String associateTrigger(
            @PathVariable Long rid,
            @RequestParam Long tid,
            RedirectAttributes redirectAttributes
    ) {

        try {

            automationService.associateTrigger(rid, tid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Trigger associated successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    @PostMapping("/{rid}/triggers/{tid}/disassociate")
    public String disassociateTrigger(
            @PathVariable Long rid,
            @PathVariable Long tid,
            RedirectAttributes redirectAttributes
    ) {

        try {

            automationService.disassociateTrigger(rid, tid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Trigger association removed successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // ACTION CREATION

    @PostMapping("/{rid}/actions")
    public String createAction(
            @PathVariable Long rid,
            @Valid @ModelAttribute("actionForm") ActionForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            addValidationError(
                    bindingResult,
                    redirectAttributes
            );

            return "redirect:/automation/" + rid;
        }

        try {

            automationService.createAction(rid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Action created successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // ACTION UPDATE

    @PostMapping("/{rid}/actions/{aid}/edit")
    public String updateAction(
            @PathVariable Long rid,
            @PathVariable Long aid,
            @Valid @ModelAttribute("actionForm") ActionForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            addValidationError(
                    bindingResult,
                    redirectAttributes
            );

            return "redirect:/automation/" + rid;
        }

        try {

            automationService.updateAction(rid, aid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Action updated successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // ACTION DELETION

    @PostMapping("/{rid}/actions/{aid}/delete")
    public String deleteAction(
            @PathVariable Long rid,
            @PathVariable Long aid,
            RedirectAttributes redirectAttributes
    ) {

        try {

            automationService.deleteAction(rid, aid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Action deleted successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // RULE-ACTION RELATIONSHIPS

    @PostMapping("/{rid}/actions/associate")
    public String associateAction(
            @PathVariable Long rid,
            @RequestParam Long aid,
            RedirectAttributes redirectAttributes
    ) {

        try {

            automationService.associateAction(rid, aid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Action associated successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    @PostMapping("/{rid}/actions/{aid}/disassociate")
    public String disassociateAction(
            @PathVariable Long rid,
            @PathVariable Long aid,
            RedirectAttributes redirectAttributes
    ) {

        try {

            automationService.disassociateAction(rid, aid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Action association removed successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/automation/" + rid;
    }

    // MODEL PREPARATION

    private void prepareRuleForm(
            Model model,
            boolean editMode,
            Long rid
    ) {

        model.addAttribute(
                "hubs",
                automationService.findAllHubs()
        );

        model.addAttribute("editMode", editMode);
        model.addAttribute("rid", rid);

        if (editMode) {

            model.addAttribute(
                    "rule",
                    automationService.findRuleById(rid)
            );
        }
    }

    private void prepareRuleDetails(Long rid, Model model) {

        Rule rule = automationService.findRuleById(rid);

        model.addAttribute("rule", rule);

        model.addAttribute(
                "triggers",
                automationService.findTriggersByRuleId(rid)
        );

        model.addAttribute(
                "actions",
                automationService.findActionsByRuleId(rid)
        );

        model.addAttribute(
                "availableTriggers",
                automationService.findAvailableTriggers(rid)
        );

        model.addAttribute(
                "availableActions",
                automationService.findAvailableActions(rid)
        );

        model.addAttribute(
                "devices",
                automationService.findDevicesByHubId(rule.getHid())
        );

        model.addAttribute(
                "triggerForm",
                new TriggerForm()
        );

        model.addAttribute(
                "actionForm",
                new ActionForm()
        );
    }
    
    private void addValidationError(
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        String message = bindingResult.getAllErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .filter(error -> error != null)
                .findFirst()
                .orElse("Invalid form input.");

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                message
        );
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleNotFound(NoSuchElementException ex) {
    }
}