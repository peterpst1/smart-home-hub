package com.smarthomehub.customer;

import com.smarthomehub.customer.dto.CustomerForm;
import com.smarthomehub.customer.model.Customer;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // CUSTOMER LISTING

    @GetMapping
    public String listCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            Model model) {

        model.addAttribute("customers",
                customerService.findAllCustomers(keyword, status));

        model.addAttribute("stats",
                customerService.getCustomerStatistics());

        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);

        return "customer/index";
    }

    // CUSTOMER DETAILS

    @GetMapping("/{cid}")
    public String showCustomer(
            @PathVariable Long cid,
            Model model) {

        Customer customer = customerService.findCustomerById(cid);

        model.addAttribute("customer", customer);

        model.addAttribute("hubs",
                customerService.findHubsByCustomerId(cid));

        return "customer/details";
    }

    // CUSTOMER CREATION

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("customerForm", new CustomerForm());

        prepareForm(model, false, null);

        return "customer/form";
    }

    @PostMapping
    public String createCustomer(
            @Valid @ModelAttribute("customerForm") CustomerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            prepareForm(model, false, null);
            return "customer/form";
        }

        try {
            Long cid = customerService.createCustomer(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Customer created successfully."
            );

            return "redirect:/customers/" + cid;

        } catch (IllegalArgumentException ex) {
            bindingResult.reject(
                    "customer.invalid",
                    ex.getMessage()
            );

            prepareForm(model, false, null);

            return "customer/form";
        }
    }

    // CUSTOMER UPDATE

    @GetMapping("/{cid}/edit")
    public String showEditForm(
            @PathVariable Long cid,
            Model model) {

        model.addAttribute("customerForm",
                customerService.getCustomerForm(cid));

        prepareForm(model, true, cid);

        return "customer/form";
    }

    @PostMapping("/{cid}/edit")
    public String updateCustomer(
            @PathVariable Long cid,
            @Valid @ModelAttribute("customerForm") CustomerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            prepareForm(model, true, cid);
            return "customer/form";
        }

        try {
            customerService.updateCustomer(cid, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Customer updated successfully."
            );

            return "redirect:/customers/" + cid;

        } catch (IllegalArgumentException ex) {
            bindingResult.reject(
                    "customer.invalid",
                    ex.getMessage()
            );

            prepareForm(model, true, cid);

            return "customer/form";
        }
    }

    // CUSTOMER DELETION

    @PostMapping("/{cid}/delete")
    public String deleteCustomer(
            @PathVariable Long cid,
            RedirectAttributes redirectAttributes) {

        try {
            customerService.deleteCustomer(cid);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Customer deleted successfully."
            );

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/customers";
    }

    private void prepareForm(
            Model model,
            boolean editMode,
            Long cid) {

        model.addAttribute("editMode", editMode);
        model.addAttribute("cid", cid);

        if (editMode) {
            model.addAttribute("customer",
                    customerService.findCustomerById(cid));
        }
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleNotFound(NoSuchElementException ex) {
    }
}