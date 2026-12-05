package com.cashi.feew.model

enum class Asset(
    val type: AssetType,
) {
    USD(AssetType.FIAT),
    EUR(AssetType.FIAT),
    BTC(AssetType.CRYPTO),
    ETH(AssetType.CRYPTO),
    USDT(AssetType.CRYPTO),
}
