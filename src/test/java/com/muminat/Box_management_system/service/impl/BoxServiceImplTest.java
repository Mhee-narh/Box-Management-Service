package com.muminat.Box_management_system.service.impl;

import static org.junit.jupiter.api.Assertions.*;

import com.muminat.Box_management_system.dto.request.BoxItemRequest;
import com.muminat.Box_management_system.dto.request.BoxRequest;
import com.muminat.Box_management_system.dto.response.BoxResponse;
import com.muminat.Box_management_system.enums.BoxState;
import com.muminat.Box_management_system.exception.OverweightBoxException;
import com.muminat.Box_management_system.model.Box;
import com.muminat.Box_management_system.model.BoxItem;
import com.muminat.Box_management_system.repository.BoxRepository;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoxServiceImplTest {

    @Mock
    private BoxRepository boxRepository;

    @InjectMocks
    private BoxServiceImpl boxService;

    private Box box;

    @BeforeEach
    void setUp() {
        box = new Box();
        box.setId(1L);
        box.setTxref("BOX1234567890123456");
        box.setWeightLimit(500);
        box.setBatteryCapacity(80);
        box.setState(BoxState.IDLE);
        box.setItems(new ArrayList<>());
    }

    @Test
    void shouldCreateBoxSuccessfully() {
        BoxRequest request = new BoxRequest();
        request.setWeightLimit(400);
        request.setBatteryCapacity(80);

        when(boxRepository.save(any(Box.class))).thenReturn(box);

        BoxResponse response = boxService.createBox(request);

        assertNotNull(response);
        assertEquals(500, response.getWeightLimit());
        assertEquals(BoxState.IDLE, response.getState());

        verify(boxRepository).save(any(Box.class));
    }

    @Test
    void shouldThrowExceptionWhenWeightLimitExceeded() {
        BoxRequest request = new BoxRequest();
        request.setWeightLimit(600);

        assertThrows(IllegalArgumentException.class, () ->
                boxService.createBox(request)
        );
    }

    @Test
    void shouldLoadItemsSuccessfully() throws BadRequestException {

        BoxItemRequest itemRequest = new BoxItemRequest();
        itemRequest.setName("item_1");
        itemRequest.setWeight(100);
        itemRequest.setCode("ITEM_1");

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        when(boxRepository.save(any(Box.class))).thenReturn(box);

        Box result = boxService.loadItems(1L, List.of(itemRequest));

        assertEquals(BoxState.LOADED, result.getState());
        assertEquals(1, result.getItems().size());
    }

    @Test
    void shouldThrowExceptionWhenOverweight() {

        BoxItemRequest itemRequest = new BoxItemRequest();
        itemRequest.setWeight(600);

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        assertThrows(OverweightBoxException.class, () ->
                boxService.loadItems(1L, List.of(itemRequest))
        );
    }

    @Test
    void shouldThrowExceptionWhenBatteryBelow25() {

        box.setBatteryCapacity(20);

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        BoxItemRequest itemRequest = new BoxItemRequest();
        itemRequest.setWeight(100);

        assertThrows(BadRequestException.class, () ->
                boxService.loadItems(1L, List.of(itemRequest))
        );
    }

    @Test
    void shouldThrowExceptionWhenBoxNotIdle() {

        box.setState(BoxState.LOADED);

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        BoxItemRequest itemRequest = new BoxItemRequest();
        itemRequest.setWeight(100);

        assertThrows(BadRequestException.class, () ->
                boxService.loadItems(1L, List.of(itemRequest))
        );
    }


    @Test
    void shouldReturnAvailableBoxes() {

        when(boxRepository.findByStateAndBatteryCapacityGreaterThanEqual(
                BoxState.IDLE, 25))
                .thenReturn(List.of(box));

        List<BoxResponse> result = boxService.getAvailableBoxes();

        assertEquals(1, result.size());
        assertEquals(BoxState.IDLE, result.get(0).getState());
    }

    @Test
    void shouldReturnBatteryLevel() {

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        int battery = boxService.getBatteryLevel(1L);

        assertEquals(80, battery);
    }

    @Test
    void shouldStartDelivery() throws BadRequestException {

        box.setState(BoxState.LOADED);

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        when(boxRepository.save(any(Box.class))).thenReturn(box);

        BoxResponse response = boxService.startDelivery(1L);

        assertEquals(BoxState.DELIVERING, response.getState());
    }

    @Test
    void shouldFailStartDeliveryIfNotLoaded() {

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        assertThrows(BadRequestException.class, () ->
                boxService.startDelivery(1L)
        );
    }

    @Test
    void shouldMarkDelivered() throws BadRequestException {

        box.setState(BoxState.DELIVERING);

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        when(boxRepository.save(any(Box.class))).thenReturn(box);

        BoxResponse response = boxService.markDelivered(1L);

        assertEquals(BoxState.DELIVERED, response.getState());
    }

    @Test
    void shouldReturnBox() throws BadRequestException {

        box.setState(BoxState.DELIVERED);

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        when(boxRepository.save(any(Box.class))).thenReturn(box);

        BoxResponse response = boxService.returnBox(1L);

        assertEquals(BoxState.RETURNING, response.getState());
    }

    @Test
    void shouldResetBox() throws BadRequestException {

        box.setState(BoxState.RETURNING);
        box.setItems(new ArrayList<>(List.of(new BoxItem())));

        when(boxRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(box));

        when(boxRepository.save(any(Box.class))).thenReturn(box);

        BoxResponse response = boxService.resetBox(1L);

        assertEquals(BoxState.IDLE, response.getState());
        assertTrue(response.getItems().isEmpty());
    }
}