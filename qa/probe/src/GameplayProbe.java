package qa.md;

import com.mojang.logging.LogUtils;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import java.util.*;
import java.nio.file.*;

public final class GameplayProbe {
    private static final BlockPos CHEST=new BlockPos(0,91,0);
    public GameplayProbe() {
        NeoForge.EVENT_BUS.addListener(this::start);
        NeoForge.EVENT_BUS.addListener(this::login);
    }
    static void check(boolean ok,String text) {if(!ok)throw new IllegalStateException(text);}
    static Item item(String path) {return BuiltInRegistries.ITEM.getValue(Identifier.parse("mekanismdelight:"+path));}
    static void pass(String test) {LogUtils.getLogger().info("MD_GAMEPLAY_CASE_PASS {}",test);}
    private void start(ServerStartedEvent e) {
        var server=e.getServer();var level=server.overworld();
        try {
            var items=BuiltInRegistries.ITEM.stream().filter(x->BuiltInRegistries.ITEM.getKey(x).getNamespace().equals("mekanismdelight")).sorted(Comparator.comparing(x->BuiltInRegistries.ITEM.getKey(x).toString())).toList();
            recipes(server);
            boolean persisted=false;
            if(level.getBlockEntity(CHEST) instanceof ChestBlockEntity old && old.getItem(26).is(Items.PAPER)) {
                int count=0;
                var second=level.getBlockEntity(CHEST.east(3)) instanceof ChestBlockEntity c2 ? c2 : null;
                for(int i=0;i<52;i++) {
                    var saved=i<26?old.getItem(i):second==null?ItemStack.EMPTY:second.getItem(i-26);
                    if(saved.isEmpty())continue;
                    check(BuiltInRegistries.ITEM.getKey(saved.getItem()).getNamespace().equals("mekanismdelight"),"saved chest lost mod item");count++;
                }
                check(count==items.size(),"persisted item count "+count+" != "+items.size());
                if(!items.isEmpty())check(level.getBlockState(new BlockPos(-2,91,0)).is(BuiltInRegistries.BLOCK.getValue(Identifier.parse("mekanismdelight:alloy_jelly_medley"))),"saved medley block lost");
                persisted=true;pass("world_reload_mod_inventory_and_block");
            }
            for(int x=-8;x<=8;x++)for(int z=-5;z<=12;z++){
                level.setBlock(new BlockPos(x,90,z),(x%3==0?Blocks.SEA_LANTERN:Blocks.SMOOTH_STONE).defaultBlockState(),3);
                for(int y=91;y<=94;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),3);
            }
            var player=FakePlayerFactory.getMinecraft(level);player.setGameMode(GameType.SURVIVAL);player.setPos(4.5,91,4.5);
            int foodCount=0;
            for(Item it:items) {
                String name=BuiltInRegistries.ITEM.getKey(it).getPath();
                if(!it.components().has(DataComponents.CONSUMABLE) || name.equals("antimatter_stew"))continue;
                player.removeAllEffects();player.getInventory().clearContent();player.getFoodData().setFoodLevel(0);player.getFoodData().setSaturation(0);
                player.setHealth(20);var stack=new ItemStack(it);player.setItemInHand(InteractionHand.MAIN_HAND,stack);
                double before=0;
                var radiation=player.getCapability(mekanism.common.capabilities.Capabilities.RADIATION_ENTITY);
                if(radiation!=null){radiation.set(0.0000001);before=radiation.getRadiation();}
                if(name.endsWith("shake")) {
                    for(var effect:List.of(MobEffects.POISON,MobEffects.SLOWNESS,MobEffects.WEAKNESS,MobEffects.MINING_FATIGUE,MobEffects.BLINDNESS,MobEffects.HUNGER,MobEffects.NAUSEA,MobEffects.WITHER,MobEffects.DARKNESS,MobEffects.LEVITATION,MobEffects.UNLUCK))player.addEffect(new MobEffectInstance(effect,1200));
                    player.addEffect(new MobEffectInstance(MobEffects.SPEED,1200));
                }
                check(stack.use(level,player,InteractionHand.MAIN_HAND).consumesAction(),name+" cannot start consumption");
                ItemStack result=stack.finishUsingItem(level,player);player.stopUsingItem();
                var food=it.components().get(DataComponents.FOOD);
                if(food!=null && food.nutrition()>0)check(player.getFoodData().getFoodLevel()>0,name+" did not feed player");
                if(it.components().has(DataComponents.USE_REMAINDER)) {
                    var expected=it.components().get(DataComponents.USE_REMAINDER).convertInto().create();
                    check(ItemStack.isSameItem(result,expected),name+" wrong remainder "+result);
                } else check(result.isEmpty(),name+" not consumed");
                if(name.endsWith("shake")) {
                    int harmful=(int)player.getActiveEffects().stream().filter(f->f.getEffect().value().getCategory()==MobEffectCategory.HARMFUL).count();
                    int maximum=switch(name){case "infused_shake"->1;case "reinforced_shake"->2;case "atomic_shake"->4;case "radiance_shake","hypercharged_shake"->6;case "thermonuclear_shake","subatomic_shake"->8;case "shining_shake","singular_shake"->10;default->10000;};
                    check(harmful==Math.max(0,11-maximum),name+" removal count "+harmful);
                    check(player.hasEffect(MobEffects.SPEED),name+" removed beneficial effect");
                }
                if(name.equals("salted_rice_ball"))check(player.hasEffect(vectorwing.farmersdelight.common.registry.ModEffects.COMFORT),"missing Comfort after use");
                if(name.equals("dt_drink"))check(player.hasEffect(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT),"missing Nourishment after use");
                if(name.contains("polonium")||name.contains("plutonium")||name.equals("fissile_fuel_drink"))check(radiation!=null && radiation.getRadiation()>before,name+" did not radiate");
                pass("consume_"+name);foodCount++;
            }
            if(!items.isEmpty()) {
                var zombie=new Zombie(EntityType.ZOMBIE,level);zombie.setPos(4,91,4);float hp=zombie.getHealth();
                new ItemStack(item("robit_stew")).finishUsingItem(level,zombie);
                check(zombie.getHealth()==hp-2,"Robit stew damage mismatch");pass("robit_stew_damage");
                // Deterministic seed only affects this disposable QA world's RNG, not production.
                long seed=0;while(net.minecraft.util.RandomSource.create(seed).nextInt(100)!=0)seed++;
                player.getInventory().clearContent();player.getFoodData().setFoodLevel(0);level.getRandom().setSeed(seed);
                new ItemStack(item("sps_pie")).finishUsingItem(level,player);
                check(player.getInventory().countItem(mekanism.common.registries.MekanismItems.ANTIMATTER_PELLET.get())==1,"SPS reward not received");pass("sps_one_percent_reward_seeded");
                var doomed=new Zombie(EntityType.ZOMBIE,level);doomed.setPos(100,100,100);
                seed=0;while(net.minecraft.util.RandomSource.create(seed).nextFloat()>0.01F)seed++;
                level.getRandom().setSeed(seed);new ItemStack(item("antimatter_stew")).finishUsingItem(level,doomed);
                check(doomed.getHealth()==0,"Antimatter stew did not kill consumer");pass("antimatter_explosion_and_death");
                var medley=BuiltInRegistries.BLOCK.getValue(Identifier.parse("mekanismdelight:alloy_jelly_medley"));var pos=new BlockPos(-2,91,0);
                level.setBlock(pos,medley.defaultBlockState(),3);var feast=(vectorwing.farmersdelight.common.block.FeastBlock)medley;
                player.getInventory().clearContent();player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.GLASS_BOTTLE,3));
                for(int count=3;count>0;count--){
                    var state=level.getBlockState(pos);check(state.getValue(feast.getServingsProperty())==count,"bad serving count");
                    var expected=feast.getServingItem(state).getItem();
                    feast.useItemOn(player.getMainHandItem(),state,level,pos,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
                    check(player.getInventory().countItem(expected)==1,"missing jelly serving");
                }
                check(level.getBlockState(pos).getValue(feast.getServingsProperty())==0,"medley not empty");pass("medley_three_servings");
                level.setBlock(pos,medley.defaultBlockState(),3);
                if(net.neoforged.fml.ModList.get().isLoaded("mekanismtools")) {
                    for(String material:List.of("bronze","lapis_lazuli","osmium","refined_glowstone","refined_obsidian","steel")) {
                        ItemStack knife=new ItemStack(item(material+"_knife"));var pumpkin=new BlockPos(4,91,0);level.setBlock(pumpkin,Blocks.PUMPKIN.defaultBlockState(),3);
                        player.setItemInHand(InteractionHand.MAIN_HAND,knife);
                        knife.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pumpkin),Direction.NORTH,pumpkin,false)));
                        check(level.getBlockState(pumpkin).is(Blocks.CARVED_PUMPKIN),material+" did not carve pumpkin");check(knife.getDamageValue()==1,material+" carving durability");
                        var boardPos=new BlockPos(5,91,0);level.setBlock(boardPos,vectorwing.farmersdelight.common.registry.ModBlocks.CUTTING_BOARD.get().defaultBlockState(),3);
                        var board=(vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity)level.getBlockEntity(boardPos);
                        board.addItem(new ItemStack(mekanism.common.registries.MekanismItems.ROBIT.get()));
                        check(board.processStoredItemUsingTool(knife,player),material+" cutting board did not process Robit");check(board.isEmpty(),"cutting board still full");pass("knife_carve_cut_"+material);
                    }
                }
            }
            level.setBlock(CHEST,Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,Direction.SOUTH),3);
            var chest=(ChestBlockEntity)level.getBlockEntity(CHEST);
            level.setBlock(CHEST.east(3),Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING,Direction.SOUTH),3);
            var second=(ChestBlockEntity)level.getBlockEntity(CHEST.east(3));
            for(int i=0;i<items.size();i++)(i<26?chest:second).setItem(i<26?i:i-26,new ItemStack(items.get(i)));
            second.setChanged();
            chest.setItem(26,new ItemStack(Items.PAPER));chest.setChanged();
            LogUtils.getLogger().info("MD_GAMEPLAY_PASS foods={} items={} reloaded={}",foodCount,items.size(),persisted);
            Path status=Path.of(System.getProperty("md.qa.root"),"evidence","gameplay-"+items.size()+"-"+(persisted?"reload":"first")+".json");
            Files.writeString(status,"{\"pass\":true,\"food_count\":"+foodCount+",\"items\":"+items.size()+",\"world_reloaded\":"+persisted+"}\n");
        }catch(Throwable failure){LogUtils.getLogger().error("MD_GAMEPLAY_FAIL",failure);}
    }
    private void recipes(net.minecraft.server.MinecraftServer server) throws Exception {
        var level=server.overworld();
        var ops=server.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        var context=net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level);
        int count=0;
        for(var holder:server.getRecipeManager().getRecipes()) {
            if(!holder.id().identifier().getNamespace().equals("mekanismdelight"))continue;
            var recipe=holder.value();
            String path=holder.id().identifier().getPath();
            Path root=Path.of(System.getProperty("md.qa.root"));
            Path file=root.resolve("src/main/resources/data/mekanismdelight/recipe/"+path+".json");
            if(!Files.exists(file))file=root.resolve("src/generated/resources/data/mekanismdelight/recipe/"+path+".json");
            var data=com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            String output=data.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("value").getAsString();
            ItemStack result=null;
            if(recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting) {
                var stacks=new ArrayList<ItemStack>();int width,height;
                if(data.has("pattern")) {
                    var pattern=data.getAsJsonArray("pattern");width=pattern.get(0).getAsString().length();height=pattern.size();
                    for(var row:pattern)for(char c:row.getAsString().toCharArray()) {
                        if(c==' ')stacks.add(ItemStack.EMPTY);
                        else stacks.add(new ItemStack(net.minecraft.world.item.crafting.Ingredient.CODEC.parse(ops,data.getAsJsonObject("key").get(String.valueOf(c))).getOrThrow().items().findFirst().orElseThrow()));
                    }
                }else{
                    for(var input:data.getAsJsonArray("ingredients"))stacks.add(new ItemStack(net.minecraft.world.item.crafting.Ingredient.CODEC.parse(ops,input).getOrThrow().items().findFirst().orElseThrow()));
                    width=Math.min(3,stacks.size());height=(stacks.size()+width-1)/width;
                    while(stacks.size()<width*height)stacks.add(ItemStack.EMPTY);
                }
                var input=net.minecraft.world.item.crafting.CraftingInput.of(width,height,stacks);
                check(crafting.matches(input,level),path+" crafting does not match real inputs");result=crafting.assemble(input);
            }else if(recipe instanceof vectorwing.farmersdelight.common.crafting.CookingPotRecipe cooking){
                var inventory=new net.neoforged.neoforge.items.ItemStackHandler(6);int slot=0;
                for(var ingredient:cooking.getIngredients())inventory.setStackInSlot(slot++,new ItemStack(ingredient.items().findFirst().orElseThrow()));
                var input=new net.neoforged.neoforge.items.wrapper.RecipeWrapper(inventory);
                check(cooking.getCookTime()==data.get("cookingtime").getAsInt(),path+" cooking duration changed");
                check(cooking.getOutputContainer().is(path.endsWith("dt_drink")?Items.GLASS_BOTTLE:Items.BOWL),path+" cooking container lost");
                check(cooking.matches(input,level),path+" cooking inputs rejected");result=cooking.assemble(input);
            }else if(recipe instanceof mekanism.api.recipes.ItemStackChemicalToItemStackRecipe chemical){
                var input=chemical.getItemInput().getRepresentations(context).getFirst();var gas=chemical.getChemicalInput().getRepresentations(context).getFirst();
                if(path.equals("nucleosynthesizing/antimatter_stew"))check(!chemical.perTickUsage(),"antimatter must be consumed once per operation");
                check(chemical.test(input,gas),path+" machine inputs rejected");result=chemical.getOutput(input,gas).create();
            }else if(recipe instanceof mekanism.api.recipes.PressurizedReactionRecipe reaction){
                var input=reaction.getInputSolid().getRepresentations(context).getFirst();var fluid=reaction.getInputFluid().getRepresentations(context).getFirst();var gas=reaction.getInputChemical().getRepresentations(context).getFirst();
                check(reaction.test(input,fluid,gas),path+" reaction inputs rejected");result=reaction.getOutput(input,fluid,gas).item().create();
            }else if(recipe instanceof vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe){
                // Real block-entity processing tested separately with all six knives.
                continue;
            }else throw new IllegalStateException("Uncovered recipe "+path);
            check(result!=null && BuiltInRegistries.ITEM.getKey(result.getItem()).toString().equals(output),path+" wrong output "+result);
            pass("recipe_match_assemble_"+path);count++;
        }
        pass("recipe_matching_total_"+count);
    }

    private void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p && p.getGameProfile().name().equals("MDPortQA")){
            p.setGameMode(GameType.CREATIVE);p.teleportTo(p.level().getServer().overworld(),0.5,91,4.5,Set.of(),180,15,true);
            var chest=p.level().getBlockEntity(CHEST);var other=p.level().getBlockEntity(CHEST.east(3));
            if(chest instanceof ChestBlockEntity c && other instanceof ChestBlockEntity c2)p.openMenu(new net.minecraft.world.SimpleMenuProvider(
                    (id,inventory,user)->net.minecraft.world.inventory.ChestMenu.sixRows(id,inventory,new net.minecraft.world.CompoundContainer(c,c2)),
                    net.minecraft.network.chat.Component.literal("MekanismDelight / 26.1.2 QA")));
        }
    }
}
