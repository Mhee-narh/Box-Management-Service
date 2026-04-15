package com.muminat.Box_management_system.service.impl;

import com.muminat.Box_management_system.dto.request.BoxItemRequest;
import com.muminat.Box_management_system.dto.request.BoxRequest;
import com.muminat.Box_management_system.dto.response.BoxResponse;
import com.muminat.Box_management_system.enums.BoxState;
import com.muminat.Box_management_system.exception.BoxNotFoundException;
import com.muminat.Box_management_system.exception.OverweightBoxException;
import com.muminat.Box_management_system.model.Box;
import com.muminat.Box_management_system.model.BoxItem;
import com.muminat.Box_management_system.repository.BoxRepository;
import com.muminat.Box_management_system.service.BoxService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BoxServiceImpl implements BoxService {

    private final BoxRepository boxRepository;

    @Override
    public BoxResponse createBox(BoxRequest request) {

        if (request.getWeightLimit() > 500) {
            throw new IllegalArgumentException("Weight limit cannot exceed 500g");
        }

        Box box = new Box();
        box.setTxref(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        box.setWeightLimit(request.getWeightLimit());
        box.setBatteryCapacity(request.getBatteryCapacity());
        box.setState(BoxState.IDLE);

        Box saved = boxRepository.save(box);

        return mapToResponse(saved);
    }

    private BoxResponse mapToResponse(Box box) {
        return BoxResponse.builder()
                .id(box.getId())
                .txref(box.getTxref())
                .weightLimit(box.getWeightLimit())
                .batteryCapacity(box.getBatteryCapacity())
                .state(box.getState())
                .items(box.getItems())
                .build();
    }



    @Override
    public Box loadItems(Long boxId, List<BoxItemRequest> requests) throws BadRequestException {

        Box box = getBoxOrThrow(boxId);

        validateLoadingAllowed(box);

        int newItemsWeight = requests.stream()
                .mapToInt(BoxItemRequest::getWeight)
                .sum();

        int currentWeight = box.getItems().stream()
                .mapToInt(BoxItem::getWeight)
                .sum();

        if (currentWeight + newItemsWeight > box.getWeightLimit()) {
            throw new OverweightBoxException(
                    "Weight limit exceeded. Current: " + currentWeight +
                            ", Incoming: " + newItemsWeight +
                            ", Limit: " + box.getWeightLimit()
            );
        }

        box.setState(BoxState.LOADING);
        log.info("Box {} is currently LOADING. Battery: {}%, Current weight: {}g",
                box.getId(),
                box.getBatteryCapacity(),
                currentWeight
        );

        List<BoxItem> items = requests.stream().map(req -> {
            BoxItem item = new BoxItem();
            item.setWeight(req.getWeight());
            item.setName(req.getName());
            item.setCode(req.getCode());
            item.setBox(box);
            return item;
        }).toList();

        box.getItems().addAll(items);

        box.setState(BoxState.LOADED);
        log.info("Box {} successfully LOADED with {} items. Total weight now: {}g",
                box.getId(),
                requests.size(),
                currentWeight + newItemsWeight
        );

        return boxRepository.save(box);
    }

    private void validateLoadingAllowed(Box box) throws BadRequestException {

        if (box.getBatteryCapacity() < 25) {
            throw new BadRequestException("Battery below 25%");
        }

        if (box.getState() != BoxState.IDLE) {
            throw new BadRequestException("Box not in IDLE state");
        }
    }

    @Override
    public List<BoxItem> getItems(Long boxId) {
        return getBoxOrThrow(boxId).getItems();
    }

    @Override
    public List<BoxResponse> getAvailableBoxes() {
        return boxRepository
                .findByStateAndBatteryCapacityGreaterThanEqual(BoxState.IDLE, 25)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public int getBatteryLevel(Long boxId) {
        return getBoxOrThrow(boxId).getBatteryCapacity();
    }

    @Override
    public BoxResponse startDelivery(Long boxId) throws BadRequestException {
        Box box = getBoxOrThrow(boxId);

        if (box.getState() != BoxState.LOADED) {
            throw new BadRequestException("Box must be LOADED to start delivery");
        }

        box.setState(BoxState.DELIVERING);

        log.info("Box {} is now DELIVERING", box.getId());

        return mapToResponse(boxRepository.save(box));
    }

    @Override
    public BoxResponse markDelivered(Long boxId) throws BadRequestException {
        Box box = getBoxOrThrow(boxId);

        if (box.getState() != BoxState.DELIVERING) {
            throw new BadRequestException("Box must be DELIVERING");
        }

        box.setState(BoxState.DELIVERED);

        log.info("Box {} has been DELIVERED", box.getId());

        return mapToResponse(boxRepository.save(box));
    }

    @Override
    public BoxResponse returnBox(Long boxId) throws BadRequestException {
        Box box = getBoxOrThrow(boxId);

        if (box.getState() != BoxState.DELIVERED) {
            throw new BadRequestException("Box must be DELIVERED");
        }

        box.setState(BoxState.RETURNING);

        log.info("Box {} is RETURNING", box.getId());

        return mapToResponse(boxRepository.save(box));
    }

    @Override
    public BoxResponse resetBox(Long boxId) throws BadRequestException {
        Box box = getBoxOrThrow(boxId);

        if (box.getState() != BoxState.RETURNING) {
            throw new BadRequestException("Box must be RETURNING");
        }

        box.setState(BoxState.IDLE);
        box.getItems().clear();

        log.info("Box {} is now IDLE and ready", box.getId());

        return mapToResponse(boxRepository.save(box));
    }


    private Box getBoxOrThrow(Long id) {
        return boxRepository.findByIdWithItems(id)
                .orElseThrow(() -> new BoxNotFoundException("Box not found"));
    }
}
