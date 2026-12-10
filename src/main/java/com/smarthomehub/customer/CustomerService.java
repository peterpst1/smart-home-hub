package com.smarthomehub.customer;

import com.smarthomehub.customer.dto.CustomerForm;
import com.smarthomehub.customer.dto.HubForm;
import com.smarthomehub.customer.dto.SubscriptionForm;
import com.smarthomehub.customer.model.Customer;
import com.smarthomehub.customer.model.Hub;
import com.smarthomehub.customer.model.Plan;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // CUSTOMER QUERIES

    public List<Customer> findAllCustomers() {
        return customerRepository.findAllCustomers();
    }

    public List<Customer> findAllCustomers(
            String keyword, String status) {

        return customerRepository.findAllCustomers(keyword, status);
    }

    public Customer findCustomerById(Long cid) {
        return customerRepository.findCustomerById(cid)
                .orElseThrow(() -> new NoSuchElementException(
                        "Customer not found: " + cid
                ));
    }

    public CustomerForm getCustomerForm(Long cid) {
        Customer customer = findCustomerById(cid);

        CustomerForm form = new CustomerForm();

        form.setName(customer.getName());
        form.setAddress(customer.getAddress());
        form.setEmail(customer.getEmail());

        return form;
    }

    // CUSTOMER MUTATIONS

    @Transactional
    public Long createCustomer(CustomerForm form) {
        validateCustomer(form);

        if (customerRepository.existsCustomerByEmail(form.getEmail())) {
            throw new IllegalArgumentException(
                    "This email address is already registered."
            );
        }

        try {
            return customerRepository.insertCustomer(form);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException(
                    "This email address is already registered.", ex
            );
        }
    }

    @Transactional
    public void updateCustomer(Long cid, CustomerForm form) {
        findCustomerById(cid);

        validateCustomer(form);

        if (customerRepository.existsCustomerByEmailExcludingId(
                form.getEmail(), cid)) {

            throw new IllegalArgumentException(
                    "This email address is already used by another customer."
            );
        }

        try {
            customerRepository.updateCustomer(cid, form);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException(
                    "This email address is already used by another customer.",
                    ex
            );
        }
    }

    @Transactional
    public void deleteCustomer(Long cid) {
        Customer customer = findCustomerById(cid);

        if (customer.getHubCount() > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete this customer because they own one or "
                            + "more hubs. Remove their hubs first."
            );
        }

        try {
            customerRepository.deleteCustomer(cid);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "Cannot delete this customer because related records exist.",
                    ex
            );
        }
    }

    // HUB QUERIES

    public List<Hub> findAllHubs() {
        return customerRepository.findAllHubs();
    }

    public List<Hub> findAllHubs(Long cid, Long pid) {
        return customerRepository.findAllHubs(cid, pid);
    }

    public List<Hub> findHubsByCustomerId(Long cid) {
        findCustomerById(cid);

        return customerRepository.findHubsByCustomerId(cid);
    }

    public Hub findHubById(Long hid) {
        return customerRepository.findHubById(hid)
                .orElseThrow(() -> new NoSuchElementException(
                        "Hub not found: " + hid
                ));
    }

    // HUB MUTATIONS

    @Transactional
    public Long createHub(HubForm form) {
        validateHub(form);

        return customerRepository.insertHub(form);
    }

    @Transactional
    public void deleteHub(Long hid) {
        Hub hub = findHubById(hid);

        if (hub.getDeviceCount() > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete this hub because it contains devices. "
                            + "Remove or reassign its devices first."
            );
        }

        if (hub.getRuleCount() > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete this hub because it contains automation "
                            + "rules. Remove its rules first."
            );
        }

        try {
            customerRepository.deleteHub(hid);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "Cannot delete this hub because related records exist.",
                    ex
            );
        }
    }

    // SUBSCRIPTION MANAGEMENT

    public SubscriptionForm getSubscriptionForm(Long hid) {
        Hub hub = findHubById(hid);

        SubscriptionForm form = new SubscriptionForm();

        form.setPid(hub.getPid());

        return form;
    }

    @Transactional
    public void updateSubscription(
            Long hid, SubscriptionForm form) {

        findHubById(hid);

        validatePlan(form.getPid());

        customerRepository.updateSubscription(hid, form);
    }

    // PLAN QUERIES

    public List<Plan> findAllPlans() {
        return customerRepository.findAllPlans();
    }

    public Plan findPlanById(Long pid) {
        return customerRepository.findPlanById(pid)
                .orElseThrow(() -> new NoSuchElementException(
                        "Subscription plan not found: " + pid
                ));
    }

    // STATISTICS

    public Map<String, Object> getCustomerStatistics() {
        return customerRepository.getCustomerStatistics();
    }

    public Map<String, Object> getSubscriptionStatistics() {
        return customerRepository.getSubscriptionStatistics();
    }

    // CUSTOMER VALIDATION

    private void validateCustomer(CustomerForm form) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        if (form.getName().length() > 100) {
            throw new IllegalArgumentException(
                    "Customer name cannot exceed 100 characters."
            );
        }

        if (form.getAddress() == null || form.getAddress().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer address is required."
            );
        }

        if (form.getAddress().length() > 255) {
            throw new IllegalArgumentException(
                    "Customer address cannot exceed 255 characters."
            );
        }

        if (form.getEmail() == null || form.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer email is required."
            );
        }

        if (form.getEmail().length() > 255) {
            throw new IllegalArgumentException(
                    "Customer email cannot exceed 255 characters."
            );
        }

        form.setName(form.getName().trim());
        form.setAddress(form.getAddress().trim());
        form.setEmail(form.getEmail().trim());
    }

    // HUB VALIDATION

    private void validateHub(HubForm form) {
        if (form.getLocation() == null
                || form.getLocation().isBlank()) {

            throw new IllegalArgumentException(
                    "Hub location is required."
            );
        }

        if (form.getLocation().length() > 255) {
            throw new IllegalArgumentException(
                    "Hub location cannot exceed 255 characters."
            );
        }

        if (form.getDate() == null) {
            throw new IllegalArgumentException(
                    "Registration date is required."
            );
        }

        if (form.getDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Registration date cannot be in the future."
            );
        }

        if (form.getCid() == null
                || !customerRepository.existsCustomerById(form.getCid())) {

            throw new IllegalArgumentException(
                    "The selected customer does not exist."
            );
        }

        validatePlan(form.getPid());

        form.setLocation(form.getLocation().trim());
    }

    // PLAN VALIDATION

    private void validatePlan(Long pid) {
        if (pid == null
                || !customerRepository.existsPlanById(pid)) {

            throw new IllegalArgumentException(
                    "The selected subscription plan does not exist."
            );
        }
    }
}