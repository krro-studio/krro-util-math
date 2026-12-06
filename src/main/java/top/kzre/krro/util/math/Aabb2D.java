package top.kzre.krro.util.math;

import top.kzre.krro.util.pool.FloatsHolder;
import top.kzre.krro.util.pool.FloatsPool;
import top.kzre.krro.util.pool.PoolManagers;

/**
 * 2D AABB 包围盒，太常用了，所以提取到这里来
 */
public final class Aabb2D {
    private static final FloatsPool poolf2;
    static {
        FloatsHolder holder = PoolManagers.floats().getHolder();
        poolf2 = holder.getPool(2);
    }

    public final float minX;
    public final float minY;
    public final float maxX;
    public final float maxY;

    public Aabb2D(float minX, float minY, float maxX, float maxY) {
        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
    }

    public boolean contains(double x, double y) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }

    public boolean intersects(Aabb2D other) {
        return !(other.minX > maxX || other.maxX < minX ||
                other.minY > maxY || other.maxY < minY);
    }

    public double midX() {
        return (minX + maxX) * 0.5;
    }

    public double midY() {
        return (minY + maxY) * 0.5;
    }

    public double distToPointSq(float x, float y) {
        float dx = 0, dy = 0;
        if (x < minX) dx = minX - x;
        else if (x > maxX) dx = x - maxX;
        if (y < minY) dy = minY - y;
        else if (y > maxY) dy = y - maxY;
        return dx * dx + dy * dy;
    }

    public Aabb2D transform(float[] mat2d) {
        float[] p0 = poolf2.acquire();
        float[] p1 = poolf2.acquire();
        float[] p2 = poolf2.acquire();
        float[] p3 = poolf2.acquire();


        Aabb2D result;
        try {

            // 变换 4 个角
            KMath.mat2dTransformPoint(mat2d, minX, minY, p0);       // 左上
            KMath.mat2dTransformPoint(mat2d, maxX, minY, p1);       // 右上
            KMath.mat2dTransformPoint(mat2d, maxX, maxY, p2);       // 右下
            KMath.mat2dTransformPoint(mat2d, minX, maxY, p3);       // 左下

            // 取极值
            float outMinX = Math.min(Math.min(p0[0], p1[0]), Math.min(p2[0], p3[0]));
            float outMinY = Math.min(Math.min(p0[1], p1[1]), Math.min(p2[1], p3[1]));
            float outMaxX = Math.max(Math.max(p0[0], p1[0]), Math.max(p2[0], p3[0]));
            float outMaxY = Math.max(Math.max(p0[1], p1[1]), Math.max(p2[1], p3[1]));

            result = new Aabb2D(outMinX, outMinY, outMaxX, outMaxY);
        } finally {
            poolf2.release(p0);
            poolf2.release(p1);
            poolf2.release(p2);
            poolf2.release(p3);
        }
        return result;
    }

    @Override
    public String toString() {
        return String.format("Rect[%.2f,%.2f,%.2f,%.2f]", minX, minY, maxX, maxY);
    }
}
