package com.cashi.feew.exception

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType

class AssetTypeMismatchException(
    asset: Asset,
    assetType: AssetType,
) : IllegalArgumentException("Asset $asset is ${asset.type}, not $assetType")
