package br.citycraft;

import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Clique no ponto A e depois no B. Agachado: muda a largura. */
public class RoadItem extends Item {
    private record Ponto(ServerWorld world, BlockPos pos) {}
    private static final Map<UUID, Ponto> INICIO = new HashMap<>();
    private static final Map<UUID, Integer> LARGURA = new HashMap<>();

    public RoadItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        if (!(ctx.getWorld() instanceof ServerWorld world) || !(ctx.getPlayer() instanceof ServerPlayerEntity player))
            return ActionResult.SUCCESS;
        UUID id = player.getUuid();
        int largura = LARGURA.getOrDefault(id, 5);
        if (player.isSneaking()) {
            largura = largura >= 9 ? 3 : largura + 2;
            LARGURA.put(id, largura);
            player.sendMessage(Text.literal("Largura da pista: " + largura), true);
            return ActionResult.SUCCESS;
        }
        BlockPos b = ctx.getBlockPos();
        Ponto a = INICIO.remove(id);
        if (a == null || a.world() != world) {
            INICIO.put(id, new Ponto(world, b));
            player.sendMessage(Text.literal("Ponto A marcado. Clique no ponto B."), true);
            return ActionResult.SUCCESS;
        }
        boolean eixoX = Math.abs(b.getX() - a.pos().getX()) >= Math.abs(b.getZ() - a.pos().getZ());
        int comprimento = (eixoX ? b.getX() - a.pos().getX() : b.getZ() - a.pos().getZ());
        if (Math.abs(comprimento) > 256) {
            player.sendMessage(Text.literal("Rua longa demais (máximo de 256 blocos)."), true);
            return ActionResult.SUCCESS;
        }
        BuildJob job = new BuildJob(world, "Construindo rua");
        road(job, a.pos(), Math.abs(comprimento) + 1, Integer.signum(comprimento) < 0 ? -1 : 1, eixoX, largura);
        job.start(player);
        return ActionResult.SUCCESS;
    }

    static void road(BuildJob job, BlockPos inicio, int comprimento, int sentido, boolean eixoX, int largura) {
        int meia = largura / 2;
        for (int i = 0; i < comprimento; i++) {
            for (int l = -meia - 2; l <= meia + 2; l++) {
                BlockPos p = eixoX ? inicio.add(i * sentido, 0, l) : inicio.add(l, 0, i * sentido);
                boolean calcada = Math.abs(l) > meia;
                boolean faixa = (i == 2 || i == 3 || i == comprimento - 3 || i == comprimento - 4) && Math.floorMod(l, 2) == 0;
                var bloco = calcada ? Blocks.SMOOTH_STONE
                        : faixa ? Blocks.WHITE_CONCRETE
                        : l == 0 ? Blocks.YELLOW_CONCRETE : Blocks.GRAY_CONCRETE;
                job.set(p, bloco.getDefaultState());
                for (int h = 1; h <= 4; h++) job.set(p.up(h), Blocks.AIR.getDefaultState());
                if (Math.abs(l) == meia + 2 && i % 10 == 5) {
                    for (int h = 1; h <= 3; h++) job.set(p.up(h), Blocks.COBBLESTONE_WALL.getDefaultState());
                    job.set(p.up(4), Blocks.SEA_LANTERN.getDefaultState());
                }
            }
        }
    }
}
