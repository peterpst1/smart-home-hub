package com.smarthomehub.event;

import com.smarthomehub.device.DeviceService;
import com.smarthomehub.event.model.Event;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final DeviceService deviceService;

    public EventController(
            EventService eventService,
            DeviceService deviceService
    ) {
        this.eventService = eventService;
        this.deviceService = deviceService;
    }

    // LIST EVENTS
    @GetMapping
    public String listEvents(
            @RequestParam(required = false) Long did,
            @RequestParam(required = false) String category,
            Model model
    ) {

        List<Event> events = eventService.findAll(
                did,
                category
        );

        model.addAttribute("events", events);

        model.addAttribute(
                "devices",
                deviceService.findAll()
        );

        model.addAttribute("totalEvents", events.size());

        model.addAttribute("did", did);
        model.addAttribute("category", category);

        return "event/index";
    }
}