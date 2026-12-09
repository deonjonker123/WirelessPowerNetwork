package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.block.custom.BatteryBlock;
import com.misterd.wpn.block.custom.ConnectorBlock;
import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.client.ChargeTint;
import com.misterd.wpn.client.NetworkItemTint;
import com.misterd.wpn.item.WPNItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;
import java.util.stream.Stream;

public class WPNModelProvider extends ModelProvider {
    public WPNModelProvider(PackOutput output) {
        super(output, WirelessPowerNetwork.MODID);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        core(blockModels, WPNBlocks.CORE.get());
        battery(blockModels, WPNBlocks.BATTERY.get());
        connector(blockModels, WPNBlocks.PLUG.get(), "plug");
        connector(blockModels, WPNBlocks.POINT.get(), "point");
        mast(blockModels, WPNBlocks.MAST.get());
        blockModels.createTrivialCube(WPNBlocks.MAGNETITE_BLOCK.get());

        List<Item> flatItems = List.of(
                WPNItems.FERRITE_DUST.get(), WPNItems.FERRITE_CORE.get(), WPNItems.STATIC_CHARGE.get());
        for (Item item : flatItems) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
        itemModels.generateFlatItem(WPNItems.CONFIGURATOR.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        chargedItem(itemModels, WPNItems.CHARGED_FERRITE_DUST.get());
    }

    private void core(BlockModelGenerators blockModels, Block block) {
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(location("core"))));
        tintedItem(blockModels, block, "core");
    }

    private void battery(BlockModelGenerators blockModels, Block block) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(location("battery")));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty side = BatteryBlock.CONNECTIONS.get(direction);
            generator.with(BlockModelGenerators.condition().term(BatteryBlock.CONNECTIONS.get(Direction.UP), false).term(side, false),
                    arm("battery_edge", direction));
            generator.with(BlockModelGenerators.condition().term(BatteryBlock.CONNECTIONS.get(Direction.DOWN), false).term(side, false),
                    arm("battery_edge", direction.getOpposite()).with(BlockModelGenerators.X_ROT_180));
            generator.with(BlockModelGenerators.condition().term(side, false).term(BatteryBlock.CONNECTIONS.get(direction.getCounterClockWise()), false),
                    arm("battery_edge_vertical", direction));
        }
        blockModels.blockStateOutput.accept(generator);
        tintedItem(blockModels, block, "battery_inventory");
    }

    private void connector(BlockModelGenerators blockModels, Block block, String name) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(location(name + "_node")));
        for (Direction direction : Direction.values()) {
            generator.with(BlockModelGenerators.condition().term(ConnectorBlock.CONNECTIONS.get(direction), true), arm(name + "_arm", direction));
        }
        blockModels.blockStateOutput.accept(generator);
        tintedItem(blockModels, block, name + "_inventory");
    }

    private void mast(BlockModelGenerators blockModels, Block block) {
        MultiVariant lower = BlockModelGenerators.plainVariant(location("mast_lower"));
        MultiVariant upper = BlockModelGenerators.plainVariant(location("mast_upper"));
        MultiVariant active = BlockModelGenerators.plainVariant(location("mast_upper_active"));
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(MastBlock.HALF, MastBlock.ACTIVE)
                        .select(DoubleBlockHalf.LOWER, false, lower)
                        .select(DoubleBlockHalf.LOWER, true, lower)
                        .select(DoubleBlockHalf.UPPER, false, upper)
                        .select(DoubleBlockHalf.UPPER, true, active)));
        tintedItem(blockModels, block, "mast_lower");
    }

    private static MultiVariant arm(String model, Direction direction) {
        return BlockModelGenerators.plainVariant(location(model)).with(switch (direction) {
            case NORTH -> BlockModelGenerators.NOP;
            case EAST -> BlockModelGenerators.Y_ROT_90;
            case SOUTH -> BlockModelGenerators.Y_ROT_180;
            case WEST -> BlockModelGenerators.Y_ROT_270;
            case UP -> BlockModelGenerators.X_ROT_270;
            case DOWN -> BlockModelGenerators.X_ROT_90;
        });
    }

    private static Identifier location(String name) {
        return Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "block/" + name);
    }

    private void tintedItem(BlockModelGenerators blockModels, Block block, String model) {
        blockModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.tintedModel(location(model), new NetworkItemTint()));
    }

    private void chargedItem(ItemModelGenerators itemModels, Item item) {
        Identifier model = itemModels.generateLayeredItem(ModelLocationUtils.getModelLocation(item), TextureMapping.getItemTexture(item), TextureMapping.getItemTexture(item, "_glow"));
        itemModels.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(-1), new ChargeTint()));
    }
}