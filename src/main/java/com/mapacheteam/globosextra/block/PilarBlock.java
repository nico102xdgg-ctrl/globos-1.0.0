package com.mapacheteam.globosextra.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Modelo 77jc como bloque: columna gris de 2 bloques de alto, no se puede atravesar. */
public class PilarBlock extends Block {
    /** Boquilla del modelo (cubo [7,28,8]-[9,30,12]): el globo se ata arriba de la punta: x=8, y=32, z=9 (en px). */
    public static final double TIP_Y = 32 / 16.0;
    public static final double TIP_Z = (9.0 - 8) / 16.0; // respecto al centro del bloque

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(5, 0, 6, 11, 26, 12),
            Block.box(6, 26, 7, 10, 28, 11),
            Block.box(7, 28, 8, 9, 30, 12),
            Block.box(6, 30, 7, 10, 31, 11),
            Block.box(7, 31, 8, 9, 32, 10));

    public PilarBlock(Properties p) {
        super(p);
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return SHAPE;
    }
}
