package com.destinedtowander.hestia.common.index;

import com.destinedtowander.hestia.common.items.ClaimTesterItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.destinedtowander.hestia.Hestia.MODID;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    // Creates a new food item with the id "hestia:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> CLAIM_TESTER;

    static {
        CLAIM_TESTER = ITEMS.registerItem("claim_tester", ClaimTesterItem::new);
    }

    public static void register() {

    }
}
