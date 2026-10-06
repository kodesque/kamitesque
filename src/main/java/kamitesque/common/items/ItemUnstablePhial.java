package kamitesque.common.items;

import kamitesque.common.templates.ItemKTBase;
import kamitesque.common.world.TeleporterGateless;
import kamitesque.init.KTItems;
import kamitesque.root.Main;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.jetbrains.annotations.NotNull;

public class ItemUnstablePhial extends ItemKTBase {
    public ItemUnstablePhial(String name, String... variants) {
        super(name, variants);
    }

    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn)
    {
        ItemStack stack = playerIn.getHeldItemMainhand();
        if (stack.getMetadata() == 0 || worldIn.isRemote) return new ActionResult<>(EnumActionResult.FAIL, playerIn.getHeldItem(handIn));

        int meta = stack.getMetadata();
        int dimension = 0;

        switch (meta) {
            case 1: {
                dimension = -1;
                break;
            }
            case 2: {
                dimension = 1;
                break;
            }
            default: {
                return new ActionResult<>(EnumActionResult.FAIL, playerIn.getHeldItem(handIn));
            }
        }

        if (dimension == playerIn.dimension) {
            dimension = 0;
        }

        if (dimension == 1) {
            playerIn.changeDimension(dimension);
        } else {
            playerIn.changeDimension(dimension, new TeleporterGateless((WorldServer) playerIn.world));
        }

        playerIn.playSound(
                SoundEvents.BLOCK_GLASS_BREAK,
                1.0F,
                1.0F);

        playerIn.playSound(
                SoundEvents.BLOCK_PORTAL_TRAVEL,
                1.0F,
                1.0F);

        if (!playerIn.isCreative()) {
            playerIn.getHeldItemMainhand().shrink(1);
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, playerIn.getHeldItem(handIn));
    }

    public @NotNull String getItemStackDisplayName(ItemStack stack) {

        int meta = stack.getMetadata();

        if (meta == 0) {
            return super.getItemStackDisplayName(new ItemStack(this));
        }

        String baseBit = KTItems.reinforced_phial.getItemStackDisplayName(new ItemStack(KTItems.reinforced_phial));
        String portalBit = new TextComponentTranslation( "tooltip." + Main.MODID + ".portal").getFormattedText();
        String unstableBit = new TextComponentTranslation( "tooltip." + Main.MODID + ".unstable").getFormattedText();

        switch (stack.getMetadata()) {
            case 1: {
                portalBit = new TextComponentTranslation("tooltip." + Main.MODID + ".portal.nether").getFormattedText();
                break;
            }
            case 2: {
                portalBit = new TextComponentTranslation("tooltip." + Main.MODID + ".portal.end").getFormattedText();
                break;
            }
        }

        return baseBit + ": " + unstableBit + " " + portalBit;
    }
}
