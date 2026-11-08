package qa.md;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import vectorwing.farmersdelight.common.item.KnifeItem;

@Mod("md_port_probe")
public class PortProbe {
    public PortProbe(IEventBus bus) {
        new GameplayProbe();

        NeoForge.EVENT_BUS.addListener(this::captureTags);
        NeoForge.EVENT_BUS.addListener(this::components);
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("MD_PROBE_FAIL " + message);
    }
    private void setup() {
            int count = 0;
            for (var item : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals("mekanismdelight")) continue;
                count++;
                var stack = new ItemStack(item);
                var food = stack.get(DataComponents.FOOD);
                var consume = stack.get(DataComponents.CONSUMABLE);
                String name=id.getPath();
                if (!name.endsWith("knife") && !Set.of("alloy_jelly_medley", "formerly_robit").contains(name)) {
                    check(consume != null, name + " missing Consumable");
                    check(food != null || name.equals("fissile_fuel_drink"), name + " missing FoodProperties");
                    if (name.endsWith("shake") || name.endsWith("drink")) check(consume.animation()==ItemUseAnimation.DRINK, name + " is not drinkable");
                    if (name.endsWith("jelly")) check(consume.consumeTicks()==16, name + " not fast food");
                    if (Set.of("salted_rice_ball", "dt_drink").contains(name)) check(!consume.onConsumeEffects().isEmpty(), name+" missing effect");
                    if (name.endsWith("shake") || name.endsWith("jelly") || name.endsWith("stew") || name.endsWith("drink") || name.equals("polonium_ice_cream")) check(stack.has(DataComponents.USE_REMAINDER),name+" missing container remainder");
                }
                if (name.endsWith("knife")) {
                    check(item instanceof KnifeItem,name+" is not FD KnifeItem");
                    check(item.canPerformAction(stack,KnifeItem.KNIFE_DIG),name+" missing knife ability");
                    check(stack.getMaxDamage()>0,name+" has no durability");
                    check(stack.has(DataComponents.TOOL) && stack.has(DataComponents.ATTRIBUTE_MODIFIERS),name+" missing tool/attributes");
                }
                LogUtils.getLogger().info("MD_PROBE_ITEM {} food={} consumable={} durability={}",id,food,consume,stack.getMaxDamage());
            }
            int expected=ModList.get().isLoaded("mekanism")?16:0;
            if(ModList.get().isLoaded("mekanismtools"))expected+=6;
            if(ModList.get().isLoaded("mekanismgenerators"))expected+=2;
            if(ModList.get().isLoaded("mekanism_extras"))expected+=8;
            if(ModList.get().isLoaded("evolvedmekanism"))expected+=10;
            if(ModList.get().isLoaded("evolvedmekanism") && ModList.get().isLoaded("mekanismtools") && ModList.get().isLoaded("emtools"))expected+=3;
            check(count==expected,"registry count "+count+" != "+expected);
            LogUtils.getLogger().info("MD_PROBE_REGISTRY_PASS items={}",count);
    }
    private TagsUpdatedEvent.ServerDataLoad loadedTags;
    private void captureTags(TagsUpdatedEvent.ServerDataLoad event) { loadedTags = event; }
    private void components(net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent ignored) {
        if (loadedTags == null) return;
        var event = loadedTags;
        try {
            setup();
            int loaded=0, skipped=0;
            var ops=event.getLookupProvider().createSerializationContext(JsonOps.INSTANCE);
            Path root=Path.of(System.getProperty("md.qa.root"));
            for(String source:List.of("src/main/resources/data/mekanismdelight/recipe","src/generated/resources/data/mekanismdelight/recipe")) {
                try(var paths=Files.walk(root.resolve(source))) {
                    for(var file:paths.filter(p->p.toString().endsWith(".json")).sorted().toList()) {
                        var json=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                        String output=json.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("value").getAsString();
                        if(!BuiltInRegistries.ITEM.containsKey(Identifier.parse(output))) { skipped++; continue; }
                        var recipe=Recipe.CODEC.parse(ops,json).getOrThrow();
                        if(recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting) {
                            // Decoding alone accepts empty tags; inspect each ingredient separately below.
                        }
                        String rel=root.resolve(source).relativize(file).toString().replace('\\','/');
                        var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, Identifier.parse("mekanismdelight:"+rel.substring(0,rel.length()-5)));
                        check(event.getServerResources().getRecipeManager().byKey(key).isPresent(),"not actually loaded: "+key);
                        loaded++;
                        LogUtils.getLogger().info("MD_PROBE_RECIPE_PASS {} {}",file.getFileName(),recipe.getClass().getName());
                        if(json.has("ingredients")) for(var in:json.getAsJsonArray("ingredients"))
                            if(in.isJsonPrimitive() && in.getAsString().startsWith("#")) check(!net.minecraft.world.item.crafting.Ingredient.CODEC.parse(ops,in).getOrThrow().isEmpty(),file+" empty tag "+in);
                    }
                }
            }
            if(ModList.get().isLoaded("mekanismtools")) {
                var tag=vectorwing.farmersdelight.common.tag.ModTags.Items.KNIVES;
                for(String name:List.of("bronze", "lapis_lazuli", "osmium", "refined_glowstone", "refined_obsidian", "steel"))
                    check(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("mekanismdelight:"+name+"_knife"))).is(tag),name+" not in knives tag");
            }
            LogUtils.getLogger().info("MD_PROBE_RECIPES_PASS loaded={} skipped={}",loaded,skipped);
        } catch(Exception ex) { throw new IllegalStateException("MD_PROBE_FAIL recipe audit",ex); }
    }
}
