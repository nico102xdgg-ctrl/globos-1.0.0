package com.mapacheteam.globosextra.block;

import com.mapacheteam.globosextra.GlobosExtra;
import com.mapacheteam.globosextra.entity.SeatEntity;
import com.mapacheteam.globosextra.item.LinkToolItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Silla como bloque. Clic derecho = sentarse (con un asiento invisible, sin mensaje). No se puede atravesar. */
public class SillaBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    // cajas en px mirando al norte: base hasta el asiento, respaldo y apoyabrazos
    private static final double[][] BOXES = {
            {0, 0, 0, 16, 14, 16}, {0, 14, 13, 16, 32, 15}, {0, 14, 0, 2, 19, 13}, {14, 14, 0, 16, 19, 13}};
    private static final VoxelShape[] SHAPES = new VoxelShape[4]; // norte, este, sur, oeste

    static {
        for (int k = 0; k < 4; k++) {
            VoxelShape s = Shapes.empty();
            for (double[] b : BOXES) {
                double x1 = b[0], z1 = b[2], x2 = b[3], z2 = b[5];
                for (int i = 0; i < k; i++) { // 90° en sentido horario: (x,z) -> (16-z, x)
                    double nx1 = 16 - z2, nx2 = 16 - z1, nz1 = x1, nz2 = x2;
                    x1 = nx1; x2 = nx2; z1 = nz1; z2 = nz2;
                }
                s = Shapes.or(s, Block.box(x1, b[1], z1, x2, b[4], z2));
            }
            SHAPES[k] = s;
        }
    }

    public SillaBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState s, Rotation r) {
        return s.setValue(FACING, r.rotate(s.getValue(FACING)));
    }

    private static VoxelShape byFacing(Direction d) {
        return switch (d) {
            case EAST -> SHAPES[1];
            case SOUTH -> SHAPES[2];
            case WEST -> SHAPES[3];
            default -> SHAPES[0];
        };
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return byFacing(s.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return byFacing(s.getValue(FACING));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (LinkToolItem.holding(player)) return InteractionResult.PASS;
        if (player.isPassenger() || player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!level.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty()) return InteractionResult.CONSUME;
        Direction f = state.getValue(FACING);
        SeatEntity seat = new SeatEntity(GlobosExtra.SEAT.get(), level);
        seat.setup(pos, f);
        level.addFreshEntity(seat);
        player.setYRot(f.toYRot());
        player.setYHeadRot(f.toYRot());
        player.startRiding(seat);
        return InteractionResult.CONSUME;
    }
}
