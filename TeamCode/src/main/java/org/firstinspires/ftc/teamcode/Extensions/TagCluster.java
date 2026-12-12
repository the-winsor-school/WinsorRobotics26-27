package org.firstinspires.ftc.teamcode.Extensions;

/**
 * A cluster is a group of four AprilTags that are typically used together for a specific purpose, such as scoring or navigation.
 * The 4 tags are placed in a row, with the first tag being the leftmost one.
 * The center is the middle of the goal opening, below the tags.This center is the point we aim at. That's the reason the class exists.
 * The offsets are in meters, relative to the cluster's center point.
 */
public class TagCluster
{
    // 1 inch in meters. The Limelight reports positions in meters.
    private static final double INCH = 0.0254;

    // Where each tag's center is, relative to the cluster's center point (meters).
    // Same order as tagIds: L1, L2, R1, R2. Numbers from cluster-targeting-plan.md.
    public static final double[] OFFSET_X = { -6.50 * INCH, -2.75 * INCH, +2.75 * INCH, +6.50 * INCH };
    public static final double[] OFFSET_Y = { 7.1874 * INCH, 7.1874 * INCH, 7.1874 * INCH, 7.1874 * INCH };
    public static final double[] OFFSET_Z = { -5.622 * INCH, -5.622 * INCH, -5.622 * INCH, -5.622 * INCH };

    // The four BIOBUZZ goals (game manual 9.9). Each cluster is 4 tags in a row.
    public static final TagCluster RED_SCORING   = new TagCluster("RED SCORING", 30);
    public static final TagCluster RED_AUDIENCE  = new TagCluster("RED AUDIENCE", 34);
    public static final TagCluster BLUE_AUDIENCE = new TagCluster("BLUE AUDIENCE", 38);
    public static final TagCluster BLUE_SCORING  = new TagCluster("BLUE SCORING", 42);

    public final String name;     // e.g. "RED SCORING"
    public final int[] tagIds;    // the 4 tag IDs, in order L1, L2, R1, R2

    public TagCluster(String name, int firstTagId)
    {
        this.name = name;
        this.tagIds = new int[] { firstTagId, firstTagId + 1, firstTagId + 2, firstTagId + 3 };
    }

    /**
     * Which spot (0 = L1, 1 = L2, 2 = R1, 3 = R2) this tag is in, or -1 if the tag
     * isn't part of this cluster. Use the spot to look up OFFSET_X/Y/Z.
     */
    public int indexOf(int tagId)
    {
        for (int i = 0; i < tagIds.length; i++)
        {
            if (tagIds[i] == tagId) return i;
        }
        return -1;
    }

    /** True if this tag belongs to this cluster. */
    public boolean contains(int tagId)
    {
        return indexOf(tagId) != -1;
    }
}


