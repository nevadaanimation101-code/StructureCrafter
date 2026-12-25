package com.nevada.structurecrafter;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Locale;
import java.util.Set;

public final class StructureCommands {
    private static final Set<String> BUILDS = Set.of("castle", "dungeon", "wizard_tower", "arena", "village_house", "sky_island", "pyramid", "lighthouse");
    private StructureCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("structure")
            .then(Commands.literal("list").executes(ctx -> {
                ctx.getSource().sendSuccess(() -> Component.literal("Structures: castle, dungeon, wizard_tower, arena, village_house, sky_island, pyramid, lighthouse"), false);
                return 1;
            }))
            .then(Commands.literal("spawn")
                .then(Commands.argument("name", StringArgumentType.word())
                    .suggests((ctx, builder) -> { BUILDS.forEach(builder::suggest); return builder.buildFuture(); })
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "name").toLowerCase(Locale.ROOT);
                        if (!BUILDS.contains(name)) {
                            ctx.getSource().sendFailure(Component.literal("Unknown build. Try /structure list"));
                            return 0;
                        }
                        BlockPos origin = BlockPos.containing(ctx.getSource().getPosition()).offset(3, 0, 3);
                        build(ctx.getSource().getLevel(), origin, name);
                        ctx.getSource().sendSuccess(() -> Component.literal("Built " + name.replace('_', ' ') + "!"), true);
                        return 1;
                    })
                )
            )
        );
    }

    private static void put(ServerLevel level, BlockPos p, BlockState state) { level.setBlock(p, state, 3); }
    private static void fill(ServerLevel level, BlockPos o, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x=x1;x<=x2;x++) for (int y=y1;y<=y2;y++) for (int z=z1;z<=z2;z++) put(level,o.offset(x,y,z),s);
    }
    private static void hollowRoom(ServerLevel l, BlockPos o, int r, int h, BlockState wall, BlockState floor) {
        fill(l,o,-r,0,-r,r,0,r,floor);
        for(int y=1;y<=h;y++) for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++)
            if(Math.abs(x)==r || Math.abs(z)==r) put(l,o.offset(x,y,z),wall);
        fill(l,o,-r,h+1,-r,r,h+1,r,Blocks.AIR.defaultBlockState());
    }
    private static void build(ServerLevel l, BlockPos o, String name) {
        switch(name) {
            case "castle" -> castle(l,o);
            case "dungeon" -> dungeon(l,o);
            case "wizard_tower" -> tower(l,o);
            case "arena" -> arena(l,o);
            case "village_house" -> house(l,o);
            case "sky_island" -> island(l,o);
            case "pyramid" -> pyramid(l,o);
            case "lighthouse" -> lighthouse(l,o);
        }
    }
    private static void castle(ServerLevel l, BlockPos o) {
        hollowRoom(l,o,9,6,Blocks.STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState());
        fill(l,o,-1,1,-1,1,3,1,Blocks.AIR.defaultBlockState());
        for(int x : new int[]{-8,8}) for(int z : new int[]{-8,8}) {
            fill(l,o,x-1,1,z-1,x+1,12,z+1,Blocks.STONE_BRICKS.defaultBlockState());
            fill(l,o,x-2,13,z-2,x+2,13,z+2,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            put(l,o.offset(x,14,z),Blocks.IRON_BARS.defaultBlockState());
        }
        fill(l,o,-2,1,-9,2,4,-9,Blocks.AIR.defaultBlockState());
        fill(l,o,-2,1,-10,2,1,-10,Blocks.DARK_OAK_PLANKS.defaultBlockState());
        for(int x=-9;x<=9;x+=2) for(int z=-9;z<=9;z+=2) if(Math.abs(x)==9||Math.abs(z)==9) put(l,o.offset(x,7,z),Blocks.STONE_BRICK_WALL.defaultBlockState());
    }
    private static void dungeon(ServerLevel l, BlockPos o) {
        hollowRoom(l,o,8,4,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        fill(l,o,-2,1,-2,2,2,2,Blocks.AIR.defaultBlockState());
        for(int x=-6;x<=6;x+=4) for(int z=-6;z<=6;z+=4) fill(l,o,x,1,z,x,3,z,Blocks.CHAIN.defaultBlockState());
        fill(l,o,-1,1,0,1,1,0,Blocks.SOUL_LANTERN.defaultBlockState());
        fill(l,o,-2,1,7,2,2,7,Blocks.IRON_BARS.defaultBlockState());
        for(int x=-5;x<=5;x+=2) put(l,o.offset(x,1,-5),Blocks.MAGMA_BLOCK.defaultBlockState());
    }
    private static void tower(ServerLevel l, BlockPos o) {
        for(int y=0;y<19;y++) {
            int r = y<14 ? 4 : 6;
            for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) if(Math.abs(x)==r||Math.abs(z)==r) put(l,o.offset(x,y,z),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            if(y%5==0) fill(l,o,-r+1,y,-r+1,r-1,y,r-1,Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        fill(l,o,-1,1,-4,1,3,-4,Blocks.AIR.defaultBlockState());
        fill(l,o,-6,19,-6,6,19,6,Blocks.PURPLE_STAINED_GLASS.defaultBlockState());
        put(l,o.offset(0,20,0),Blocks.AMETHYST_BLOCK.defaultBlockState());
        for(int y=1;y<18;y+=3) { put(l,o.offset(0,y,-4),Blocks.SOUL_LANTERN.defaultBlockState()); put(l,o.offset(0,y,4),Blocks.SOUL_LANTERN.defaultBlockState()); }
    }
    private static void arena(ServerLevel l, BlockPos o) {
        for(int x=-12;x<=12;x++) for(int z=-12;z<=12;z++) if(x*x+z*z<=144) put(l,o.offset(x,0,z),Blocks.RED_NETHER_BRICKS.defaultBlockState());
        for(int a=0;a<360;a+=5) { double rad=Math.toRadians(a); int x=(int)Math.round(12*Math.cos(rad)),z=(int)Math.round(12*Math.sin(rad)); fill(l,o,x,1,z,x,4,z,Blocks.NETHER_BRICK_WALL.defaultBlockState()); }
        for(int x : new int[]{-7,7}) for(int z : new int[]{-7,7}) { fill(l,o,x-1,1,z-1,x+1,8,z+1,Blocks.BLACKSTONE.defaultBlockState()); put(l,o.offset(x,9,z),Blocks.SOUL_LANTERN.defaultBlockState()); }
        fill(l,o,-2,1,-2,2,2,2,Blocks.MAGMA_BLOCK.defaultBlockState());
    }
    private static void house(ServerLevel l, BlockPos o) {
        hollowRoom(l,o,5,5,Blocks.OAK_LOG.defaultBlockState(),Blocks.OAK_PLANKS.defaultBlockState());
        fill(l,o,-6,6,-6,6,6,6,Blocks.SPRUCE_STAIRS.defaultBlockState());
        fill(l,o,-1,1,-5,1,3,-5,Blocks.AIR.defaultBlockState());
        for(int x : new int[]{-3,3}) for(int z : new int[]{-5,5}) fill(l,o,x,2,z,x,3,z,Blocks.GLASS_PANE.defaultBlockState());
        put(l,o.offset(2,1,2),Blocks.CRAFTING_TABLE.defaultBlockState()); put(l,o.offset(-2,1,2),Blocks.FURNACE.defaultBlockState());
    }
    private static void island(ServerLevel l, BlockPos o) {
        for(int y=0;y<7;y++) { int r=9-y; for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) if(x*x+z*z<=r*r) put(l,o.offset(x, 8-y,z),y==0?Blocks.GRASS_BLOCK.defaultBlockState():Blocks.STONE.defaultBlockState()); }
        fill(l,o,-4,8,-4,4,8,4,Blocks.GRASS_BLOCK.defaultBlockState());
        fill(l,o,-1,9,-1,1,12,1,Blocks.OAK_LOG.defaultBlockState());
        fill(l,o,-3,12,-3,3,14,3,Blocks.OAK_LEAVES.defaultBlockState());
        put(l,o.offset(0,15,0),Blocks.GLOWSTONE.defaultBlockState());
    }
    private static void pyramid(ServerLevel l, BlockPos o) {
        for(int y=0;y<13;y++) { int r=12-y; fill(l,o,-r,y,-r,r,y,r,Blocks.SANDSTONE.defaultBlockState()); }
        fill(l,o,-2,1,10,2,5,12,Blocks.AIR.defaultBlockState());
        fill(l,o,-1,1,0,1,1,0,Blocks.CUT_SANDSTONE.defaultBlockState());
    }
    private static void lighthouse(ServerLevel l, BlockPos o) {
        for(int y=0;y<22;y++) { int r=y<3?5:3; for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) if(Math.abs(x)==r||Math.abs(z)==r) put(l,o.offset(x,y,z),((y/3)%2==0?Blocks.WHITE_CONCRETE:Blocks.RED_CONCRETE).defaultBlockState()); }
        fill(l,o,-2,1,-3,2,3,-3,Blocks.AIR.defaultBlockState());
        fill(l,o,-3,22,-3,3,22,3,Blocks.GLASS.defaultBlockState());
        put(l,o.offset(0,23,0),Blocks.SEA_LANTERN.defaultBlockState());
    }
}
