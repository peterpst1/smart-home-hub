package com.smarthomehub.customer;

import com.smarthomehub.customer.dto.HubForm;
import com.smarthomehub.customer.dto.SubscriptionForm;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/subscriptions")
public class SubscriptionController {

    private final CustomerService customerService;

    public SubscriptionController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // SUBSCRIPTION LISTING

    @GetMapping
    public String listSubscriptions(
            @RequestParam(required = false) Long cid,
            @RequestParam(required = false) Long pid,
            Model model) {

        model.addAttribute("hubs",
                customerService.findAllHubs(cid, pid));

        model.addAttribute("customers",
                customerService.findAllCustomers());

        model.addAttribute("plans",
                customerService.findAllPlans());

        model.addAttribute("stats",
                customerService.getSubscriptionStatistics());

        model.addAttribute("cid", cid);
        model.addAttribute("pid", pid);

        HubForm hubForm = new HubForm();
        hubForm.setCid(cid);
        hubForm.setPid(pid);

        model.addAttribute("hubForm", hubForm);

        model.addAttribute("subscriptionForm",
                new SubscriptionForm());

        return "subscription/index";
    }

    // HUB REGISTRATION

    @PostMapping
    public String createSubscription(
            @Valid @ModelAttribute("hubForm") HubForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            addValidationError(bindingResult, redirectAttributes);

            return "redirect:/subscriptions";
        }

        try {
            customerService.createHub(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Hub registered and subscription assigned successfully."
            );

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/subscriptions";
    }

    // SUBSCRIPTION UPDATE

    @PostMapping("/{hid}/edit")
    public String updateSubscription(
            @PathVariable Long hid,
            @Valid @ModelAttribute("subscriptionForm")
            SubscriptionForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            addValidationError(bindingResult, redirectAttributes);

            return "redirect:/subscriptions";
        }

        try {
            customerService.updateSubscription(hid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Subscription plan updated successfully."
            );

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/subscriptions";
    }

    // HUB DELETION

    @PostMapping("/{hid}/delete")
    public String deleteSubscription(
            @PathVariable Long hid,
            RedirectAttributes redirectAttributes) {

        try {
            customerService.deleteHub(hid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Hub and its subscription deleted successfully."
            );

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/subscriptions";
    }

    private void addValidationError(
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        String message = bindingResult.getAllErrors()
                .get(0)
                .getDefaultMessage();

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