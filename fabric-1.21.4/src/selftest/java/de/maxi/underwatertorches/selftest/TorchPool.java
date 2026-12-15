package de.maxi.underwatertorches.selftest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Das Testbecken: ein Glaskasten voller Wasser, in den jede Fackel des Spiels einmal auf den Boden und einmal
 * an die Wand gesetzt wird, dazu eine trockene Rinne, in der fließendes Wasser auf eine Fackel trifft.
 * Läuft in allen Minecraft-Versionen mit demselben Code (daher Java 8).
 *
 * Mit Mod muss jede Fackel im Wasser stehen bleiben, ohne Mod muss sie weggespült werden. Nur wenn beides
 * stimmt, beweist der Test etwas.
 */
final class TorchPool {
    /** Eine Stelle im Becken, an der eine Fackel stehen soll. */
    static final class Spot {
        final String name;
        final Block torch;      // Block, dessen Item gesetzt wird (stehende Variante)
        final Block expected;   // Block, der danach dort stehen muss
        final BlockPos pos;
        final BlockPos support; // angeklickter Block
        final Direction face;   // angeklickte Seite

        Spot(String name, Block torch, Block expected, BlockPos support, Direction face) {
            this.name = name;
            this.torch = torch;
            this.expected = expected;
            this.support = support;
            this.face = face;
            this.pos = support.relative(face);
        }
    }

    private static final int SILENT = 2 | 16; // an Clients senden, aber keine Nachbar-Updates auslösen

    final ServerLevel level;
    final BlockPos origin;
    final List<Spot> spots = new ArrayList<>();
    /** Ergebniszeilen für die Ergebnisdatei. */
    final List<String> details = new ArrayList<>();
    private final Map<String, Block> standing = new TreeMap<>();
    private final Map<String, Block> walls = new TreeMap<>();
    private Spot poweredRedstone;
    private BlockPos drySource;
    private BlockPos dryProbe;
    private BlockPos dryTorch;

    TorchPool(ServerLevel level, BlockPos origin) throws IllegalAccessException {
        this.level = level;
        this.origin = origin;
        for (Field field : Blocks.class.getFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || !Block.class.isAssignableFrom(field.getType())) continue;
            Block block = (Block) field.get(null);
            String id = block.toString(); // "Block{minecraft:torch}"; Feldnamen sind im fertigen Forge andere
            String name = id.substring(id.indexOf(':') + 1, id.length() - 1);
            if (block instanceof WallTorchBlock || block instanceof RedstoneWallTorchBlock) {
                walls.put(name, block);
            } else if (block instanceof TorchBlock || block instanceof RedstoneTorchBlock) {
                standing.put(name, block);
            }
        }
        if (standing.size() < 3 || standing.size() != walls.size()) {
            throw new IllegalStateException("Unerwartete Fackeln: " + standing.keySet() + " / " + walls.keySet());
        }
    }

    /** Hier steht der Spieler im Becken und schaut nach Süden auf die Fackeln. */
    BlockPos playerPos() {
        return origin.offset(standing.size(), 1, 0);
    }

    void build() {
        int right = 2 * standing.size() + 1;
        // Becken: Boden und Rückwand aus Stein, Rest Glas, innen drei Blöcke hoch Wasser
        for (int x = -1; x <= right; x++) {
            for (int z = -1; z <= 4; z++) {
                for (int y = 0; y <= 3; y++) {
                    Block block = y == 0 || z == 4 ? Blocks.STONE
                            : x == -1 || x == right || z == -1 ? Blocks.GLASS : Blocks.WATER;
                    level.setBlock(origin.offset(x, y, z), block.defaultBlockState(), SILENT);
                }
            }
        }
        int x = 0;
        for (Map.Entry<String, Block> entry : standing.entrySet()) {
            String wallName = entry.getKey().replace("torch", "wall_torch");
            spots.add(new Spot(entry.getKey(), entry.getValue(), entry.getValue(),
                    origin.offset(x, 0, 1), Direction.UP));
            spots.add(new Spot(wallName, entry.getValue(), walls.get(wallName),
                    origin.offset(x, 2, 4), Direction.NORTH));
            x += 2;
        }
        // Redstone-Fackel auf einem Redstone-Block: muss unter Wasser ausgehen und trotzdem stehen bleiben
        level.setBlock(origin.offset(x, 0, 1), Blocks.REDSTONE_BLOCK.defaultBlockState(), SILENT);
        poweredRedstone = new Spot("redstone_torch (auf Redstone-Block)", Blocks.REDSTONE_TORCH, Blocks.REDSTONE_TORCH,
                origin.offset(x, 0, 1), Direction.UP);
        spots.add(poweredRedstone);

        // Trockene Rinne: leer | Wasserquelle | Fackel | leer
        for (int dx = -1; dx <= 4; dx++) {
            for (int dz = 6; dz <= 8; dz++) {
                for (int y = 0; y <= 2; y++) {
                    Block block = y == 0 ? Blocks.STONE
                            : dx == -1 || dx == 4 || dz != 7 ? Blocks.GLASS : Blocks.AIR;
                    level.setBlock(origin.offset(dx, y, dz), block.defaultBlockState(), SILENT);
                }
            }
        }
        dryProbe = origin.offset(0, 1, 7);
        drySource = origin.offset(1, 1, 7);
        dryTorch = origin.offset(2, 1, 7);
    }

    /** Setzt alle Fackeln über den normalen Weg des Items, nur ohne Spieler (wie ein Werfer). */
    void placeAllWithoutPlayer() {
        for (Spot spot : spots) {
            place(spot.torch, spot.pos);
        }
    }

    /** Fackel ins Trockene setzen und danach Wasser auf sie zufließen lassen. */
    void startDryChannel(List<String> problems) {
        place(Blocks.TORCH, dryTorch);
        BlockState state = level.getBlockState(dryTorch);
        if (state.getBlock() != Blocks.TORCH) {
            problems.add("Fackel im Trockenen ließ sich nicht setzen");
        } else if (!state.getFluidState().isEmpty()) {
            problems.add("Fackel im Trockenen steht im Wasser");
        }
        level.setBlockAndUpdate(drySource, Blocks.WATER.defaultBlockState());
    }

    private void place(Block torch, BlockPos pos) {
        ItemStack stack = new ItemStack(torch);
        ((BlockItem) stack.getItem()).place(
                new DirectionalPlaceContext(level, pos, Direction.DOWN, stack, Direction.UP));
    }

    static boolean isTorch(BlockState state) {
        return state.getBlock() instanceof TorchBlock || state.getBlock() instanceof RedstoneTorchBlock;
    }

    private static boolean isWaterSource(BlockState state) {
        return state.getFluidState().getType() == Fluids.WATER && state.getFluidState().isSource();
    }

    /** Prüft das Becken, nachdem das Wasser Zeit zum Fließen hatte. Leere Liste = alles wie erwartet. */
    List<String> check(boolean withMod) {
        List<String> problems = new ArrayList<>();
        for (Spot spot : spots) {
            BlockState state = level.getBlockState(spot.pos);
            int light = level.getBrightness(LightLayer.BLOCK, spot.pos);
            details.add(spot.name + ": " + state + " Licht=" + light);
            if (withMod) {
                checkSurvived(spot, state, light, problems);
            } else if (isTorch(state)) {
                problems.add(spot.name + " wurde ohne Mod nicht weggespült");
            }
        }
        if (withMod) {
            for (Map<String, Block> torches : java.util.Arrays.asList(standing, walls)) {
                for (Map.Entry<String, Block> entry : torches.entrySet()) {
                    // Sonst stünden Fackeln aus alten Welten und Dörfern plötzlich im Wasser
                    if (!entry.getValue().defaultBlockState().getFluidState().isEmpty()) {
                        problems.add(entry.getKey() + " hat Wasser im Standard-Zustand");
                    }
                }
            }
        }
        // Kontrolle, dass Wasser im Testbereich überhaupt fließt
        if (level.getBlockState(dryProbe).getFluidState().isEmpty()) {
            problems.add("Wasser fließt im Test nicht, der Test sagt nichts aus");
        }
        BlockState dry = level.getBlockState(dryTorch);
        details.add("Fackel in der trockenen Rinne: " + dry);
        if (withMod && dry.getBlock() != Blocks.TORCH) {
            problems.add("Fackel an Land wurde von fließendem Wasser weggespült");
        } else if (withMod && !dry.getFluidState().isEmpty()) {
            problems.add("Fackel an Land hat Wasser aufgenommen");
        } else if (!withMod && isTorch(dry)) {
            problems.add("Fackel an Land wurde ohne Mod nicht weggespült");
        }
        return problems;
    }

    private void checkSurvived(Spot spot, BlockState state, int light, List<String> problems) {
        if (state.getBlock() != spot.expected) {
            problems.add(spot.name + " steht nicht mehr, dort ist " + state);
            return;
        }
        if (!isWaterSource(state)) problems.add(spot.name + " steht nicht im Wasser");
        if (spot == poweredRedstone) {
            if (state.getValue(RedstoneTorchBlock.LIT)) problems.add(spot.name + " ist nicht ausgegangen");
        } else if (state.getLightEmission() <= 0 || light < state.getLightEmission()) {
            problems.add(spot.name + " leuchtet nicht (" + light + " statt " + state.getLightEmission() + ")");
        }
    }
}
