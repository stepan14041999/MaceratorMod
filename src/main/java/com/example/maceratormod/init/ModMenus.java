package com.example.maceratormod.init;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.client.CrusherMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = 
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, MaceratorMod.MODID);
    
    public static final RegistryObject<MenuType<CrusherMenu>> CRUSHER_MENU = 
        MENU_TYPES.register("crusher",
            () -> IForgeMenuType.create((windowId, inv, data) -> new CrusherMenu(windowId, inv, data)));
}