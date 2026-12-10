package com.smarthomehub.automation;

import com.smarthomehub.automation.dto.RuleForm;
import com.smarthomehub.automation.dto.TriggerForm;
import com.smarthomehub.automation.dto.ActionForm;

import com.smarthomehub.automation.model.Rule;
import com.smarthomehub.automation.model.Trigger;
import com.smarthomehub.automation.model.Action;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class AutomationService {

    private final AutomationRepository automationRepository;

    public AutomationService(
            AutomationRepository automationRepository
    ) {
        this.automationRepository = automationRepository;
    }

    // RULE QUERIES

    public List<Rule> findAllRules() {
        return automationRepository.findAllRules();
    }

    public List<Rule> findAllRules(String keyword, Long cid) {
        return automationRepository.findAllRules(keyword, cid);
    }

    public Rule findRuleById(Long rid) {
        return automationRepository.findRuleById(rid)
                .orElseThrow(() -> new NoSuchElementException(
                        "Rule not found: " + rid
                ));
    }

    // RULE WRITE OPERATIONS

    @Transactional
    public Long createRule(RuleForm form) {

        validateRule(form);

        return automationRepository.insertRule(form);
    }

    @Transactional
    public void updateRule(Long rid, RuleForm form) {

        Rule existingRule = findRuleById(rid);

        validateRule(form);

        if (!Objects.equals(existingRule.getHid(), form.getHid())) {
            throw new IllegalArgumentException(
                    "The hub of an existing rule cannot be changed"
            );
        }

        automationRepository.updateRule(rid, form);
    }

    @Transactional
    public void deleteRule(Long rid) {

        findRuleById(rid);

        automationRepository.deleteRule(rid);
    }

    public RuleForm getRuleForm(Long rid) {

        Rule rule = findRuleById(rid);

        RuleForm form = new RuleForm();

        form.setRname(rule.getRname());
        form.setHid(rule.getHid());

        return form;
    }

    // TRIGGER QUERIES

    public List<Trigger> findTriggersByRuleId(Long rid) {

        findRuleById(rid);

        return automationRepository.findTriggersByRuleId(rid);
    }

    public List<Trigger> findAvailableTriggers(Long rid) {

        Rule rule = findRuleById(rid);

        return automationRepository.findAvailableTriggers(
                rid,
                rule.getHid()
        );
    }

    public Trigger findTriggerById(Long tid) {

        return automationRepository.findTriggerById(tid)
                .orElseThrow(() -> new NoSuchElementException(
                        "Trigger not found: " + tid
                ));
    }

    // TRIGGER WRITE OPERATIONS

    @Transactional
    public Long createTrigger(Long rid, TriggerForm form) {

        Rule rule = findRuleById(rid);

        validateTrigger(form, rule.getHid());

        Long tid = automationRepository.insertTrigger(form);

        automationRepository.associateTrigger(rid, tid);

        return tid;
    }

    @Transactional
    public void updateTrigger(
            Long rid,
            Long tid,
            TriggerForm form
    ) {

        Rule rule = findRuleById(rid);

        findTriggerById(tid);

        validateTriggerAssociation(rid, tid);

        validateTrigger(form, rule.getHid());

        if (automationRepository.hasTriggerRulesOutsideHub(
                tid,
                rule.getHid()
        )) {
            throw new IllegalArgumentException(
                    "The trigger is associated with rules in another hub"
            );
        }

        automationRepository.updateTrigger(tid, form);
    }

    @Transactional
    public void deleteTrigger(Long rid, Long tid) {

        findRuleById(rid);

        Trigger trigger = findTriggerById(tid);

        validateTriggerAssociation(rid, tid);

        if (trigger.getRuleCount() > 1) {
            throw new IllegalArgumentException(
                    "This trigger is shared by multiple rules. "
                            + "Remove its association instead."
            );
        }

        automationRepository.deleteTrigger(tid);
    }

    public TriggerForm getTriggerForm(Long rid, Long tid) {

        findRuleById(rid);

        Trigger trigger = findTriggerById(tid);

        validateTriggerAssociation(rid, tid);

        TriggerForm form = new TriggerForm();

        form.setTriggerCondition(trigger.getTriggerCondition());
        form.setDid(trigger.getDid());

        return form;
    }

    // RULE-TRIGGER RELATIONSHIPS

    @Transactional
    public void associateTrigger(Long rid, Long tid) {

        Rule rule = findRuleById(rid);

        Trigger trigger = findTriggerById(tid);

        if (!Objects.equals(rule.getHid(), trigger.getHid())) {
            throw new IllegalArgumentException(
                    "The trigger must belong to the same hub as the rule"
            );
        }

        if (automationRepository.existsTriggerAssociation(rid, tid)) {
            throw new IllegalArgumentException(
                    "This trigger is already associated with the rule"
            );
        }

        automationRepository.associateTrigger(rid, tid);
    }

    @Transactional
    public void disassociateTrigger(Long rid, Long tid) {

        findRuleById(rid);

        findTriggerById(tid);

        validateTriggerAssociation(rid, tid);

        automationRepository.disassociateTrigger(rid, tid);
    }

    // ACTION QUERIES

    public List<Action> findActionsByRuleId(Long rid) {

        findRuleById(rid);

        return automationRepository.findActionsByRuleId(rid);
    }

    public List<Action> findAvailableActions(Long rid) {

        Rule rule = findRuleById(rid);

        return automationRepository.findAvailableActions(
                rid,
                rule.getHid()
        );
    }

    public Action findActionById(Long aid) {

        return automationRepository.findActionById(aid)
                .orElseThrow(() -> new NoSuchElementException(
                        "Action not found: " + aid
                ));
    }

    // ACTION WRITE OPERATIONS

    @Transactional
    public Long createAction(Long rid, ActionForm form) {

        Rule rule = findRuleById(rid);

        validateAction(form, rule.getHid());

        Long aid = automationRepository.insertAction(form);

        automationRepository.associateAction(rid, aid);

        return aid;
    }

    @Transactional
    public void updateAction(
            Long rid,
            Long aid,
            ActionForm form
    ) {

        Rule rule = findRuleById(rid);

        findActionById(aid);

        validateActionAssociation(rid, aid);

        validateAction(form, rule.getHid());

        if (automationRepository.hasActionRulesOutsideHub(
                aid,
                rule.getHid()
        )) {
            throw new IllegalArgumentException(
                    "The action is associated with rules in another hub"
            );
        }

        automationRepository.updateAction(aid, form);
    }

    @Transactional
    public void deleteAction(Long rid, Long aid) {

        findRuleById(rid);

        Action action = findActionById(aid);

        validateActionAssociation(rid, aid);

        if (action.getRuleCount() > 1) {
            throw new IllegalArgumentException(
                    "This action is shared by multiple rules. "
                            + "Remove its association instead."
            );
        }

        automationRepository.deleteAction(aid);
    }

    public ActionForm getActionForm(Long rid, Long aid) {

        findRuleById(rid);

        Action action = findActionById(aid);

        validateActionAssociation(rid, aid);

        ActionForm form = new ActionForm();

        form.setActiontype(action.getActiontype());
        form.setDid(action.getDid());

        return form;
    }

    // RULE-ACTION RELATIONSHIPS

    @Transactional
    public void associateAction(Long rid, Long aid) {

        Rule rule = findRuleById(rid);

        Action action = findActionById(aid);

        if (!Objects.equals(rule.getHid(), action.getHid())) {
            throw new IllegalArgumentException(
                    "The action must belong to the same hub as the rule"
            );
        }

        if (automationRepository.existsActionAssociation(rid, aid)) {
            throw new IllegalArgumentException(
                    "This action is already associated with the rule"
            );
        }

        automationRepository.associateAction(rid, aid);
    }

    @Transactional
    public void disassociateAction(Long rid, Long aid) {

        findRuleById(rid);

        findActionById(aid);

        validateActionAssociation(rid, aid);

        automationRepository.disassociateAction(rid, aid);
    }

    // SUPPORTING QUERIES

    public List<Map<String, Object>> findAllCustomers() {
        return automationRepository.findAllCustomers();
    }

    public List<Map<String, Object>> findAllHubs() {
        return automationRepository.findAllHubs();
    }

    public List<Map<String, Object>> findDevicesByHubId(Long hid) {

        if (hid == null || !automationRepository.existsHubById(hid)) {
            throw new IllegalArgumentException(
                    "The selected hub does not exist"
            );
        }

        return automationRepository.findDevicesByHubId(hid);
    }

    // STATISTICS

    public Map<String, Object> getStatistics() {
        return automationRepository.getStatistics();
    }

    // RULE VALIDATION

    private void validateRule(RuleForm form) {

        if (form.getRname() == null
                || form.getRname().isBlank()) {
            throw new IllegalArgumentException(
                    "Rule name is required"
            );
        }

        if (form.getRname().length() > 100) {
            throw new IllegalArgumentException(
                    "Rule name must not exceed 100 characters"
            );
        }

        if (form.getHid() == null
                || !automationRepository.existsHubById(form.getHid())) {
            throw new IllegalArgumentException(
                    "The selected hub does not exist"
            );
        }
    }

    // TRIGGER VALIDATION

    private void validateTrigger(TriggerForm form, Long hid) {

        if (form.getTriggerCondition() == null
                || form.getTriggerCondition().isBlank()) {
            throw new IllegalArgumentException(
                    "Trigger condition is required"
            );
        }

        if (form.getTriggerCondition().length() > 255) {
            throw new IllegalArgumentException(
                    "Trigger condition must not exceed 255 characters"
            );
        }

        validateDeviceInHub(form.getDid(), hid);
    }

    private void validateTriggerAssociation(Long rid, Long tid) {

        if (!automationRepository.existsTriggerAssociation(rid, tid)) {
            throw new IllegalArgumentException(
                    "The trigger is not associated with this rule"
            );
        }
    }

    // ACTION VALIDATION

    private void validateAction(ActionForm form, Long hid) {

        if (form.getActiontype() == null
                || form.getActiontype().isBlank()) {
            throw new IllegalArgumentException(
                    "Action type is required"
            );
        }

        if (form.getActiontype().length() > 100) {
            throw new IllegalArgumentException(
                    "Action type must not exceed 100 characters"
            );
        }

        validateDeviceInHub(form.getDid(), hid);
    }

    private void validateActionAssociation(Long rid, Long aid) {

        if (!automationRepository.existsActionAssociation(rid, aid)) {
            throw new IllegalArgumentException(
                    "The action is not associated with this rule"
            );
        }
    }

    // DEVICE VALIDATION

    private void validateDeviceInHub(Long did, Long hid) {

        if (did == null
                || !automationRepository.existsDeviceInHub(did, hid)) {
            throw new IllegalArgumentException(
                    "The selected device does not exist "
                            + "or does not belong to the rule's hub"
            );
        }
    }
}