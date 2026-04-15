package com.muminat.Box_management_system.controller;

import com.muminat.Box_management_system.dto.request.BoxItemRequest;
import com.muminat.Box_management_system.dto.request.BoxRequest;
import com.muminat.Box_management_system.dto.response.BoxResponse;
import com.muminat.Box_management_system.model.Box;
import com.muminat.Box_management_system.model.BoxItem;
import com.muminat.Box_management_system.service.BoxService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boxes")
@RequiredArgsConstructor
public class BoxController {

    private final BoxService boxService;

    @PostMapping
    public ResponseEntity<BoxResponse> createBox(@RequestBody BoxRequest request) {
        return ResponseEntity.ok(boxService.createBox(request));
    }

    @PostMapping("/{id}/load")
    public ResponseEntity<Box> loadItems(
            @PathVariable Long id,
            @RequestBody List<BoxItemRequest> items) throws BadRequestException {
        return ResponseEntity.ok(boxService.loadItems(id, items));
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<List<BoxItem>> getItems(@PathVariable Long id) {
        return ResponseEntity.ok(boxService.getItems(id));
    }

    @GetMapping("/available")
    public ResponseEntity<List<BoxResponse>> availableBoxes() {
        return ResponseEntity.ok(boxService.getAvailableBoxes());
    }

    @GetMapping("/{id}/battery")
    public ResponseEntity<Integer> battery(@PathVariable Long id) {
        return ResponseEntity.ok(boxService.getBatteryLevel(id));
    }

    @PostMapping("/{id}/start-delivery")
    public ResponseEntity<BoxResponse> startDelivery(@PathVariable Long id) throws BadRequestException {
        return ResponseEntity.ok(boxService.startDelivery(id));
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<BoxResponse> markDelivered(@PathVariable Long id) throws BadRequestException {
        return ResponseEntity.ok(boxService.markDelivered(id));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<BoxResponse> returnBox(@PathVariable Long id) throws BadRequestException {
        return ResponseEntity.ok(boxService.returnBox(id));
    }

    @PostMapping("/{id}/reset")
    public ResponseEntity<BoxResponse> resetBox(@PathVariable Long id) throws BadRequestException {
        return ResponseEntity.ok(boxService.resetBox(id));
    }

}
