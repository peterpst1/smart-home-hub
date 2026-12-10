package com.smarthomehub.event;

import com.smarthomehub.event.model.Event;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {
    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public List<Event> findAll(Long did, String category) {
        return eventRepository.findAll(did, category);
    }

    public List<Event> findByDeviceId(Long did) {
        return eventRepository.findByDeviceId(did);
    }
}