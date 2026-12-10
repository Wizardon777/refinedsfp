[1mdiff --git a/src/main/java/com/wizardon007/refinedsfp/blockentity/GateAndJunctionFormerBlockEntity.java b/src/main/java/com/wizardon007/refinedsfp/blockentity/GateAndJunctionFormerBlockEntity.java[m
[1mindex 440ced9..060f196 100644[m
[1m--- a/src/main/java/com/wizardon007/refinedsfp/blockentity/GateAndJunctionFormerBlockEntity.java[m
[1m+++ b/src/main/java/com/wizardon007/refinedsfp/blockentity/GateAndJunctionFormerBlockEntity.java[m
[36m@@ -5,25 +5,33 @@[m [mimport com.wizardon007.refinedsfp.registry.ModItems;[m
 import com.wizardon007.refinedsfp.util.SidedResourceHandler;[m
 import net.minecraft.core.BlockPos;[m
 import net.minecraft.core.Direction;[m
[31m-import net.neoforged.neoforge.transfer.ResourceHandler;[m
[31m-import org.jetbrains.annotations.Nullable;[m
[32m+[m[32mimport net.minecraft.core.registries.BuiltInRegistries;[m
[32m+[m[32mimport net.minecraft.resources.Identifier;[m
[32m+[m[32mimport net.minecraft.world.item.Item;[m
 import net.minecraft.world.item.ItemStack;[m
 import net.minecraft.world.item.Items;[m
 import net.minecraft.world.level.Level;[m
 import net.minecraft.world.level.block.state.BlockState;[m
 import net.minecraft.world.level.storage.ValueInput;[m
 import net.minecraft.world.level.storage.ValueOutput;[m
[32m+[m[32mimport net.neoforged.neoforge.transfer.ResourceHandler;[m
 import net.neoforged.neoforge.transfer.item.ItemResource;[m
 import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;[m
[32m+[m[32mimport org.jetbrains.annotations.Nullable;[m
 [m
 public class GateAndJunctionFormerBlockEntity extends BaseMachineBlockEntity {[m
[31m-    // Slot 0: Silicon Wafer, Slot 1: Copper Ingot, Slot 2: Binned Wafer[m
[32m+[m[32m    public static final Identifier RS_BASIC_PROCESSOR_ID = Identifier.fromNamespaceAndPath("refinedstorage", "basic_processor");[m
[32m+[m[32m    public static final Identifier RS_CONSTRUCTION_CORE_ID = Identifier.fromNamespaceAndPath("refinedstorage", "construction_core");[m
[32m+[m[32m    public static final Identifier RS_DESTRUCTION_CORE_ID = Identifier.fromNamespaceAndPath("refinedstorage", "destruction_core");[m
[32m+[m
[32m+[m[32m    // Slot 0: Silicon Wafer / Basic Processor, Slot 1: Copper Ingot / Glowstone Dust / Quartz, Slot 2: Output[m
     private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {[m
         @Override[m
         public boolean isValid(int index, ItemResource resource) {[m
[32m+[m[32m            Item basicProc = BuiltInRegistries.ITEM.getValue(RS_BASIC_PROCESSOR_ID);[m
             return switch (index) {[m
[31m-                case 0 -> resource.is(ModItems.SILICON_WAFER.get());[m
[31m-                case 1 -> resource.is(Items.COPPER_INGOT);[m
[32m+[m[32m                case 0 -> resource.is(ModItems.SILICON_WAFER.get()) || (basicProc != null && resource.is(basicProc));[m
[32m+[m[32m                case 1 -> resource.is(Items.COPPER_INGOT) || resource.is(Items.GLOWSTONE_DUST) || resource.is(Items.QUARTZ);[m
                 default -> false;[m
             };[m
         }[m
[36m@@ -45,7 +53,10 @@[m [mpublic class GateAndJunctionFormerBlockEntity extends BaseMachineBlockEntity {[m
     }[m
 [m
     @Override[m
[31m-    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction s) { return new SidedResourceHandler<>(itemHandler, getWorldSideMode(s), i -> i < 2, i -> i == 2); }[m
[32m+[m[32m    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction s) {[m
[32m+[m[32m        return new SidedResourceHandler<>(itemHandler, getWorldSideMode(s), i -> i < 2, i -> i == 2);[m
[32m+[m[32m    }[m
[32m+[m
     @Override[m
     public ItemStacksResourceHandler getMachineItems() {[m
         return itemHandler;[m
[36m@@ -53,7 +64,8 @@[m [mpublic class GateAndJunctionFormerBlockEntity extends BaseMachineBlockEntity {[m
 [m
     public static void serverTick(Level level, BlockPos pos, BlockState state, GateAndJunctionFormerBlockEntity be) {[m
         be.tickAutoIO();[m
[31m-        if (!be.canProcess()) {[m
[32m+[m[32m        ItemStack result = be.getRecipeResult();[m
[32m+[m[32m        if (result.isEmpty() || !be.canAcceptOutput(result)) {[m
             if (be.progress > 0) {[m
                 be.progress = 0;[m
                 be.setChanged();[m
[36m@@ -64,35 +76,59 @@[m [mpublic class GateAndJunctionFormerBlockEntity extends BaseMachineBlockEntity {[m
         if (be.consumeEnergyForTick()) {[m
             be.progress++;[m
             if (be.progress >= be.getEffectiveMaxProgress()) {[m
[31m-                be.finishProcess();[m
[32m+[m[32m                be.finishProcess(result);[m
                 be.progress = 0;[m
             }[m
             be.setChanged();[m
         }[m
     }[m
 [m
[31m-    private boolean canProcess() {[m
[31m-        boolean hasInputs = itemHandler.getResource(0).is(ModItems.SILICON_WAFER.get())[m
[31m-            && itemHandler.getAmountAsInt(0) >= 1[m
[31m-            && itemHandler.getResource(1).is(Items.COPPER_INGOT)[m
[31m-            && itemHandler.getAmountAsInt(1) >= 1;[m
[32m+[m[32m    private ItemStack getRecipeResult() {[m
[32m+[m[32m        if (itemHandler.getAmountAsInt(0) < 1 || itemHandler.getAmountAsInt(1) < 1) {[m
[32m+[m[32m            return ItemStack.EMPTY;[m
[32m+[m[32m        }[m
[32m+[m[32m        ItemResource in0 = itemHandler.getResource(0);[m
[32m+[m[32m        ItemResource in1 = itemHandler.getResource(1);[m
[32m+[m
[32m+[m[32m        if (in0.is(ModItems.SILICON_WAFER.get()) && in1.is(Items.COPPER_INGOT)) {[m
[32m+[m[32m            return new ItemStack(ModItems.BINNED_WAFER.get(), 1);[m
[32m+[m[32m        }[m
 [m
[31m-        if (!hasInputs) return false;[m
[32m+[m[32m        Item basicProc = BuiltInRegistries.ITEM.getValue(RS_BASIC_PROCESSOR_ID);[m
[32m+[m[32m        if (basicProc != null && in0.is(basicProc)) {[m
[32m+[m[32m            Identifier targetId = null;[m
[32m+[m[32m            if (in1.is(Items.GLOWSTONE_DUST)) {[m
[32m+[m[32m                targetId = RS_CONSTRUCTION_CORE_ID;[m
[32m+[m[32m            } else if (in1.is(Items.QUARTZ)) {[m
[32m+[m[32m                targetId = RS_DESTRUCTION_CORE_ID;[m
[32m+[m[32m            }[m
[32m+[m[32m            if (targetId != null) {[m
[32m+[m[32m                Item out = BuiltInRegistries.ITEM.getValue(targetId);[m
[32m+[m[32m                return out != null ? new ItemStack(out, 1) : ItemStack.EMPTY;[m
[32m+[m[32m            }[m
[32m+[m[32m        }[m
[32m+[m[32m        return ItemStack.EMPTY;[m
[32m+[m[32m    }[m
 [m
[32m+[m[32m    private boolean canAcceptOutput(ItemStack result) {[m
         ItemResource currentOut = itemHandler.getResource(2);[m
         int currentAmt = itemHandler.getAmountAsInt(2);[m
[31m-        return currentOut.isEmpty() || (currentOut.is(ModItems.BINNED_WAFER.get()) && currentAmt + 1 <= 64);[m
[32m+[m[32m        if (currentOut.isEmpty()) return true;[m
[32m+[m[32m        if (!currentOut.is(result.getItem())) return false;[m
[32m+[m[32m        return currentAmt + result.getCount() <= result.getMaxStackSize();[m
     }[m
 [m
[31m-    private void finishProcess() {[m
[31m-        int remWafer = itemHandler.getAmountAsInt(0) - 1;[m
[31m-        itemHandler.set(0, remWafer > 0 ? ItemResource.of(ModItems.SILICON_WAFER.get()) : ItemResource.EMPTY, remWafer);[m
[32m+[m[32m    private void finishProcess(ItemStack result) {[m
[32m+[m[32m        ItemResource in0 = itemHandler.getResource(0);[m
[32m+[m[32m        int rem0 = itemHandler.getAmountAsInt(0) - 1;[m
[32m+[m[32m        itemHandler.set(0, rem0 > 0 ? in0 : ItemResource.EMPTY, rem0);[m
 [m
[31m-        int remCopper = itemHandler.getAmountAsInt(1) - 1;[m
[31m-        itemHandler.set(1, remCopper > 0 ? ItemResource.of(Items.COPPER_INGOT) : ItemResource.EMPTY, remCopper);[m
[32m+[m[32m        ItemResource in1 = itemHandler.getResource(1);[m
[32m+[m[32m        int rem1 = itemHandler.getAmountAsInt(1) - 1;[m
[32m+[m[32m        itemHandler.set(1, rem1 > 0 ? in1 : ItemResource.EMPTY, rem1);[m
 [m
[31m-        int newOutCount = itemHandler.getAmountAsInt(2) + 1;[m
[31m-        itemHandler.set(2, ItemResource.of(ModItems.BINNED_WAFER.get()), newOutCount);[m
[32m+[m[32m        int newOutCount = itemHandler.getAmountAsInt(2) + result.getCount();[m
[32m+[m[32m        itemHandler.set(2, ItemResource.of(result), newOutCount);[m
     }[m
 [m
     @Override[m
[1mdiff --git a/src/main/resources/assets/refinedsfp/lang/en_us.json b/src/main/resources/assets/refinedsfp/lang/en_us.json[m
[1mindex 0bbb7e8..d071a3c 100644[m
[1m--- a/src/main/resources/assets/refinedsfp/lang/en_us.json[m
[1m+++ b/src/main/resources/assets/refinedsfp/lang/en_us.json[m
[36m@@ -1,5 +1,5 @@[m
 {[m
[31m-  "itemGroup.refinedsfp": "Refined Semiconductor Fabrication Plant",[m
[32m+[m[32m  "itemGroup.refinedsfp": "Refined S.F.P",[m
   "block.refinedsfp.chemical_mechanical_polisher": "Chemical-Mechanical Polisher",[m
   "block.refinedsfp.water_ionizer": "Water Ionizer",[m
   "block.refinedsfp.gate_and_junction_former": "Gate and Junction Former",[m
[36m@@ -31,5 +31,58 @@[m
   "block.refinedsfp.quantum_network_bridge": "Quantum Network Bridge",[m
   "item.refinedsfp.quantum_entanglement_card": "Quantum Entanglement Card",[m
   "item.refinedsfp.quantum_range_upgrade": "Quantum Range Upgrade",[m
[31m-  "block.refinedsfp.network_power_monitor": "Network Power Monitor"[m
[31m-}[m
\ No newline at end of file[m
[32m+[m[32m  "block.refinedsfp.network_power_monitor": "Network Power Monitor",[m
[32m+[m[32m  "block.refinedsfp.silica_sand": "Silica Sand",[m
[32m+[m[32m  "item.refinedsfp.128k_storage_part": "128k Storage Part",[m
[32m+[m[32m  "item.refinedsfp.128k_storage_disk": "128k Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.128k_storage_disk.help": "Stores up to 128,000 items when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.256k_storage_part": "256k Storage Part",[m
[32m+[m[32m  "item.refinedsfp.256k_storage_disk": "256k Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.256k_storage_disk.help": "Stores up to 256,000 items when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.512k_storage_part": "512k Storage Part",[m
[32m+[m[32m  "item.refinedsfp.512k_storage_disk": "512k Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.512k_storage_disk.help": "Stores up to 512,000 items when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.1m_storage_part": "1M Storage Part",[m
[32m+[m[32m  "item.refinedsfp.1m_storage_disk": "1M Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.1m_storage_disk.help": "Stores up to 1,000,000 items when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.8192b_fluid_storage_part": "8192B Fluid Storage Part",[m
[32m+[m[32m  "item.refinedsfp.8192b_fluid_storage_disk": "8192B Fluid Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.8192b_fluid_storage_disk.help": "Stores up to 8,192 buckets of fluid when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.16384b_fluid_storage_part": "16384B Fluid Storage Part",[m
[32m+[m[32m  "item.refinedsfp.16384b_fluid_storage_disk": "16384B Fluid Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.16384b_fluid_storage_disk.help": "Stores up to 16,384 buckets of fluid when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.32768b_fluid_storage_part": "32768B Fluid Storage Part",[m
[32m+[m[32m  "item.refinedsfp.32768b_fluid_storage_disk": "32768B Fluid Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.32768b_fluid_storage_disk.help": "Stores up to 32,768 buckets of fluid when inserted into a Disk Drive.",[m
[32m+[m[32m  "item.refinedsfp.65536b_fluid_storage_part": "65536B Fluid Storage Part",[m
[32m+[m[32m  "item.refinedsfp.65536b_fluid_storage_disk": "65536B Fluid Storage Disk",[m
[32m+[m[32m  "item.refinedsfp.65536b_fluid_storage_disk.help": "Stores up to 65,536 buckets of fluid when inserted into a Disk Drive.",[m
[32m+[m[32m  "block.refinedsfp.128k_storage_block": "128k Storage Block",[m
[32m+[m[32m  "item.refinedsfp.128k_storage_block.help": "Stores up to 128,000 items directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.256k_storage_block": "256k Storage Block",[m
[32m+[m[32m  "item.refinedsfp.256k_storage_block.help": "Stores up to 256,000 items directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.512k_storage_block": "512k Storage Block",[m
[32m+[m[32m  "item.refinedsfp.512k_storage_block.help": "Stores up to 512,000 items directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.1m_storage_block": "1M Storage Block",[m
[32m+[m[32m  "item.refinedsfp.1m_storage_block.help": "Stores up to 1,000,000 items directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.8192b_fluid_storage_block": "8192B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.8192b_fluid_storage_block.help": "Stores up to 8,192 buckets of fluid directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.16384b_fluid_storage_block": "16384B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.16384b_fluid_storage_block.help": "Stores up to 16,384 buckets of fluid directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.32768b_fluid_storage_block": "32768B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.32768b_fluid_storage_block.help": "Stores up to 32,768 buckets of fluid directly on your network.",[m
[32m+[m[32m  "block.refinedsfp.65536b_fluid_storage_block": "65536B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.65536b_fluid_storage_block.help": "Stores up to 65,536 buckets of fluid directly on your network.",[m
[32m+[m[32m  "item.refinedsfp.128k_storage_block": "128k Storage Block",[m
[32m+[m[32m  "item.refinedsfp.256k_storage_block": "256k Storage Block",[m
[32m+[m[32m  "item.refinedsfp.512k_storage_block": "512k Storage Block",[m
[32m+[m[32m  "item.refinedsfp.1m_storage_block": "1M Storage Block",[m
[32m+[m[32m  "item.refinedsfp.8192b_fluid_storage_block": "8192B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.16384b_fluid_storage_block": "16384B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.32768b_fluid_storage_block": "32768B Fluid Storage Block",[m
[32m+[m[32m  "item.refinedsfp.65536b_fluid_storage_block": "65536B Fluid Storage Block",[m
[32m+[m[32m  "block.refinedsfp.high_speed_importer": "High-Speed Importer",[m
[32m+[m[32m  "item.refinedsfp.high_speed_importer": "High-Speed Importer",[m
[32m+[m[32m  "block.refinedsfp.high_speed_exporter": "High-Speed Exporter",[m
[32m+[m[32m  "item.refinedsfp.high_speed_exporter": "High-Speed Exporter"[m
[32m+[m[32m}[m
