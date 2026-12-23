package com.enderio.core.common.network;

import java.io.IOException;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.FMLCommonHandler;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;

/**
 * Created by CrazyPants on 27/02/14.
 */
public class NetworkUtil {

    /** Same limit as vanilla's PacketBuffer. */
    private static final long MAX_NBT_SIZE = 2097152L;
    /** Written instead of a length that doesn't fit in a short, the length follows as an int. */
    private static final short LONG_NBT = -2;

    public static NBTTagCompound readNBTTagCompound(ByteBuf dataIn) {
        try {
            int size = dataIn.readShort();
            if (size == LONG_NBT) {
                size = dataIn.readInt();
                if (size < 0 || size > dataIn.readableBytes()) {
                    throw new DecoderException("Invalid NBT length " + size);
                }
            }
            if (size < 0) {
                return null;
            } else {
                byte[] buffer = new byte[size];
                dataIn.readBytes(buffer);
                return CompressedStreamTools.func_152457_a(buffer, new NBTSizeTracker(MAX_NBT_SIZE));
            }
        } catch (IOException e) {
            FMLCommonHandler.instance().raiseException(e, "Custom Packet", true);
            return null;
        }
    }

    public static void writeNBTTagCompound(NBTTagCompound compound, ByteBuf dataout) {
        try {
            if (compound == null) {
                dataout.writeShort(-1);
            } else {
                byte[] buf = CompressedStreamTools.compress(compound);
                if (buf.length > Short.MAX_VALUE) {
                    dataout.writeShort(LONG_NBT);
                    dataout.writeInt(buf.length);
                } else {
                    dataout.writeShort(buf.length);
                }
                dataout.writeBytes(buf);
            }
        } catch (IOException e) {
            FMLCommonHandler.instance().raiseException(e, "PacketUtil.readTileEntityPacket.writeNBTTagCompound", true);
        }
    }

    public static byte[] readByteArray(ByteBuf buf) {
        int size = buf.readMedium();
        byte[] res = new byte[size];
        buf.readBytes(res);
        return res;
    }

    public static void writeByteArray(ByteBuf buf, byte[] arr) {
        buf.writeMedium(arr.length);
        buf.writeBytes(arr);
    }
}
