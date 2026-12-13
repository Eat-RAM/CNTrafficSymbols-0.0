package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import java.util.function.Function;

import io.github.eat_ram.cntrafficsymbols.core.block.CircleStandingSymbolBlock;
import io.github.eat_ram.cntrafficsymbols.core.block.DoubleFaceFacingBlock;
import io.github.eat_ram.cntrafficsymbols.core.block
       .SquareQuarterDefaulted3Block;
import io.github.eat_ram.cntrafficsymbols.core.block.VanillaWaterloggable;
import io.github.eat_ram.cntrafficsymbols.core.block.WideBoardBlock;
import io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing;
import io.github.eat_ram.cntrafficsymbols.v0d0.helper.FluidloggingConfig;
import io.github.eat_ram.cntrafficsymbols.v0d0.helper.MapColorConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.state.property.Properties.WATERLOGGED;
import static net.minecraft.util.shape.VoxelShapes.cuboid;
import static net.minecraft.util.shape.VoxelShapes.union;

public abstract class BlockFactories {
    @Contract(pure = true)
    private static <T extends Block> @NotNull Function<Block.Settings, T>
    wrap(@NotNull String name, @NotNull Function<Block.Settings, T> factory) {
        return settings -> factory.apply(MapColorConfig.apply(settings, name));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull CircleStandingSymbolBlock
    > circleStandingSymbol(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedCircleStandingSymbolBlock
            extends CircleStandingSymbolBlock implements VanillaWaterloggable {
                WaterloggedCircleStandingSymbolBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedCircleStandingSymbolBlock::new);
        }
        return wrap(name, CircleStandingSymbolBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull FloorLineEighthBlock
    > floorLineEighth(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedFloorLineEighthBlock
            extends FloorLineEighthBlock implements VanillaWaterloggable {
                WaterloggedFloorLineEighthBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedFloorLineEighthBlock::new);
        }
        return wrap(name, FloorLineEighthBlock::new);
    }

    public static @NotNull Function<Block.Settings, @NotNull WideBoardBlock>
    wideBoard(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedWideBoardBlock
            extends WideBoardBlock implements VanillaWaterloggable {
                WaterloggedWideBoardBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedWideBoardBlock::new);
        }
        return wrap(name, WideBoardBlock::new);
    }

    public static @NotNull Function<Block.Settings, @NotNull WideBoardBlock>
    wideBoardBunched(WideBoardBlock cb, String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedWideBoardBlock
            extends WideBoardBlock implements VanillaWaterloggable {
                WaterloggedWideBoardBlock(Settings settings) {
                    super(cb, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedWideBoardBlock::new);
        }
        return wrap(name, settings -> new WideBoardBlock(cb, settings));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Full1CylindricalRodBlock
    > full1CylindricalRod(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedFull1CylindricalRodBlock
            extends Full1CylindricalRodBlock implements VanillaWaterloggable {
                WaterloggedFull1CylindricalRodBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedFull1CylindricalRodBlock::new);
        }
        return wrap(name, Full1CylindricalRodBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Half1CylindricalRodBlock
    > half1CylindricalRod(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHalf1CylindricalRodBlock
            extends Half1CylindricalRodBlock implements VanillaWaterloggable {
                WaterloggedHalf1CylindricalRodBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHalf1CylindricalRodBlock::new);
        }
        return wrap(name, Half1CylindricalRodBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull ExtendedFull1CylindricalRodBlock
    > extendedFull1CylindricalRod(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedExtendedFull1CylindricalRodBlock
            extends ExtendedFull1CylindricalRodBlock
            implements VanillaWaterloggable {
                WaterloggedExtendedFull1CylindricalRodBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedExtendedFull1CylindricalRodBlock::new
            );
        }
        return wrap(name, ExtendedFull1CylindricalRodBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull RetractedFull1CylindricalRodBlock
    > retractedFull1CylindricalRod(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedRetractedFull1CylindricalRodBlock
            extends RetractedFull1CylindricalRodBlock
            implements VanillaWaterloggable {
                WaterloggedRetractedFull1CylindricalRodBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedRetractedFull1CylindricalRodBlock::new
            );
        }
        return wrap(name, RetractedFull1CylindricalRodBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull ExtendedHalf1CylindricalRodBlock
    > extendedHalf1CylindricalRod(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedExtendedHalf1CylindricalRodBlock
            extends ExtendedHalf1CylindricalRodBlock
            implements VanillaWaterloggable {
                WaterloggedExtendedHalf1CylindricalRodBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedExtendedHalf1CylindricalRodBlock::new
            );
        }
        return wrap(name, ExtendedHalf1CylindricalRodBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull RetractedHalf1CylindricalRodBlock
    > retractedHalf1CylindricalRod(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedRetractedHalf1CylindricalRodBlock
            extends RetractedHalf1CylindricalRodBlock
            implements VanillaWaterloggable {
                WaterloggedRetractedHalf1CylindricalRodBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedRetractedHalf1CylindricalRodBlock::new
            );
        }
        return wrap(name, RetractedHalf1CylindricalRodBlock::new);
    }

    public static @NotNull Function<Block.Settings, @NotNull DottedTPBlock>
    dottedTP(String name, byte dots) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedDottedTPBlock extends DottedTPBlock
            implements VanillaWaterloggable {
                WaterloggedDottedTPBlock(Settings settings) {
                    super(dots, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedDottedTPBlock::new);
        }
        return wrap(name, settings -> new DottedTPBlock(dots, settings));
    }

    public static @NotNull Function<Block.Settings, @NotNull  LinedTPBlock>
    linedTP(String name, byte lines) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedLinedTPBlock extends LinedTPBlock
            implements VanillaWaterloggable {
                WaterloggedLinedTPBlock(Settings settings) {
                    super(lines, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedLinedTPBlock::new);
        }
        return wrap(name, settings -> new LinedTPBlock(lines, settings));
    }

    public static @NotNull Function<Block.Settings, @NotNull RodWithLampBlock>
    rodWithLamp(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedRodWithLampBlock extends RodWithLampBlock
            implements VanillaWaterloggable {
                WaterloggedRodWithLampBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedRodWithLampBlock::new);
        }
        return wrap(name, RodWithLampBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull DoubleFaceFacingBlock
    > fullSquareBackboard(String name) {
        class FullSquareBackboardBlock extends DoubleFaceFacingBlock {
            public static final VoxelShape SHAPE_DEFAULT =
            cuboid(.3125, 0, .3125, .6875, 1, .6875);

            FullSquareBackboardBlock(Settings settings) {
                super(settings);
            }

            @Override
            public VoxelShape getOutlineShape(
                BlockState st, BlockView v, BlockPos p, ShapeContext c
            ) {
                switch (st.get(DoubleFaceFacing.FACING).id) {
                    case 0: return WideBoardBlock.SHAPE0;
                    case 4: return WideBoardBlock.SHAPE1;
                    case 8: return WideBoardBlock.SHAPE2;
                    case 12: return WideBoardBlock.SHAPE3;
                    case 16: return WideBoardBlock.SHAPE4;
                    case 20: return WideBoardBlock.SHAPE5;
                    case 24: return WideBoardBlock.SHAPE6;
                    case 25: return WideBoardBlock.SHAPE7;
                    case 26: return WideBoardBlock.SHAPE8;
                    case 27: return WideBoardBlock.SHAPE9;
                    default: return SHAPE_DEFAULT;
                }
            }
        }
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedFullSquareBackboardBlock
            extends FullSquareBackboardBlock implements VanillaWaterloggable {
                WaterloggedFullSquareBackboardBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedFullSquareBackboardBlock::new);
        }
        return wrap(name, FullSquareBackboardBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayHmSignBlock
    > highwayHmSign(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayHmSignBlock extends HighwayHmSignBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayHmSignBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }

                @Override
                protected boolean
                canBucketPlace(BlockState state, Fluid fluid) {
                    return fluid == Fluids.WATER;
                }
            }
            return wrap(name, WaterloggedHighwayHmSignBlock::new);
        }
        return wrap(name, HighwayHmSignBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayKmSignBlock
    > highwayKmSign(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayKmSignBlock extends HighwayKmSignBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayKmSignBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHighwayKmSignBlock::new);
        }
        return wrap(name, HighwayKmSignBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitDistanceInfoLeftBlock
    > highwayExitDistanceInfoLeft(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitDistanceInfoLeftBlock
            extends HighwayExitDistanceInfoLeftBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitDistanceInfoLeftBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedHighwayExitDistanceInfoLeftBlock::new
            );
        }
        return wrap(name, HighwayExitDistanceInfoLeftBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitDistanceInfoMiddleBlock
    > highwayExitDistanceInfoMiddle(WideBoardBlock cb, String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitDistanceInfoMiddleBlock
            extends HighwayExitDistanceInfoMiddleBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitDistanceInfoMiddleBlock(
                    Settings settings
                ) {
                    super(cb, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedHighwayExitDistanceInfoMiddleBlock::new
            );
        }
        return wrap(name, settings -> new HighwayExitDistanceInfoMiddleBlock(
            cb, settings
        ));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitDistanceInfoRightBlock
    > highwayExitDistanceInfoRight(WideBoardBlock cb, String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitDistanceInfoRightBlock
            extends HighwayExitDistanceInfoRightBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitDistanceInfoRightBlock(
                    Settings settings
                ) {
                    super(cb, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedHighwayExitDistanceInfoRightBlock::new
            );
        }
        return wrap(name, settings -> new HighwayExitDistanceInfoRightBlock(
            cb, settings
        ));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull SquareQuarterDefaulted3Block
    > barricades1(String name) {
        class Barricades1Block extends SquareQuarterDefaulted3Block {
            public static final VoxelShape NW1 = union(
                cuboid(0, 0, 0, .5, .0625, .5),
                cuboid(.0625, .0625, .0625, .4375, .75, .4375)
            );
            public static final VoxelShape NW2 = union(
                cuboid(0, 0, 0, .5, .0625, .5),
                cuboid(.0625, .0625, .0625, .4375, 1, .4375)
            );
            public static final VoxelShape NE1 = union(
                cuboid(.5, 0, 0, 1, .0625, .5),
                cuboid(.5625, .0625, .0625, .9375, .75, .4375)
            );
            public static final VoxelShape NE2 = union(
                cuboid(.5, 0, 0, 1, .0625, .5),
                cuboid(.5625, .0625, .0625, .9375, 1, .4375)
            );
            public static final VoxelShape SW1 = union(
                cuboid(0, 0, .5, .5, .0625, 1),
                cuboid(.0625, .0625, .5625, .4375, .75, .9375)
            );
            public static final VoxelShape SW2 = union(
                cuboid(0, 0, .5, .5, .0625, 1),
                cuboid(.0625, .0625, .5625, .4375, 1, .9375)
            );
            public static final VoxelShape SE1 = union(
                cuboid(.5, 0, .5, 1, .0625, 1),
                cuboid(.5625, .0625, .5625, .9375, .75, .9375)
            );
            public static final VoxelShape SE2 = union(
                cuboid(.5, 0, .5, 1, .0625, 1),
                cuboid(.5625, .0625, .5625, .9375, 1, .9375)
            );
            public static final VoxelShape W = union(
                cuboid(0, 0, 0, 1, .125, 1),
                cuboid(.125, .125, .125, .875, 1, .875)
            );

            Barricades1Block(Settings settings) {
                super(settings);
            }

            @Override
            public VoxelShape getOutlineShape(
                BlockState st, BlockView v, BlockPos p, ShapeContext c
            ) {
                boolean w = false;
                VoxelShape r = net.minecraft.util.shape.VoxelShapes.empty();
                switch (st.get(NORTHWEST).intValue()) {
                    case 1: w = true; r = union(r, NW1); break;
                    case 2: w = true; r = union(r, NW2); break;
                }
                switch (st.get(NORTHEAST).intValue()) {
                    case 1: w = true; r = union(r, NE1); break;
                    case 2: w = true; r = union(r, NE2); break;
                }
                switch (st.get(SOUTHWEST).intValue()) {
                    case 1: w = true; r = union(r, SW1); break;
                    case 2: w = true; r = union(r, SW2); break;
                }
                switch (st.get(SOUTHEAST).intValue()) {
                    case 1: w = true; r = union(r, SE1); break;
                    case 2: w = true; r = union(r, SE2); break;
                }
                return w ? r : W;
            }
        }
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedBarricades1Block extends Barricades1Block
            implements VanillaWaterloggable {
                WaterloggedBarricades1Block(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedBarricades1Block::new);
        }
        return wrap(name, Barricades1Block::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Thin22d5FloorLineBlock
    > thin22d5FloorLine(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedThin22d5FloorLineBlock
            extends Thin22d5FloorLineBlock implements VanillaWaterloggable {
                WaterloggedThin22d5FloorLineBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }

                @Override
                protected boolean
                canBucketPlace(BlockState state, Fluid fluid) {
                    return fluid == Fluids.WATER;
                }
            }
            return wrap(name, WaterloggedThin22d5FloorLineBlock::new);
        }
        return wrap(name, Thin22d5FloorLineBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Thin45FloorLineBlock
    > thin45FloorLine(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedThin45FloorLineBlock
            extends Thin45FloorLineBlock implements VanillaWaterloggable {
                WaterloggedThin45FloorLineBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }

                @Override
                protected boolean
                canBucketPlace(BlockState state, Fluid fluid) {
                    return fluid == Fluids.WATER;
                }
            }
            return wrap(name, WaterloggedThin45FloorLineBlock::new);
        }
        return wrap(name, Thin45FloorLineBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull CenterSymmetricFloorLineCrossBlock
    > centerSymmetricFloorLineCross(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedCenterSymmetricFloorLineCrossBlock
            extends CenterSymmetricFloorLineCrossBlock
            implements VanillaWaterloggable {
                WaterloggedCenterSymmetricFloorLineCrossBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, WaterloggedCenterSymmetricFloorLineCrossBlock::new
            );
        }
        return wrap(name, CenterSymmetricFloorLineCrossBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull GridLineInnerBlock
    > gridLineInner(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedGridLineInnerBlock extends GridLineInnerBlock
            implements VanillaWaterloggable {
                WaterloggedGridLineInnerBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }

                @Override
                protected boolean
                canBucketPlace(BlockState state, Fluid fluid) {
                    return fluid == Fluids.WATER;
                }
            }
            return wrap(name, WaterloggedGridLineInnerBlock::new);
        }
        return wrap(name, GridLineInnerBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull GridLineEdgeBlock
    > gridLineEdge(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedGridLineEdgeBlock extends GridLineEdgeBlock
            implements VanillaWaterloggable {
                WaterloggedGridLineEdgeBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedGridLineEdgeBlock::new);
        }
        return wrap(name, GridLineEdgeBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull GridLineCornerBlock
    > gridLineCorner(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedGridLineCornerBlock extends GridLineCornerBlock
            implements VanillaWaterloggable {
                WaterloggedGridLineCornerBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedGridLineCornerBlock::new);
        }
        return wrap(name, GridLineCornerBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull WideGridLineInnerBlock
    > wideGridLineInner(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedWideGridLineInnerBlock
            extends WideGridLineInnerBlock implements VanillaWaterloggable {
                WaterloggedWideGridLineInnerBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }

                @Override
                protected boolean
                canBucketPlace(BlockState state, Fluid fluid) {
                    return fluid == Fluids.WATER;
                }
            }
            return wrap(name, WaterloggedWideGridLineInnerBlock::new);
        }
        return wrap(name, WideGridLineInnerBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull WideGridLineEdgeBlock
    > wideGridLineEdge(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedWideGridLineEdgeBlock
            extends WideGridLineEdgeBlock implements VanillaWaterloggable {
                WaterloggedWideGridLineEdgeBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedWideGridLineEdgeBlock::new);
        }
        return wrap(name, WideGridLineEdgeBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull PrismDelineatorBlock
    > delineatorPost(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedPrismDelineatorBlock extends PrismDelineatorBlock
            implements VanillaWaterloggable {
                WaterloggedPrismDelineatorBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedPrismDelineatorBlock::new);
        }
        return wrap(name, PrismDelineatorBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull PrismDelineatorWithHmBlock
    > delineatorPostWithHm(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedPrismDelineatorWithHmBlock
            extends PrismDelineatorWithHmBlock implements VanillaWaterloggable {
                WaterloggedPrismDelineatorWithHmBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedPrismDelineatorWithHmBlock::new);
        }
        return wrap(name, PrismDelineatorWithHmBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitNumberShortLeftBlock
    > highwayExitNumberShortLeft(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitNumberShortLeftBlock
            extends HighwayExitNumberShortLeftBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitNumberShortLeftBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHighwayExitNumberShortLeftBlock::new);
        }
        return wrap(name, HighwayExitNumberShortLeftBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitNumberSideBlock
    > highwayExitNumberSide(@NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitNumberSideBlock
            extends HighwayExitNumberSideBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitNumberSideBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHighwayExitNumberSideBlock::new);
        }
        return wrap(name, HighwayExitNumberSideBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitNumberSideBlock
    > highwayExitNumberSide(WideBoardBlock cb, @NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitNumberSideBlock
            extends HighwayExitNumberSideBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitNumberSideBlock(Settings settings) {
                    super(cb, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHighwayExitNumberSideBlock::new);
        }
        return wrap(
            name, settings -> new HighwayExitNumberSideBlock(cb, settings)
        );
    }

    public static @NotNull Function<
        Block.Settings, @NotNull HighwayExitNumberMiddleBlock
    > highwayExitNumberMiddle(WideBoardBlock cb, @NotNull String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHighwayExitNumberMiddleBlock
            extends HighwayExitNumberMiddleBlock
            implements VanillaWaterloggable {
                WaterloggedHighwayExitNumberMiddleBlock(Settings settings) {
                    super(cb, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHighwayExitNumberMiddleBlock::new);
        }
        return wrap(
            name, settings -> new HighwayExitNumberMiddleBlock(cb, settings)
        );
    }

    public static @NotNull Function<
        Block.Settings, @NotNull DiagonalFloorLineCrossBlock
    > diagonalFloorLineCross(
        @NotNull String name, int r, int wr, int c, int wc
    ) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedDiagonalFloorLineCrossBlock
            extends DiagonalFloorLineCrossBlock
            implements VanillaWaterloggable {
                WaterloggedDiagonalFloorLineCrossBlock(Settings settings) {
                    super(r, wr, c, wc, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedDiagonalFloorLineCrossBlock::new);
        }
        return wrap(
            name, s -> new DiagonalFloorLineCrossBlock(r, wr, c, wc, s)
        );
    }

    public static @NotNull Function<
        Block.Settings, @NotNull AxialFloorLineCrossBlock
    > axialFloorLineCross(@NotNull String name, int r, int wr) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedAxialFloorLineCrossBlock
            extends AxialFloorLineCrossBlock
            implements VanillaWaterloggable {
                WaterloggedAxialFloorLineCrossBlock(Settings settings) {
                    super(r, wr, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedAxialFloorLineCrossBlock::new);
        }
        return wrap(name, s -> new AxialFloorLineCrossBlock(r, wr, s));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull ChiralFloorLineCrossBlock
    > chiralFloorLineCross(
        @NotNull String name, int r, int wr, int c, int wc
    ) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedChiralFloorLineCrossBlock
            extends ChiralFloorLineCrossBlock
            implements VanillaWaterloggable {
                WaterloggedChiralFloorLineCrossBlock(Settings settings) {
                    super(r, wr, c, wc, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedChiralFloorLineCrossBlock::new);
        }
        return wrap(name, s -> new ChiralFloorLineCrossBlock(r, wr, c, wc, s));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Horizontal2TrafficLightBlock
    > horizontal2TrafficLight(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHorizontal2TrafficLightBlock
            extends Horizontal2TrafficLightBlock
            implements VanillaWaterloggable {
                WaterloggedHorizontal2TrafficLightBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHorizontal2TrafficLightBlock::new);
        }
        return wrap(name, Horizontal2TrafficLightBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Horizontal3TrafficLightBlock
    > horizontal3TrafficLight(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHorizontal3TrafficLightBlock
            extends Horizontal3TrafficLightBlock
            implements VanillaWaterloggable {
                WaterloggedHorizontal3TrafficLightBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedHorizontal3TrafficLightBlock::new);
        }
        return wrap(name, Horizontal3TrafficLightBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Horizontal3SqMidTrafficLightBlock
    > horizontal3SqMidTrafficLight(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedHorizontal3SqMidTrafficLightBlock
            extends Horizontal3SqMidTrafficLightBlock
            implements VanillaWaterloggable {
                WaterloggedHorizontal3SqMidTrafficLightBlock(
                    Settings settings
                ) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name,
                        WaterloggedHorizontal3SqMidTrafficLightBlock::new);
        }
        return wrap(name, Horizontal3SqMidTrafficLightBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Vertical2TrafficLightBlock
    > vertical2TrafficLight(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedVertical2TrafficLightBlock
            extends Vertical2TrafficLightBlock
            implements VanillaWaterloggable {
                WaterloggedVertical2TrafficLightBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedVertical2TrafficLightBlock::new);
        }
        return wrap(name, Vertical2TrafficLightBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Vertical3TrafficLightBlock
    > vertical3TrafficLight(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedVertical3TrafficLightBlock
            extends Vertical3TrafficLightBlock
            implements VanillaWaterloggable {
                WaterloggedVertical3TrafficLightBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedVertical3TrafficLightBlock::new);
        }
        return wrap(name, Vertical3TrafficLightBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull Vertical3SqMidTrafficLightBlock
    > vertical3SqMidTrafficLight(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedVertical3SqMidTrafficLightBlock
            extends Vertical3SqMidTrafficLightBlock
            implements VanillaWaterloggable {
                WaterloggedVertical3SqMidTrafficLightBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedVertical3SqMidTrafficLightBlock::new);
        }
        return wrap(name, Vertical3SqMidTrafficLightBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull CountdownTimerBlock
    > countdownTimer(String name) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedCountdownTimerBlock
            extends CountdownTimerBlock implements VanillaWaterloggable {
                WaterloggedCountdownTimerBlock(Settings settings) {
                    super(settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, WaterloggedCountdownTimerBlock::new);
        }
        return wrap(name, CountdownTimerBlock::new);
    }

    public static @NotNull Function<
        Block.Settings, @NotNull MultiFuncSignBlock
    > multiFuncSign(
        double xMin, double xMax, double yMax,
        boolean leftEdge, boolean rightEdge, @NotNull String name
    ) {
        return multiFuncSign(
            xMin, xMax, yMax, leftEdge, rightEdge, null, name
        );
    }

    public static @NotNull Function<
        Block.Settings, @NotNull MultiFuncSignBlock
    > multiFuncSign(
        double xMin, double xMax, double yMax, boolean isLeftEdge,
        boolean isRightEdge, @Nullable WideBoardBlock cb, @NotNull String name
    ) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedMultiFuncSignBlock extends MultiFuncSignBlock
            implements VanillaWaterloggable {
                WaterloggedMultiFuncSignBlock(Settings settings) {
                    super(xMin, xMax, yMax, isLeftEdge, isRightEdge, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                WaterloggedMultiFuncSignBlock(
                    WideBoardBlock cbArg, Settings settings
                ) {
                    super(
                        xMin, xMax, yMax, isLeftEdge, isRightEdge, cbArg,
                        settings
                    );
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(name, cb == null ? WaterloggedMultiFuncSignBlock::new :
                              s -> new WaterloggedMultiFuncSignBlock(cb, s));
        }
        return wrap(name, cb == null ? s -> new MultiFuncSignBlock(
            xMin, xMax, yMax, isLeftEdge, isRightEdge, s
        ) : s -> new MultiFuncSignBlock(
            xMin, xMax, yMax, isLeftEdge, isRightEdge, cb, s
        ));
    }

    public static @NotNull Function<
        Block.Settings, @NotNull MultiFuncSignBeBlock
    > multiFuncSignBe(
        double xMin, double xMax, double yMax,
        boolean leftEdge, boolean rightEdge, @NotNull String name
    ) {
        return multiFuncSignBe(
            xMin, xMax, yMax, leftEdge, rightEdge, null, name
        );
    }

    public static @NotNull Function<
        Block.Settings, @NotNull MultiFuncSignBeBlock
    > multiFuncSignBe(
        double xMin, double xMax, double yMax, boolean isLeftEdge,
        boolean isRightEdge, @Nullable WideBoardBlock cb, @NotNull String name
    ) {
        if (FluidloggingConfig.resolve(name) == FluidloggableType.VANILLA) {
            class WaterloggedMultiFuncSignBeBlock extends MultiFuncSignBeBlock
            implements VanillaWaterloggable {
                WaterloggedMultiFuncSignBeBlock(Settings settings) {
                    super(xMin, xMax, yMax, isLeftEdge, isRightEdge, settings);
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                WaterloggedMultiFuncSignBeBlock(
                    WideBoardBlock cbArg, Settings settings
                ) {
                    super(
                        xMin, xMax, yMax, isLeftEdge, isRightEdge, cbArg,
                        settings
                    );
                    this.setDefaultState(
                        this.getDefaultState().with(WATERLOGGED, false)
                    );
                }

                @Override
                protected void appendProperties(
                    StateManager.Builder<Block, BlockState> builder
                ) {
                    super.appendProperties(builder);
                    builder.add(WATERLOGGED);
                }

                @Override
                public FluidState getFluidState(BlockState state) {
                    return state.get(WATERLOGGED) ?
                           Fluids.WATER.getStill(false) :
                           super.getFluidState(state);
                }
            }
            return wrap(
                name, cb == null ? WaterloggedMultiFuncSignBeBlock::new :
                      s -> new WaterloggedMultiFuncSignBeBlock(cb, s)
            );
        }
        return wrap(name, cb == null ? s -> new MultiFuncSignBeBlock(
            xMin, xMax, yMax, isLeftEdge, isRightEdge, s
        ) : s -> new MultiFuncSignBeBlock(
            xMin, xMax, yMax, isLeftEdge, isRightEdge, cb, s
        ));
    }
}
