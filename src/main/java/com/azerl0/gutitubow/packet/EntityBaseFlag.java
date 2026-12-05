package com.azerl0.gutitubow.packet;

public final class EntityBaseFlag {
    private EntityBaseFlag() {}

    // https://minecraft.wiki/w/Java_Edition_protocol/Entity_metadata#Entity_Metadata_Format:~:text=of%20the%20painting.-,Entity%20Metadata,-%5Bedit%20%7C
    public static final byte ON_FIRE = 0x01;
    public static final byte SNEAKING = 0x02;
    public static final byte SPRINTING = 0x08;
    public static final byte SWIMMING = 0x10;
    public static final byte INVISIBLE = 0x20;
    public static final byte GLOWING = 0x40;
    public static final byte GLIDING = (byte) 0x80;
}