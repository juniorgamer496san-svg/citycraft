package br.citycraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Agachado: muda o tamanho. Dois cliques no mesmo bloco: gera (para o leste e o sul). */
public class CityItem extends Item {
    private static final int PASSO = 22;
    private static final int ALTURA = 24;
    private static final String[] NOMES = {"Pequena", "Média", "Grande"};
    private static final Map<UUID, Integer> TAMANHO = new HashMap<>();
    private static final Map<UUID, BlockPos> CONFIRMA = new HashMap<>();

    public CityItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        if (!(ctx.getWorld() instanceof ServerWorld world) || !(ctx.getPlayer() instanceof ServerPlayerEntity player))
            return ActionResult.SUCCESS;
        UUID id = player.getUuid();
        int t = TAMANHO.getOrDefault(id, 0);
        if (player.isSneaking()) {
            t = (t + 1) % 3;
            TAMANHO.put(id, t);
            CONFIRMA.remove(id);
            player.sendMessage(Text.literal("Cidade " + NOMES[t]), true);
            return ActionResult.SUCCESS;
        }
        BlockPos o = ctx.getBlockPos();
        int n = t + 2;
        int lado = n * PASSO + 9;
        if (!o.equals(CONFIRMA.get(id))) {
            CONFIRMA.put(id, o.toImmutable());
            player.sendMessage(Text.literal("ATENÇÃO: isso APAGA uma área de " + lado + "x" + lado + ". Clique de novo para confirmar."), false);
            return ActionResult.SUCCESS;
        }
        CONFIRMA.remove(id);
        BuildJob job = new BuildJob(world, "Construindo cidade " + NOMES[t]);
        terreno(job, o, lado);
        for (int k = 0; k <= n; k++) RoadItem.road(job, o.add(0, 0, k * PASSO + 4), lado, 1, true, 5);
        for (int k = 0; k <= n; k++) RoadItem.road(job, o.add(k * PASSO + 4, 0, 0), lado, 1, false, 5);
        for (int a = 0; a <= n; a++)
            for (int b = 0; b <= n; b++)
                for (int x = 2; x <= 6; x++)
                    for (int z = 2; z <= 6; z++)
                        job.set(o.add(a * PASSO + x, 0, b * PASSO + z), Blocks.GRAY_CONCRETE.getDefaultState());
        Random r = new Random(o.asLong());
        int lote = 0;
        for (int a = 0; a < n; a++)
            for (int b = 0; b < n; b++, lote++)
                lote(job, o.add(a * PASSO + 11, 0, b * PASSO + 11), lote, r);
        job.start(player);
        return ActionResult.SUCCESS;
    }

    private static void terreno(BuildJob job, BlockPos o, int lado) {
        for (int x = 0; x < lado; x++)
            for (int z = 0; z < lado; z++) {
                job.set(o.add(x, 0, z), Blocks.GRASS_BLOCK.getDefaultState());
                for (int y = 1; y <= ALTURA; y++) job.set(o.add(x, y, z), Blocks.AIR.getDefaultState());
            }
    }

    private static void lote(BuildJob job, BlockPos p, int indice, Random r) {
        switch (indice % 5) {
            case 0 -> predio(job, p, 1, Blocks.BRICKS, "Casa " + (indice + 1));
            case 1 -> predio(job, p, 3 + r.nextInt(3), Blocks.QUARTZ_BLOCK, "Edifício Aurora\nnº " + (indice + 1));
            case 2 -> { predio(job, p, 1, Blocks.SANDSTONE, "Padaria\nPão Quente"); balcao(job, p, Blocks.SMOKER); }
            case 3 -> { predio(job, p, 1, Blocks.WHITE_CONCRETE, "Mercado\nBom Preço"); balcao(job, p, Blocks.BARREL); }
            default -> praca(job, p);
        }
    }

    /** Prédio 9x9 com porta, janelas, luz, escada de mão e placa. */
    private static void predio(BuildJob job, BlockPos p, int andares, Block parede, String nome) {
        for (int f = 0; f < andares; f++) {
            int base = f * 4;
            for (int x = 0; x < 9; x++)
                for (int z = 0; z < 9; z++) {
                    job.set(p.add(x, base, z), Blocks.SPRUCE_PLANKS.getDefaultState());
                    boolean borda = x == 0 || x == 8 || z == 0 || z == 8;
                    boolean canto = (x == 0 || x == 8) && (z == 0 || z == 8);
                    for (int y = 1; y <= 3 && borda; y++) {
                        boolean janela = y == 2 && !canto && (x + z) % 3 != 0;
                        job.set(p.add(x, base + y, z), (janela ? Blocks.GLASS : parede).getDefaultState());
                    }
                }
            job.set(p.add(2, base + 4, 4), Blocks.SEA_LANTERN.getDefaultState());
        }
        int teto = andares * 4;
        for (int x = 0; x < 9; x++)
            for (int z = 0; z < 9; z++)
                if (!(x == 2 && z == 4)) job.set(p.add(x, teto, z), Blocks.SMOOTH_STONE.getDefaultState());
        job.set(p.add(4, teto, 4), Blocks.SEA_LANTERN.getDefaultState());
        // apoio e escada de mão entre os andares
        for (int y = 1; andares > 1 && y <= teto; y++) {
            job.set(p.add(7, y, 7), parede.getDefaultState());
            job.set(p.add(6, y, 7), Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
        }
        BlockState porta = Blocks.OAK_DOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH);
        job.set(p.add(4, 1, 0), porta.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        job.set(p.add(4, 2, 0), porta.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        job.set(p.add(4, 3, 0), parede.getDefaultState());
        job.sign(p.add(4, 3, -1), Blocks.OAK_WALL_SIGN.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH), nome);
    }

    private static void balcao(BuildJob job, BlockPos p, Block equipamento) {
        for (int x = 1; x <= 5; x++) job.set(p.add(x, 1, 6), equipamento.getDefaultState());
        job.set(p.add(6, 1, 3), Blocks.SMOOTH_QUARTZ.getDefaultState());
    }

    private static void praca(BuildJob job, BlockPos p) {
        for (int i = 0; i < 9; i++) job.set(p.add(4, 0, i), Blocks.STONE_BRICKS.getDefaultState());
        for (int[] c : new int[][]{{1, 1}, {7, 1}, {1, 7}, {7, 7}}) {
            for (int y = 1; y <= 3; y++) job.set(p.add(c[0], y, c[1]), Blocks.OAK_LOG.getDefaultState());
            for (int x = -1; x <= 1; x++)
                for (int z = -1; z <= 1; z++)
                    job.set(p.add(c[0] + x, 4, c[1] + z), Blocks.OAK_LEAVES.getDefaultState().with(Properties.PERSISTENT, true));
        }
    }
}
