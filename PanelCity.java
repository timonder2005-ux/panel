package panelcity;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class PanelCity implements ModInitializer {
    static final BlockState WALL   = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
    static final BlockState WINDOW = Blocks.GLASS_PANE.defaultBlockState();
    static final BlockState FLOOR  = Blocks.STONE_BRICKS.defaultBlockState();
    static final BlockState LAMP   = Blocks.SEA_LANTERN.defaultBlockState();
    static final BlockState AIR    = Blocks.AIR.defaultBlockState();
    static final BlockState ROAD   = Blocks.BLACK_CONCRETE.defaultBlockState();

    // Размер панельки: 36 x 12, этаж = 3 блока
    static final int W = 36, D = 12, FLOOR_H = 3;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) ->
            dispatcher.register(Commands.literal("panelcity")
                .executes(ctx -> run(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()), Integer.MAX_VALUE))
                .then(Commands.argument("floors", IntegerArgumentType.integer(1, 7000))
                    .executes(ctx -> run(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()),
                            IntegerArgumentType.getInteger(ctx, "floors"))))));
    }

    static int run(ServerLevel level, BlockPos origin, int wantedFloors) {
        int baseY = origin.getY();
        int room = level.getMaxY() - baseY;            // сколько блоков вверх реально есть
        int floors = Math.min(wantedFloors, Math.max(1, room / FLOOR_H));
        int step = W + 14;                              // дорога между домами
        for (int gx = -1; gx <= 1; gx++)
            for (int gz = -1; gz <= 1; gz++)
                tower(level, origin.offset(gx * step, 0, gz * (D + 14)), floors);
        return floors;
    }

    static void tower(ServerLevel l, BlockPos o, int floors) {
        int h = floors * FLOOR_H;
        // дорога вокруг
        for (int x = -7; x < W + 7; x++) for (int z = -7; z < D + 7; z++)
            l.setBlock(o.offset(x, -1, z), ROAD, 2);
        for (int y = 0; y < h; y++) {
            int f = y % FLOOR_H;
            for (int x = 0; x < W; x++) for (int z = 0; z < D; z++) {
                boolean edge = x == 0 || z == 0 || x == W - 1 || z == D - 1;
                BlockState s;
                if (f == 0) s = FLOOR;
                else if (!edge) s = AIR;
                else if (f == 1 && x % 4 == 2 && x != 0 && x != W - 1 || f == 1 && z % 4 == 2 && (x == 0 || x == W - 1)) s = WINDOW;
                else if (f == 2 && x % 4 == 2 && z != 0 && z != D - 1 && false) s = LAMP;
                else s = WALL;
                l.setBlock(o.offset(x, y, z), s, 2);
            }
        }
    }
}
