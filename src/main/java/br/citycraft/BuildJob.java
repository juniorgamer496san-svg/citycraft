package br.citycraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.List;

/** Fila de blocos colocada aos poucos, para nunca gerar tudo em um único tick. */
public class BuildJob {
    private static final int BLOCOS_POR_TICK = 150;
    private static final List<BuildJob> ATIVOS = new ArrayList<>();

    private record Step(BlockPos pos, BlockState state, String sign) {}

    private final List<Step> steps = new ArrayList<>();
    private final ServerWorld world;
    private final ServerBossBar bar;
    private int next;

    public BuildJob(ServerWorld world, String titulo) {
        this.world = world;
        this.bar = new ServerBossBar(Text.literal(titulo), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);
    }

    public void set(BlockPos pos, BlockState state) { steps.add(new Step(pos.toImmutable(), state, null)); }

    public void sign(BlockPos pos, BlockState state, String texto) { steps.add(new Step(pos.toImmutable(), state, texto)); }

    public void start(ServerPlayerEntity player) {
        bar.setPercent(0f);
        bar.addPlayer(player);
        ATIVOS.add(this);
    }

    private boolean tick() {
        int fim = Math.min(next + BLOCOS_POR_TICK, steps.size());
        for (; next < fim; next++) {
            Step s = steps.get(next);
            world.setBlockState(s.pos(), s.state(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            if (s.sign() != null && world.getBlockEntity(s.pos()) instanceof SignBlockEntity placa) {
                SignText texto = placa.getFrontText();
                String[] linhas = s.sign().split("\n");
                for (int i = 0; i < linhas.length && i < 4; i++) texto = texto.withMessage(i, Text.literal(linhas[i]));
                placa.setText(texto, true);
            }
        }
        if (next > 0) {
            BlockPos p = steps.get(next - 1).pos();
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 4, 0.5, 0.3, 0.5, 0.0);
        }
        bar.setPercent(steps.isEmpty() ? 1f : (float) next / steps.size());
        if (next < steps.size()) return false;
        bar.clearPlayers();
        return true;
    }

    public static void tickAll() { ATIVOS.removeIf(BuildJob::tick); }

    public static void clear() {
        ATIVOS.forEach(j -> j.bar.clearPlayers());
        ATIVOS.clear();
    }
}
