package de.maxi.underwatertorches.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Minecraft fragt in BlockDynamicLiquid.isBlocked, ob ein Block das Wasser aufhält (wie Schilder und Leitern).
 * Hier kommt an den Anfang dieser Methode: if (TorchWater.isTorch(state)) return true;
 */
public class TorchTransformer implements IClassTransformer {
    private static final String WATER = "net.minecraft.block.BlockDynamicLiquid";
    // Name in der Entwicklungsumgebung und im fertigen Spiel
    private static final String METHOD_DEV = "isBlocked";
    private static final String METHOD_GAME = "func_176372_g";
    private static final String STATE = "Lnet/minecraft/block/state/IBlockState;";
    private static final String DESC = "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;" + STATE + ")Z";

    private static volatile boolean patched;

    public static boolean isPatched() {
        return patched;
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !WATER.equals(transformedName)) return bytes;
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        for (MethodNode method : node.methods) {
            if (!DESC.equals(method.desc)) continue;
            if (!METHOD_DEV.equals(method.name) && !METHOD_GAME.equals(method.name)) continue;
            method.instructions.insert(torchesBlockWater());
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            patched = true;
            return writer.toByteArray();
        }
        return bytes; // Methode nicht gefunden: Spiel unverändert lassen, die Mod meldet es im Log
    }

    private static InsnList torchesBlockWater() {
        LabelNode noTorch = new LabelNode();
        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 3)); // 0 = this, 1 = Welt, 2 = Position, 3 = Block
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "de/maxi/underwatertorches/TorchWater", "isTorch",
                "(" + STATE + ")Z", false));
        code.add(new JumpInsnNode(Opcodes.IFEQ, noTorch));
        code.add(new InsnNode(Opcodes.ICONST_1));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(noTorch);
        code.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
        return code;
    }
}
