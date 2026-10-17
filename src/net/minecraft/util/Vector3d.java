package net.minecraft.util;

public class Vector3d
{
    public static double x;
    public static double y;
    public static double z;
    public double field_181059_a;
    public double field_181060_b;
    public double field_181061_c;

    public Vector3d()
    {
        this.field_181059_a = this.field_181060_b = this.field_181061_c = 0.0D;
    }

    public Vector3d(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public Vector3d subtract(double x, double y, double z) {
        return this.add(-x, -y, -z);
    }

    public Vector3d subtract(Vector3d vector) {
        return this.add(-vector.x, -vector.y, -vector.z);
    }

    public Vector3d add(double x, double y, double z) {
        return new Vector3d(this.x + x, this.y + y, this.z + z);
    }

    public Vector3d add(Vector3d vector) {
        return this.add(vector.x, vector.y, vector.z);
    }
}


