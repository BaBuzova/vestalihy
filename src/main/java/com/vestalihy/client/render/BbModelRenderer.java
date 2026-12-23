package com.vestalihy.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class BbModelRenderer {
    private final List<BakedFace> faces = new ArrayList<BakedFace>();
    /** Габариты готовой геометрии (после поворотов элементов), в блок-координатах модели. */
    private float minX = Float.MAX_VALUE;
    private float minY = Float.MAX_VALUE;
    private float minZ = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE;
    private float maxY = -Float.MAX_VALUE;
    private float maxZ = -Float.MAX_VALUE;

    public boolean hasGeometry() {
        return this.minX <= this.maxX;
    }

    public float getPivotX() {
        return (this.minX + this.maxX) * 0.5f;
    }

    public float getPivotY() {
        return (this.minY + this.maxY) * 0.5f;
    }

    public float getPivotZ() {
        return (this.minZ + this.maxZ) * 0.5f;
    }

    private void accumulateBounds(float[] positions) {
        for (int i = 0; i < 4; ++i) {
            float x = positions[i * 3];
            float y = positions[i * 3 + 1];
            float z = positions[i * 3 + 2];
            this.minX = Math.min(this.minX, x);
            this.minY = Math.min(this.minY, y);
            this.minZ = Math.min(this.minZ, z);
            this.maxX = Math.max(this.maxX, x);
            this.maxY = Math.max(this.maxY, y);
            this.maxZ = Math.max(this.maxZ, z);
        }
    }

    /**
     * Тангаж/крен калибровки — вращение вокруг центра геометрии модели
     * (yaw уже применён вызывающим рендерером).
     */
    public void applyCalibrationRotation(PoseStack poseStack, com.vestalihy.entity.CalibratableEntity entity) {
        float pitch = entity.getCalibPitch();
        float roll = entity.getCalibRoll();
        if (pitch == 0.0f && roll == 0.0f || !this.hasGeometry()) {
            return;
        }
        poseStack.translate(this.getPivotX(), this.getPivotY(), this.getPivotZ());
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(roll));
        poseStack.translate(-this.getPivotX(), -this.getPivotY(), -this.getPivotZ());
    }

    public static BbModelRenderer load(ResourceManager resourceManager, ResourceLocation resourceLocation) {
        BbModelRenderer bbModelRenderer = new BbModelRenderer();
        try (InputStream inputStream = resourceManager.open(resourceLocation)) {
            JsonObject jsonObject = JsonParser.parseReader((Reader) new InputStreamReader(inputStream, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!jsonObject.has("elements")) return bbModelRenderer;
            Iterator<JsonElement> iterator = jsonObject.getAsJsonArray("elements").iterator();
            while (iterator.hasNext()) {
                JsonElement jsonElement = iterator.next();
                bbModelRenderer.parseElement(jsonElement.getAsJsonObject());
            }
            return bbModelRenderer;
        } catch (Exception exception) {
            // empty catch block
        }
        return bbModelRenderer;
    }

    private void parseElement(JsonObject jsonObject) {
        float[] fArray2 = jsonArr3(jsonObject.getAsJsonArray("from"));
        float[] fArray = jsonArr3(jsonObject.getAsJsonArray("to"));
        boolean bl = fArray2[0] > fArray[0];
        boolean bl2 = fArray2[1] > fArray[1];
        boolean bl3 = fArray2[2] > fArray[2];
        float[] fArray3 = new float[3];
        float[] fArray4 = new float[3];
        for (int i = 0; i < 3; ++i) {
            fArray3[i] = Math.min(fArray2[i], fArray[i]);
            fArray4[i] = Math.max(fArray2[i], fArray[i]);
        }
        float[] fArray5 = new float[]{8.0f, 8.0f, 8.0f};
        float f = 0.0f;
        int n = 1;
        if (jsonObject.has("rotation")) {
            JsonObject jsonObject2 = jsonObject.getAsJsonObject("rotation");
            f = jsonObject2.get("angle").getAsFloat();
            String string = jsonObject2.get("axis").getAsString();
            n = string.equals("x") ? 0 : (string.equals("y") ? 1 : 2);
            fArray5 = jsonArr3(jsonObject2.getAsJsonArray("origin"));
        }
        if (!jsonObject.has("faces")) return;
        JsonObject facesObject = jsonObject.getAsJsonObject("faces");
        String[] stringArray = new String[]{"north", "south", "east", "west", "up", "down"};
        for (String string : stringArray) {
            String string2 = string;
            if (bl) { if (string.equals("east")) string2 = "west"; else if (string.equals("west")) string2 = "east"; }
            if (bl2) { if (string.equals("up")) string2 = "down"; else if (string.equals("down")) string2 = "up"; }
            if (bl3) { if (string.equals("north")) string2 = "south"; else if (string.equals("south")) string2 = "north"; }
            if (!facesObject.has(string2)) continue;
            JsonObject faceObj = facesObject.getAsJsonObject(string2);
            if (!faceObj.has("uv")) continue;
            JsonArray jsonArray = faceObj.getAsJsonArray("uv");
            float f4 = jsonArray.get(0).getAsFloat() * 0.0625f;
            float f5 = jsonArray.get(1).getAsFloat() * 0.0625f;
            float f6 = jsonArray.get(2).getAsFloat() * 0.0625f;
            float f7 = jsonArray.get(3).getAsFloat() * 0.0625f;
            if (string.equals("north") || string.equals("south")) {
                if (bl) { float t = f4; f4 = f6; f6 = t; }
                if (bl2) { float t = f5; f5 = f7; f7 = t; }
            } else if (string.equals("east") || string.equals("west")) {
                if (bl3) { float t = f4; f4 = f6; f6 = t; }
                if (bl2) { float t = f5; f5 = f7; f7 = t; }
            } else if (string.equals("up") || string.equals("down")) {
                if (bl) { float t = f4; f4 = f6; f6 = t; }
                if (bl3) { float t = f5; f5 = f7; f7 = t; }
            }
            float[][] fArray6 = getFaceVertices(string, fArray3, fArray4);
            float[] fArray7 = getFaceNormal(string);
            if (f != 0.0f) {
                for (float[] fArray9 : fArray6) rotatePoint(fArray9, fArray5, n, f);
                rotateNormal(fArray7, n, f);
            }
            float[] positions = new float[12];
            for (int i = 0; i < 4; ++i) {
                positions[i * 3] = fArray6[i][0] / 16.0f;
                positions[i * 3 + 1] = fArray6[i][1] / 16.0f;
                positions[i * 3 + 2] = fArray6[i][2] / 16.0f;
            }
            this.accumulateBounds(positions);
            float[] uvs = new float[]{f4, f5, f4, f7, f6, f7, f6, f5};
            this.faces.add(new BakedFace(positions, uvs, fArray7));
        }
    }

    private static float[][] getFaceVertices(String string, float[] fArray, float[] fArray2) {
        return switch (string) {
            case "north" -> new float[][]{{fArray2[0], fArray2[1], fArray[2]}, {fArray2[0], fArray[1], fArray[2]}, {fArray[0], fArray[1], fArray[2]}, {fArray[0], fArray2[1], fArray[2]}};
            case "south" -> new float[][]{{fArray[0], fArray2[1], fArray2[2]}, {fArray[0], fArray[1], fArray2[2]}, {fArray2[0], fArray[1], fArray2[2]}, {fArray2[0], fArray2[1], fArray2[2]}};
            case "east" -> new float[][]{{fArray2[0], fArray2[1], fArray2[2]}, {fArray2[0], fArray[1], fArray2[2]}, {fArray2[0], fArray[1], fArray[2]}, {fArray2[0], fArray2[1], fArray[2]}};
            case "west" -> new float[][]{{fArray[0], fArray2[1], fArray[2]}, {fArray[0], fArray[1], fArray[2]}, {fArray[0], fArray[1], fArray2[2]}, {fArray[0], fArray2[1], fArray2[2]}};
            case "up" -> new float[][]{{fArray[0], fArray2[1], fArray[2]}, {fArray[0], fArray2[1], fArray2[2]}, {fArray2[0], fArray2[1], fArray2[2]}, {fArray2[0], fArray2[1], fArray[2]}};
            case "down" -> new float[][]{{fArray[0], fArray[1], fArray2[2]}, {fArray[0], fArray[1], fArray[2]}, {fArray2[0], fArray[1], fArray[2]}, {fArray2[0], fArray[1], fArray2[2]}};
            default -> new float[4][3];
        };
    }

    private static float[] getFaceNormal(String string) {
        return switch (string) {
            case "north" -> new float[]{0.0f, 0.0f, -1.0f};
            case "south" -> new float[]{0.0f, 0.0f, 1.0f};
            case "east" -> new float[]{1.0f, 0.0f, 0.0f};
            case "west" -> new float[]{-1.0f, 0.0f, 0.0f};
            case "up" -> new float[]{0.0f, 1.0f, 0.0f};
            case "down" -> new float[]{0.0f, -1.0f, 0.0f};
            default -> new float[]{0.0f, 1.0f, 0.0f};
        };
    }

    private static void rotatePoint(float[] fArray, float[] fArray2, int n, float f) {
        float f2 = (float) Math.cos(Math.toRadians(f));
        float f3 = (float) Math.sin(Math.toRadians(f));
        float f4 = fArray[0] - fArray2[0], f5 = fArray[1] - fArray2[1], f6 = fArray[2] - fArray2[2];
        if (n == 0) { fArray[1] = fArray2[1] + f5 * f2 - f6 * f3; fArray[2] = fArray2[2] + f5 * f3 + f6 * f2; }
        else if (n == 1) { fArray[0] = fArray2[0] + f4 * f2 + f6 * f3; fArray[2] = fArray2[2] - f4 * f3 + f6 * f2; }
        else { fArray[0] = fArray2[0] + f4 * f2 - f5 * f3; fArray[1] = fArray2[1] + f4 * f3 + f5 * f2; }
    }

    private static void rotateNormal(float[] fArray, int n, float f) {
        float f2 = (float) Math.cos(Math.toRadians(f)), f3 = (float) Math.sin(Math.toRadians(f));
        float f4 = fArray[0], f5 = fArray[1], f6 = fArray[2];
        if (n == 0) { fArray[1] = f5 * f2 - f6 * f3; fArray[2] = f5 * f3 + f6 * f2; }
        else if (n == 1) { fArray[0] = f4 * f2 + f6 * f3; fArray[2] = -f4 * f3 + f6 * f2; }
        else { fArray[0] = f4 * f2 - f5 * f3; fArray[1] = f4 * f3 + f5 * f2; }
    }

    private static float[] jsonArr3(JsonArray jsonArray) {
        return new float[]{jsonArray.get(0).getAsFloat(), jsonArray.get(1).getAsFloat(), jsonArray.get(2).getAsFloat()};
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int n) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        for (BakedFace bakedFace : this.faces) {
            float[] fArray = bakedFace.positions(), fArray2 = bakedFace.uvs(), fArray3 = bakedFace.normal();
            Vector3f vector3f = matrix3f.transform(new Vector3f(fArray3[0], fArray3[1], fArray3[2]));
            for (int i = 0; i < 4; ++i) {
                Vector4f vector4f = matrix4f.transform(new Vector4f(fArray[i * 3], fArray[i * 3 + 1], fArray[i * 3 + 2], 1.0f));
                vertexConsumer.addVertex(vector4f.x(), vector4f.y(), vector4f.z()).setColor(1.0f, 1.0f, 1.0f, 1.0f).setUv(fArray2[i * 2], fArray2[i * 2 + 1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(n).setNormal(vector3f.x(), vector3f.y(), vector3f.z());
            }
        }
    }

    private record BakedFace(float[] positions, float[] uvs, float[] normal) {}
}
