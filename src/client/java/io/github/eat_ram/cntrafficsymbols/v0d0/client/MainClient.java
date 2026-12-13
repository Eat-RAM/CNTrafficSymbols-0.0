package io.github.eat_ram.cntrafficsymbols.v0d0.client;

import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .CountdownTimerBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayExitDistanceInfoKmBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayExitDistanceInfoNameBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayExitNumberBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayHmSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayKmSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .TrafficLightBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .CountdownTimerBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .HighwayExitDistanceInfoKmBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .HighwayExitDistanceInfoNameBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .HighwayExitNumberBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .HighwayHmSignBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .MultiFuncSignBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .HighwayKmSignBERenderer;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be
       .TrafficLightBERenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class MainClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories
        .register(HighwayHmSignBlockEntity.TYPE, HighwayHmSignBERenderer::new);
        BlockEntityRendererFactories
        .register(HighwayKmSignBlockEntity.TYPE, HighwayKmSignBERenderer::new);
        BlockEntityRendererFactories.register(
            HighwayExitDistanceInfoNameBlockEntity.TYPE,
            HighwayExitDistanceInfoNameBERenderer::new
        );
        BlockEntityRendererFactories.register(
            HighwayExitNumberBlockEntity.TYPE, HighwayExitNumberBERenderer::new
        );
        BlockEntityRendererFactories.register(
            MultiFuncSignBlockEntity.TYPE, MultiFuncSignBERenderer::new
        );
        BlockEntityRendererFactories.register(
            HighwayExitDistanceInfoKmBlockEntity.TYPE,
            HighwayExitDistanceInfoKmBERenderer::new
        );
        BlockEntityRendererFactories
        .register(TrafficLightBlockEntity.TYPE, TrafficLightBERenderer::new);
        BlockEntityRendererFactories.register(
            CountdownTimerBlockEntity.TYPE, CountdownTimerBERenderer::new
        );
        io.github.eat_ram.cntrafficsymbols.v0d0.client.network
        .ModClientNetworking.init();
    }
}
