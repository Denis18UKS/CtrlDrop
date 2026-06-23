package org.user.ctrldrop;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@Mod(CDrop.MODID)
public class CDrop {

    public static final String MODID = "ctrldrop";

    private static boolean wasKeyDropPressed = false;

    public CDrop() {
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;

            if (player == null || mc.screen != null) return;

            boolean shiftDown = mc.options.keyShift.isDown();
            boolean dropDown = mc.options.keyDrop.isDown();

            // Определяем момент нажатия клавиши drop (переход из отжатого в нажатое состояние)
            boolean dropJustPressed = dropDown && !wasKeyDropPressed;

            // Сбрасываем флаг, когда клавиша отпущена
            if (!dropDown) {
                wasKeyDropPressed = false;
            }

            if (shiftDown && dropJustPressed) {
                wasKeyDropPressed = true; // Запоминаем, что обработали нажатие

                ItemStack stack = player.getMainHandItem();

                if (stack.isEmpty()) return;

                // Сохраняем копию стака
                ItemStack stackToDrop = stack.copy();

                // Убираем предмет из руки
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                // Выбрасываем весь стак целиком
                player.drop(stackToDrop, false);
            }
        }
    }
}