package com.vestalihy.item;

import net.minecraft.world.item.Item;

/**
 * ПЗРК 9К333 «Верба» — ручной предмет: игрок держит его в руках и запускает ракету 9М340 с рук.
 * Один класс на три варианта (незаряженный / заряженный / ракета-боеприпас),
 * логика различается по id предмета. В инвентаре/руках — обычная Java-модель
 * (models/item/verba.json), как у Тубусов; летящая ракета — GeckoLib-энтити.
 */
public class VerbaItem extends Item {
    public VerbaItem(Item.Properties properties) {
        super(properties);
    }
}
