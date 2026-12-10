package com.smarthomehub.device;

import com.smarthomehub.device.dto.DeviceForm;
import com.smarthomehub.device.model.Device;
import com.smarthomehub.device.model.SmartCamera;
import com.smarthomehub.device.model.SmartLock;
import com.smarthomehub.device.model.Thermostat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    // QUERY DEVICES
    public List<Device> findAll() {
        return deviceRepository.findAll();
    }

    public List<Device> findAll(
            String keyword,
            String category,
            String status
    ) {
        return deviceRepository.findAll(
                keyword,
                category,
                status
        );
    }

    public Device findById(Long did) {
        return deviceRepository.findById(did)
                .orElseThrow(() -> new NoSuchElementException(
                        "Device not found: " + did
                ));
    }

    public List<Map<String, Object>> findAllHubs() {
        return deviceRepository.findAllHubs();
    }

    // CREATE DEVICE
    @Transactional
    public Long createDevice(DeviceForm form) {

        validateDevice(form);

        Long did = deviceRepository.insertDevice(form);

        switch (form.getCategory()) {

            case "CAMERA" ->
                    deviceRepository.insertSmartCamera(did, form);

            case "LOCK" ->
                    deviceRepository.insertSmartLock(did, form);

            case "THERMOSTAT" ->
                    deviceRepository.insertThermostat(did, form);

            default -> throw new IllegalArgumentException(
                    "Invalid device category"
            );
        }

        return did;
    }

    @Transactional
    public void updateDevice(Long did, DeviceForm form) {

        Device existingDevice = findById(did);

        if (!existingDevice.getCategory().equals(form.getCategory())) {
            throw new IllegalArgumentException(
                    "The category of an existing device cannot be changed"
            );
        }

        validateDevice(form);

        if (!existingDevice.getHid().equals(form.getHid())
                && deviceRepository.hasAutomationRulesOutsideHub(
                        did,
                        form.getHid()
                )) {

            throw new IllegalArgumentException(
                    "Cannot change the device's hub because it is "
                            + "associated with automation rules in another hub. "
                            + "Remove those associations first."
            );
        }

        deviceRepository.updateDevice(did, form);

        switch (form.getCategory()) {

            case "CAMERA" ->
                    deviceRepository.updateSmartCamera(did, form);

            case "LOCK" ->
                    deviceRepository.updateSmartLock(did, form);

            case "THERMOSTAT" ->
                    deviceRepository.updateThermostat(did, form);

            default ->
                    throw new IllegalArgumentException(
                            "Invalid device category"
                    );
        }
    }

    // DELETE DEVICE
    @Transactional
    public void deleteDevice(Long did) {

        int affectedRows = deviceRepository.deleteById(did);

        if (affectedRows == 0) {
            throw new NoSuchElementException(
                    "Device not found: " + did
            );
        }
    }

    // PREPARE DEVICE EDITING FORM
    public DeviceForm getDeviceForm(Long did) {

        Device device = findById(did);

        DeviceForm form = new DeviceForm();

        form.setDevname(device.getDevname());
        form.setStatus(device.getStatus());
        form.setCategory(device.getCategory());
        form.setHid(device.getHid());

        if (device instanceof SmartCamera camera) {

            form.setResolution(camera.getResolution());
            form.setViewfield(camera.getViewfield());

        } else if (device instanceof SmartLock lock) {

            form.setLocktype(lock.getLocktype());
            form.setBatterylevel(lock.getBatterylevel());

        } else if (device instanceof Thermostat thermostat) {

            form.setMintemp(thermostat.getMintemp());
            form.setMaxtemp(thermostat.getMaxtemp());
        }

        return form;
    }

    // VALIDATION
    private void validateDevice(DeviceForm form) {

        if (form.getDevname() == null ||
                form.getDevname().isBlank()) {

            throw new IllegalArgumentException(
                    "Device name is required"
            );
        }

        if (!"ONLINE".equals(form.getStatus()) &&
                !"OFFLINE".equals(form.getStatus())) {

            throw new IllegalArgumentException(
                    "Invalid device status"
            );
        }

        if (form.getCategory() == null) {
            throw new IllegalArgumentException(
                    "Device category is required"
            );
        }

        if (form.getHid() == null ||
                !deviceRepository.existsHubById(form.getHid())) {

            throw new IllegalArgumentException(
                    "Selected hub does not exist"
            );
        }

        validateSubtype(form);
    }

    private void validateSubtype(DeviceForm form) {

        switch (form.getCategory()) {

            case "CAMERA" -> validateSmartCamera(form);

            case "LOCK" -> validateSmartLock(form);

            case "THERMOSTAT" -> validateThermostat(form);

            default -> throw new IllegalArgumentException(
                    "Invalid device category"
            );
        }
    }

    private void validateSmartCamera(DeviceForm form) {

        if (form.getResolution() == null ||
                form.getResolution().isBlank()) {

            throw new IllegalArgumentException(
                    "Camera resolution is required"
            );
        }

        BigDecimal viewfield = form.getViewfield();

        if (viewfield == null ||
                viewfield.compareTo(BigDecimal.ZERO) <= 0 ||
                viewfield.compareTo(BigDecimal.valueOf(360)) > 0) {

            throw new IllegalArgumentException(
                    "Field of view must be greater than 0 " +
                    "and at most 360 degrees"
            );
        }
    }

    private void validateSmartLock(DeviceForm form) {

        if (form.getLocktype() == null ||
                form.getLocktype().isBlank()) {

            throw new IllegalArgumentException(
                    "Lock type is required"
            );
        }

        BigDecimal batterylevel = form.getBatterylevel();

        if (batterylevel == null ||
                batterylevel.compareTo(BigDecimal.ZERO) < 0 ||
                batterylevel.compareTo(BigDecimal.valueOf(100)) > 0) {

            throw new IllegalArgumentException(
                    "Battery level must be between 0 and 100"
            );
        }
    }

    private void validateThermostat(DeviceForm form) {

        BigDecimal mintemp = form.getMintemp();
        BigDecimal maxtemp = form.getMaxtemp();

        if (mintemp == null || maxtemp == null) {

            throw new IllegalArgumentException(
                    "Minimum and maximum temperatures are required"
            );
        }

        if (mintemp.compareTo(maxtemp) > 0) {

            throw new IllegalArgumentException(
                    "Minimum temperature cannot exceed " +
                    "maximum temperature"
            );
        }
    }
}