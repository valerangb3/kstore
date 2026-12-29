package com.vgb3.kstore.data.datasource.local.db.exception

class MissingVaultChildException(
    vaultId: Long
): Exception("Missing child record for vault item $vaultId")