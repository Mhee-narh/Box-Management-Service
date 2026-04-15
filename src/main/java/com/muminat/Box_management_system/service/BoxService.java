package com.muminat.Box_management_system.service;


import com.muminat.Box_management_system.dto.request.BoxItemRequest;
import com.muminat.Box_management_system.dto.request.BoxRequest;
import com.muminat.Box_management_system.dto.response.BoxResponse;
import com.muminat.Box_management_system.model.Box;
import com.muminat.Box_management_system.model.BoxItem;
import org.apache.coyote.BadRequestException;

import java.util.List;

public interface BoxService {

    BoxResponse createBox(BoxRequest request);

    Box loadItems(Long boxId, List<BoxItemRequest> requests) throws BadRequestException;

    List<BoxItem> getItems(Long boxId);

    List<BoxResponse> getAvailableBoxes();

    int getBatteryLevel(Long boxId);

    BoxResponse startDelivery(Long boxId) throws BadRequestException;

    BoxResponse markDelivered(Long boxId) throws BadRequestException;

    BoxResponse returnBox(Long boxId) throws BadRequestException;

    BoxResponse resetBox(Long boxId) throws BadRequestException;
}
