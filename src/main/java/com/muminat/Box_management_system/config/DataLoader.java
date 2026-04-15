package com.muminat.Box_management_system.config;

import com.muminat.Box_management_system.enums.BoxState;
import com.muminat.Box_management_system.model.Box;
import com.muminat.Box_management_system.model.BoxItem;
import com.muminat.Box_management_system.repository.BoxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final BoxRepository boxRepository;

    @Override
    public void run(String... args) {

        if (boxRepository.count() > 0) {
            return;
        }

        // ===== BOX 1 (Empty, ready for loading) =====
        Box box1 = new Box();
        box1.setTxref("BOX0012345678901234");
        box1.setWeightLimit(500);
        box1.setBatteryCapacity(90);
        box1.setState(BoxState.IDLE);

        // ===== BOX 2 (Already loaded with items) =====
        Box box2 = new Box();
        box2.setTxref("BOX0098765432109876");
        box2.setWeightLimit(500);
        box2.setBatteryCapacity(80);
        box2.setState(BoxState.LOADED);

        BoxItem item1 = new BoxItem();
        item1.setName("item_1");
        item1.setWeight(100);
        item1.setCode("ITEM_1");
        item1.setBox(box2);

        BoxItem item2 = new BoxItem();
        item2.setName("item_2");
        item2.setWeight(150);
        item2.setCode("ITEM_2");
        item2.setBox(box2);

        box2.getItems().add(item1);
        box2.getItems().add(item2);

        // ===== BOX 3 (Low battery - should not be loadable) =====
        Box box3 = new Box();
        box3.setTxref("BOX0011223344556677");
        box3.setWeightLimit(300);
        box3.setBatteryCapacity(20);
        box3.setState(BoxState.IDLE);

        // ===== BOX 4 (In delivery) =====
        Box box4 = new Box();
        box4.setTxref("BOX0011112222333344");
        box4.setWeightLimit(400);
        box4.setBatteryCapacity(70);
        box4.setState(BoxState.DELIVERING);

        // ===== Save all =====
        boxRepository.save(box1);
        boxRepository.save(box2);
        boxRepository.save(box3);
        boxRepository.save(box4);
    }
}
