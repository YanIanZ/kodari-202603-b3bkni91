package me.iyan.addon;

import me.iyan.Broker;
import me.iyan.data.PositionType;

import java.util.Map;
import java.util.UUID;

public interface BrokerAddon {

    String getId();

    String getName();

    String getVersion();

    void onEnable(Broker plugin);

    void onDisable();

    void onTradeOpened(UUID playerId, String assetId, double investmentAmount, PositionType type, double price);

    void onTradeClosed(UUID playerId, String assetId, double profit, double exitPrice);

    void onPriceUpdate(Map<String, Double> updatedPrices);
}