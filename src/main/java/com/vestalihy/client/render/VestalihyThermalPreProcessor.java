package com.vestalihy.client.render;

import foundry.veil.api.client.render.shader.processor.ShaderPreProcessor;
import io.github.ocelot.glslprocessor.api.GlslInjectionPoint;
import io.github.ocelot.glslprocessor.api.GlslParser;
import io.github.ocelot.glslprocessor.api.GlslSyntaxException;
import io.github.ocelot.glslprocessor.api.node.GlslTree;
import io.github.ocelot.glslprocessor.api.node.function.GlslFunctionNode;
import io.github.ocelot.glslprocessor.lib.anarres.cpp.LexerException;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.renderer.RenderType;

public class VestalihyThermalPreProcessor implements ShaderPreProcessor {
    public void modify(ShaderPreProcessor.Context context, GlslTree glslTree) throws GlslSyntaxException, IOException, LexerException {
        if (!(context instanceof ShaderPreProcessor.MinecraftContext mc)) return;
        boolean chunk = false;
        for (RenderType renderType : RenderType.chunkBufferLayers()) {
            if (mc.shaderInstance().equals("rendertype_%s".formatted(renderType.name))) {
                chunk = true;
                break;
            }
        }
        String shaderName = mc.shaderInstance();
        if (!context.isFragment()) {
            if (!chunk) return;
            // Видовое положение вершины для градиента тепла: у чанков есть ChunkOffset,
            // у entity-контрапций Position уже в модели, ModelViewMat учитывает их позу.
            glslTree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("out vec3 VestalihyHeatPos;"));
            GlslFunctionNode vertexMain = (GlslFunctionNode) glslTree.mainFunction().orElseThrow();
            String vertexExpr = chunk
                    ? "VestalihyHeatPos = (ModelViewMat * vec4(Position + ChunkOffset, 1.0)).xyz;"
                    : "VestalihyHeatPos = (ModelViewMat * vec4(Position, 1.0)).xyz;";
            vertexMain.getBody().add(GlslParser.parseExpression(vertexExpr));
            return;
        }
        boolean bl = chunk;
        if (!bl) {
            String shader = mc.shaderInstance();
            if (shader.startsWith("rendertype_entity_") || shader.startsWith("entity_")) bl = true;
        }
        // Частицы (пламя ПТУР, выхлоп, огонь) тоже белеют в тепловизоре.
        if (!bl && mc.shaderInstance().equals("particle")) bl = true;
        // Солнце и луна (position_tex) в тепловизоре белые, без жёлтого оттенка.
        // Гало гаснет по яркости: на чёрном небе теплака иначе видна вся квадратная
        // текстура солнца (в обычном режиме гало сливается с небом и его не видно).
        boolean skyBody = mc.shaderInstance().equals("position_tex");
        if (!bl && skyBody) bl = true;
        if (!bl) return;
        glslTree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("uniform float VestalihyThermalVision;"));
        // Затемнение мировой геометрии чанков в тепловизоре: яркие на солнце
        // блоки (белая шерсть и т.п.) не добираются до порога «горячего».
        glslTree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("uniform float VestalihyThermalDarken;"));
        GlslFunctionNode func = (GlslFunctionNode) glslTree.mainFunction().orElseThrow();
        if (skyBody) {
            // Яркость считаем ДО побеления: у sun.png ядро ~4px яркое, гало тёмное
            // (lum 0.02-0.15). Гейт входит в само побеление: гало -> к чёрному,
            // ядро -> к белому. (Сначала гасить, потом mix с vec3(1.0) нельзя —
            // побеление вернёт загашенное гало обратно в белый.)
            func.getBody().add(GlslParser.parseExpression("float VestalihyLum = dot(fragColor.rgb, vec3(0.299, 0.587, 0.114));"));
            func.getBody().add(GlslParser.parseExpression("float VestalihyGate = smoothstep(0.55, 0.95, VestalihyLum);"));
            func.getBody().add(GlslParser.parseExpression("fragColor.rgb = mix(fragColor.rgb, vec3(1.0) * VestalihyGate, VestalihyThermalVision);"));
        } else {
            func.getBody().add(GlslParser.parseExpression("fragColor.rgb = mix(fragColor.rgb, vec3(1.0), VestalihyThermalVision);"));
            func.getBody().add(GlslParser.parseExpression("fragColor.rgb *= 1.0 - 0.65 * VestalihyThermalDarken;"));
        }
        if (!chunk) return;
        // Тепло двигателей Sable и нагретых орудий: плавный per-pixel градиент от локальных точек
        // двигателей (униформы заливает MixinShaderInstance, бинд — SableHeatSystem).
        glslTree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("uniform float VestalihyHeatCount;"));
        for (int i = 0; i < 4; i++)
            glslTree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("uniform vec4 VestalihyHeatEngine" + i + ";"));
        glslTree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("in vec3 VestalihyHeatPos;"));
        for (int i = 0; i < 4; i++)
            func.getBody().add(GlslParser.parseExpression("float VestalihyH" + i + " = VestalihyHeatEngine" + i + ".w * (1.0 - smoothstep(0.0, 1.0, length(VestalihyHeatPos - VestalihyHeatEngine" + i + ".xyz) / 8.0));"));
        func.getBody().add(GlslParser.parseExpression("float VestalihyHeat = max(max(VestalihyH0, VestalihyH1), max(VestalihyH2, VestalihyH3));"));
        // Гейт по ThermalVision: мир (vision=0) не затрагивается, тёплый Sable (vision=1)
        // тёмный в холоде и светлый у двигателя.
        func.getBody().add(GlslParser.parseExpression("fragColor.rgb *= mix(1.0, mix(0.15, 1.0, VestalihyHeat), clamp(VestalihyThermalVision, 0.0, 1.0));"));
    }
}
