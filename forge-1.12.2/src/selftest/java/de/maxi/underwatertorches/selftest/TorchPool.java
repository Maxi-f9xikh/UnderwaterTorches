package de.maxi.underwatertorches.selftest;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.List;

/**
 * Das Testbecken: ein Glaskasten voller Wasser mit Fackeln auf dem Boden und an der Wand, dazu eine trockene Rinne,
 * in der fließendes Wasser auf eine Fackel trifft.
 * Mit Mod müssen alle Fackeln stehen bleiben, ohne Mod müssen sie weggespült werden.
 */
final class TorchPool {
    /** Eine Stelle im Becken, an der eine Fackel stehen soll. */
    static final class Spot {
        final String name;
        final Block torch;
        final Block expected;   // Block, der danach dort stehen muss
        final BlockPos pos;
        final BlockPos support; // angeklickter Block
        final EnumFacing face;  // angeklickte Seite

        Spot(String name, Block torch, Block expected, BlockPos support, EnumFacing face) {
            this.name = name;
            this.torch = torch;
            this.expected = expected;
            this.support = support;
            this.face = face;
            this.pos = support.offset(face);
        }
    }

    private static final int SILENT = 2 | 16; // an Clients senden, aber keine Nachbar-Updates auslösen
    private static final int RIGHT = 7;

    final WorldServer world;
    final BlockPos origin;
    final List<Spot> spots = new ArrayList<>();
    /** Ergebniszeilen für die Ergebnisdatei. */
    final List<String> details = new ArrayList<>();
    private final BlockPos dryProbe;
    private final BlockPos drySource;
    private final BlockPos dryTorch;

    TorchPool(WorldServer world, BlockPos origin) {
        this.world = world;
        this.origin = origin;
        dryProbe = origin.add(0, 1, 7);
        drySource = origin.add(1, 1, 7);
        dryTorch = origin.add(2, 1, 7);
    }

    /** Hier steht der Spieler im Becken und schaut nach Süden auf die Fackeln. */
    BlockPos playerPos() {
        return origin.add(3, 1, 0);
    }

    void build() {
        // Becken: Boden und Rückwand aus Stein, Rest Glas, innen drei Blöcke hoch Wasser
        for (int x = -1; x <= RIGHT; x++) {
            for (int z = -1; z <= 4; z++) {
                for (int y = 0; y <= 3; y++) {
                    Block block = y == 0 || z == 4 ? Blocks.STONE
                            : x == -1 || x == RIGHT || z == -1 ? Blocks.GLASS : Blocks.WATER;
                    world.setBlockState(origin.add(x, y, z), block.getDefaultState(), SILENT);
                }
            }
        }
        addSpots("torch", Blocks.TORCH, 0);
        addSpots("redstone_torch", Blocks.REDSTONE_TORCH, 2);
        // Redstone-Fackel auf einem Redstone-Block: muss unter Wasser ausgehen und trotzdem stehen bleiben
        world.setBlockState(origin.add(4, 0, 1), Blocks.REDSTONE_BLOCK.getDefaultState(), SILENT);
        spots.add(new Spot("redstone_torch (auf Redstone-Block)", Blocks.REDSTONE_TORCH, Blocks.UNLIT_REDSTONE_TORCH,
                origin.add(4, 0, 1), EnumFacing.UP));

        // Trockene Rinne: leer | Wasserquelle | Fackel | leer
        for (int dx = -1; dx <= 4; dx++) {
            for (int dz = 6; dz <= 8; dz++) {
                for (int y = 0; y <= 2; y++) {
                    Block block = y == 0 ? Blocks.STONE
                            : dx == -1 || dx == 4 || dz != 7 ? Blocks.GLASS : Blocks.AIR;
                    world.setBlockState(origin.add(dx, y, dz), block.getDefaultState(), SILENT);
                }
            }
        }
    }

    private void addSpots(String name, Block torch, int x) {
        spots.add(new Spot(name, torch, torch, origin.add(x, 0, 1), EnumFacing.UP));
        spots.add(new Spot(name + " (Wand)", torch, torch, origin.add(x, 2, 4), EnumFacing.NORTH));
    }

    void placeAllWithoutPlayer() {
        for (Spot spot : spots) {
            world.setBlockState(spot.pos, spot.torch.getDefaultState().withProperty(BlockTorch.FACING, spot.face));
        }
    }

    /** Fackel ins Trockene setzen und danach Wasser auf sie zufließen lassen. */
    void startDryChannel() {
        world.setBlockState(dryTorch, Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.UP));
        world.setBlockState(drySource, Blocks.FLOWING_WATER.getDefaultState());
    }

    private static boolean isTorch(IBlockState state) {
        return state.getBlock() instanceof BlockTorch;
    }

    private boolean isWater(BlockPos pos) {
        return world.getBlockState(pos).getMaterial() == Material.WATER;
    }

    /** Prüft das Becken, nachdem das Wasser Zeit zum Fließen hatte. Leere Liste = alles wie erwartet. */
    List<String> check(boolean withMod) {
        List<String> problems = new ArrayList<>();
        for (Spot spot : spots) {
            IBlockState state = world.getBlockState(spot.pos);
            int light = world.getLightFor(EnumSkyBlock.BLOCK, spot.pos);
            details.add(spot.name + ": " + state + " Licht=" + light);
            if (!withMod) {
                if (isTorch(state)) problems.add(spot.name + " wurde ohne Mod nicht weggespült");
                continue;
            }
            if (state.getBlock() != spot.expected || state.getValue(BlockTorch.FACING) != spot.face) {
                problems.add(spot.name + " steht nicht mehr, dort ist " + state);
            } else if (light < state.getLightValue(world, spot.pos)) {
                problems.add(spot.name + " leuchtet nicht (" + light + ")");
            }
            if (!isWater(spot.pos.up()) || !isWater(spot.pos.west()) && !isWater(spot.pos.east())) {
                problems.add(spot.name + " ist nicht mehr von Wasser umgeben");
            }
        }
        // Kontrolle, dass Wasser im Testbereich überhaupt fließt
        if (!isWater(dryProbe)) problems.add("Wasser fließt im Test nicht, der Test sagt nichts aus");
        IBlockState dry = world.getBlockState(dryTorch);
        details.add("Fackel in der trockenen Rinne: " + dry);
        if (withMod && !isTorch(dry)) problems.add("Fackel an Land wurde von fließendem Wasser weggespült");
        if (!withMod && isTorch(dry)) problems.add("Fackel an Land wurde ohne Mod nicht weggespült");
        return problems;
    }
}
