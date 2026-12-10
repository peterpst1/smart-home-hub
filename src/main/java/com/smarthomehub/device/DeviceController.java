package com.smarthomehub.device;

import com.smarthomehub.device.dto.DeviceForm;
import com.smarthomehub.device.model.Device;
import com.smarthomehub.event.EventService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/devices")
public class DeviceController {
    private final DeviceService deviceService;
    private final EventService eventService;

    public DeviceController(
            DeviceService deviceService,
            EventService eventService
    ) {
        this.deviceService = deviceService;
        this.eventService = eventService;
    }

    // LIST DEVICES
    @GetMapping
    public String listDevices(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            Model model
    ) {

        List<Device> devices = deviceService.findAll(
                keyword,
                category,
                status
        );

        List<Device> allDevices = deviceService.findAll();

        long onlineDevices = allDevices.stream()
                .filter(device -> "ONLINE".equals(device.getStatus()))
                .count();

        long offlineDevices = allDevices.stream()
                .filter(device -> "OFFLINE".equals(device.getStatus()))
                .count();

        model.addAttribute("devices", devices);
        model.addAttribute("totalDevices", allDevices.size());
        model.addAttribute("onlineDevices", onlineDevices);
        model.addAttribute("offlineDevices", offlineDevices);

        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("status", status);

        return "device/index";
    }

    // SHOW CREATE FORM
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("deviceForm", new DeviceForm());

        prepareForm(model, false, null);

        return "device/form";
    }

    // CREATE DEVICE
    @PostMapping
    public String createDevice(
            @Valid @ModelAttribute("deviceForm") DeviceForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            prepareForm(model, false, null);

            return "device/form";
        }

        try {

            Long did = deviceService.createDevice(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Device created successfully."
            );

            return "redirect:/devices/" + did;

        } catch (IllegalArgumentException ex) {

            bindingResult.reject(
                    "device.invalid",
                    ex.getMessage()
            );

            prepareForm(model, false, null);

            return "device/form";
        }
    }

    @GetMapping("/{did}")
    public String showDevice(
            @PathVariable Long did,
            Model model
    ) {

        Device device = deviceService.findById(did);

        model.addAttribute("device", device);

        model.addAttribute(
                "events",
                eventService.findByDeviceId(did)
        );

        return "device/details";
    }

    // SHOW EDIT FORM
    @GetMapping("/{did}/edit")
    public String showEditForm(
            @PathVariable Long did,
            Model model
    ) {

        DeviceForm form = deviceService.getDeviceForm(did);

        model.addAttribute("deviceForm", form);

        prepareForm(model, true, did);

        return "device/form";
    }

    // UPDATE DEVICE
    @PostMapping("/{did}/edit")
    public String updateDevice(
            @PathVariable Long did,
            @Valid @ModelAttribute("deviceForm") DeviceForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (bindingResult.hasErrors()) {

            prepareForm(model, true, did);

            return "device/form";
        }

        try {

            deviceService.updateDevice(did, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Device updated successfully."
            );

            return "redirect:/devices/" + did;

        } catch (IllegalArgumentException ex) {

            bindingResult.reject(
                    "device.invalid",
                    ex.getMessage()
            );

            prepareForm(model, true, did);

            return "device/form";
        }
    }

    // DELETE DEVICE
    @PostMapping("/{did}/delete")
    public String deleteDevice(
            @PathVariable Long did,
            RedirectAttributes redirectAttributes
    ) {

        deviceService.deleteDevice(did);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Device deleted successfully."
        );

        return "redirect:/devices";
    }

    @ExceptionHandler(NoSuchElementException.class)
    public void handleNotFound(NoSuchElementException ex) {

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                ex
        );
    }

    private void prepareForm(
            Model model,
            boolean editMode,
            Long did
    ) {

        model.addAttribute("hubs", deviceService.findAllHubs());
        model.addAttribute("editMode", editMode);
        model.addAttribute("did", did);
    }
}